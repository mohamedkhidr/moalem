package com.moalim.app.data.repository

import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.QrCheckInResult
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.domain.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

interface ScheduleRepository {
    val sessions: StateFlow<List<ClassSession>>
    val attendanceByClass: StateFlow<Map<String, List<StudentAttendanceEntry>>>
    val dayOffDates: StateFlow<Set<LocalDate>>

    fun getSessionById(id: String): ClassSession?
    fun activeLiveSession(): ClassSession?
    fun getAttendanceForClass(classId: String): List<StudentAttendanceEntry>

    /**
     * Returns all sessions falling in [startDate]..[endDate], dynamically inferring recurring
     * regular classes from currently created groups and merging them with stored/overridden,
     * exceptional, and makeup sessions.
     */
    fun sessionsInRange(startDate: LocalDate, endDate: LocalDate): List<ClassSession> =
        sessions.value.filter { it.date in startDate..endDate }

    fun toggleDayOff(date: LocalDate)

    fun startAttendance(classId: String): Boolean
    fun rescheduleClass(
        classId: String,
        newDate: LocalDate,
        newStartTimeLabel: String,
        newEndTimeLabel: String,
    ): Boolean

    fun cancelClass(classId: String, reason: String): Boolean
    fun updateLessonNotes(classId: String, notes: String)
    fun markStudentAttendance(classId: String, studentId: String, status: AttendanceStatus)
    fun markAllPresent(classId: String)
    fun checkInByQrCode(classId: String, rawCode: String): QrCheckInResult
    fun completeClass(classId: String, lessonNotes: String? = null): Boolean

    /**
     * Creates a makeup class ONLY when [sourceClassId] refers to a MISSED or CANCELLED class.
     * Returns null if the source class does not exist or is in any other state.
     */
    fun createMakeupClass(
        sourceClassId: String,
        date: LocalDate,
        startTimeLabel: String,
        endTimeLabel: String,
        topicNote: String? = null,
    ): ClassSession?

    fun createExceptionalClass(
        group: StudyGroup,
        date: LocalDate,
        startTimeLabel: String,
        endTimeLabel: String,
        topicNote: String? = null,
        contentType: ClassContentType = ClassContentType.EXPLANATION,
    ): ClassSession

    /**
     * Generates/refreshes upcoming recurring [ClassSessionType.REGULAR] sessions on the calendar
     * for [group] based on its [StudyGroup.daysOfWeek], [StudyGroup.startTimeLabel], and
     * [StudyGroup.durationMinutes], while preserving any completed/live/cancelled/exceptional/makeup
     * sessions.
     */
    fun syncGroupSchedule(group: StudyGroup)

    /**
     * Adds a newly enrolled [student] to the attendance roster of upcoming/live sessions
     * belonging to [student.groupId].
     */
    fun syncStudentToGroupSessions(student: StudentRecord)
}

class InMemoryScheduleRepository(
    private val dateProvider: DateProvider,
    private val seedData: Boolean = true,
    private val studentsRepository: StudentsRepository? = null,
    private val groupsRepository: GroupsRepository? = null,
) : ScheduleRepository {
    private val initialSessions = if (seedData) seedWeekSessions(dateProvider.today()) else emptyList()
    private val _sessions = MutableStateFlow(initialSessions)
    override val sessions: StateFlow<List<ClassSession>> = _sessions.asStateFlow()

    private val _attendanceByClass = MutableStateFlow(
        if (seedData) seedAttendanceRosters(initialSessions) else emptyMap(),
    )
    override val attendanceByClass: StateFlow<Map<String, List<StudentAttendanceEntry>>> =
        _attendanceByClass.asStateFlow()

    private val _dayOffDates = MutableStateFlow<Set<LocalDate>>(emptySet())
    override val dayOffDates: StateFlow<Set<LocalDate>> = _dayOffDates.asStateFlow()

    private val rescheduledInferredIds = mutableSetOf<String>()
    private var makeupSequence: Int = 1
    private var exceptionalSequence: Int = 1

    override fun toggleDayOff(date: LocalDate) {
        _dayOffDates.update { current ->
            if (date in current) current - date else current + date
        }
    }

    override fun getSessionById(id: String): ClassSession? {
        _sessions.value.firstOrNull { it.id == id }?.let { return it }
        return resolveInferredSession(id)
    }

    override fun activeLiveSession(): ClassSession? =
        _sessions.value.firstOrNull { it.status == ClassSessionStatus.LIVE }

    override fun getAttendanceForClass(classId: String): List<StudentAttendanceEntry> {
        _attendanceByClass.value[classId]?.let { return it }
        val inferred = resolveInferredSession(classId) ?: return emptyList()
        return enrolledRosterForGroup(inferred.groupId)
    }

    override fun sessionsInRange(startDate: LocalDate, endDate: LocalDate): List<ClassSession> {
        val storedInRange = _sessions.value.filter { it.date in startDate..endDate }
        val activeGroups = groupsRepository?.groups?.value.orEmpty()
        if (activeGroups.isEmpty() || endDate < startDate) {
            return storedInRange.sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        }

        val today = dateProvider.today()
        val storedIds = _sessions.value.map { it.id }.toSet()
        val storedRegularByGroupAndDate = _sessions.value
            .filter { it.type == ClassSessionType.REGULAR }
            .map { it.groupId to it.date }
            .toSet()

        val inferredSessions = mutableListOf<ClassSession>()
        activeGroups.forEach { group ->
            if (group.daysOfWeek.isEmpty()) return@forEach
            val groupStart = group.createdDate ?: today
            val effectiveStart = if (startDate > groupStart) startDate else groupStart
            if (effectiveStart > endDate) return@forEach

            var date = effectiveStart
            while (date <= endDate) {
                if (date.dayOfWeek in group.daysOfWeek) {
                    val inferredId = inferredSessionId(group.id, date)
                    val alreadyStored = inferredId in storedIds ||
                        inferredId in rescheduledInferredIds ||
                        (group.id to date) in storedRegularByGroupAndDate
                    if (!alreadyStored) {
                        inferredSessions += buildInferredSession(group, date, today)
                    }
                }
                date = date.plus(1, DateTimeUnit.DAY)
            }
        }

        return (storedInRange + inferredSessions)
            .sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
    }

    override fun startAttendance(classId: String): Boolean {
        val target = ensureMaterialized(classId) ?: return false
        if (target.status != ClassSessionStatus.UPCOMING && target.status != ClassSessionStatus.LIVE) {
            return false
        }
        if (target.status == ClassSessionStatus.UPCOMING) {
            updateSession(classId) { it.copy(status = ClassSessionStatus.LIVE) }
        }
        return true
    }

    override fun rescheduleClass(
        classId: String,
        newDate: LocalDate,
        newStartTimeLabel: String,
        newEndTimeLabel: String,
    ): Boolean {
        val target = ensureMaterialized(classId) ?: return false
        if (target.status != ClassSessionStatus.UPCOMING && target.status != ClassSessionStatus.LIVE) {
            return false
        }
        if (classId.startsWith(INFERRED_ID_PREFIX) && target.date != newDate) {
            rescheduledInferredIds += classId
        }
        updateSession(classId) {
            it.copy(
                date = newDate,
                startTimeLabel = newStartTimeLabel.trim(),
                endTimeLabel = newEndTimeLabel.trim(),
            )
        }
        return true
    }

    override fun cancelClass(classId: String, reason: String): Boolean {
        val target = ensureMaterialized(classId) ?: return false
        if (target.status != ClassSessionStatus.UPCOMING && target.status != ClassSessionStatus.LIVE) {
            return false
        }
        val cleanReason = reason.trim().ifEmpty { "تم إلغاء الحصة بواسطة المعلم" }
        updateSession(classId) {
            it.copy(
                status = ClassSessionStatus.CANCELLED,
                cancellationReason = cleanReason,
            )
        }
        return true
    }

    override fun updateLessonNotes(classId: String, notes: String) {
        ensureMaterialized(classId) ?: return
        updateSession(classId) {
            it.copy(topicNote = notes.trim().ifEmpty { null })
        }
    }

    override fun markStudentAttendance(
        classId: String,
        studentId: String,
        status: AttendanceStatus,
    ) {
        ensureMaterialized(classId) ?: return
        _attendanceByClass.update { map ->
            val currentRoster = map[classId] ?: return@update map
            val updatedRoster = currentRoster.map { entry ->
                if (entry.studentId == studentId) entry.copy(status = status) else entry
            }
            map + (classId to updatedRoster)
        }
    }

    override fun markAllPresent(classId: String) {
        ensureMaterialized(classId) ?: return
        _attendanceByClass.update { map ->
            val currentRoster = map[classId] ?: return@update map
            val updatedRoster = currentRoster.map { it.copy(status = AttendanceStatus.PRESENT) }
            map + (classId to updatedRoster)
        }
    }

    override fun checkInByQrCode(classId: String, rawCode: String): QrCheckInResult {
        ensureMaterialized(classId)
        val normalized = rawCode.trim()
        if (normalized.isEmpty()) {
            return QrCheckInResult.NotFound("")
        }
        val roster = _attendanceByClass.value[classId].orEmpty()
        val matched = roster.firstOrNull { it.qrCode.equals(normalized, ignoreCase = true) }
            ?: return QrCheckInResult.NotFound(normalized)

        if (matched.status == AttendanceStatus.PRESENT) {
            return QrCheckInResult.AlreadyPresent(matched.studentName)
        }

        markStudentAttendance(classId, matched.studentId, AttendanceStatus.PRESENT)
        return QrCheckInResult.CheckedIn(matched.studentName)
    }

    override fun completeClass(classId: String, lessonNotes: String?): Boolean {
        val target = ensureMaterialized(classId) ?: return false
        if (target.status == ClassSessionStatus.MISSED || target.status == ClassSessionStatus.CANCELLED) {
            return false
        }
        updateSession(classId) { current ->
            current.copy(
                status = ClassSessionStatus.COMPLETED,
                topicNote = lessonNotes?.trim()?.ifEmpty { null } ?: current.topicNote,
            )
        }
        return true
    }

    override fun createMakeupClass(
        sourceClassId: String,
        date: LocalDate,
        startTimeLabel: String,
        endTimeLabel: String,
        topicNote: String?,
    ): ClassSession? {
        val source = ensureMaterialized(sourceClassId) ?: return null
        if (source.status != ClassSessionStatus.MISSED && source.status != ClassSessionStatus.CANCELLED) {
            return null
        }

        val newId = "cls-makeup-${makeupSequence++}"
        val makeupSession = ClassSession(
            id = newId,
            groupId = source.groupId,
            groupName = "${source.groupName} (تعويضية)",
            grade = source.grade,
            date = date,
            startTimeLabel = startTimeLabel.trim(),
            endTimeLabel = endTimeLabel.trim(),
            studentCount = source.studentCount,
            status = ClassSessionStatus.UPCOMING,
            type = ClassSessionType.MAKEUP,
            topicNote = topicNote?.trim()?.ifEmpty { null } ?: "حصة تعويضية عن حصة ${CalendarCalculator.formatFullArabicDate(source.date)}",
            makeupForSessionId = source.id,
        )

        val sourceRoster = getAttendanceForClass(source.id).map { it.copy(status = AttendanceStatus.ABSENT) }
        _attendanceByClass.update { map ->
            map + (newId to sourceRoster)
        }
        _sessions.update { list ->
            val updated = list.map { item ->
                if (item.id == source.id) item.copy(createdMakeupSessionId = newId) else item
            } + makeupSession
            updated.sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        }

        return makeupSession
    }

    override fun createExceptionalClass(
        group: StudyGroup,
        date: LocalDate,
        startTimeLabel: String,
        endTimeLabel: String,
        topicNote: String?,
        contentType: ClassContentType,
    ): ClassSession {
        val newId = "cls-exceptional-${exceptionalSequence++}"
        val enrolledFromRepo = studentsRepository?.students?.value
            ?.filter { it.groupId == group.id }
            ?.map { student ->
                StudentAttendanceEntry(
                    studentId = student.id,
                    studentName = student.fullName,
                    qrCode = student.qrCode,
                    status = AttendanceStatus.ABSENT,
                )
            }
        val roster = when {
            !enrolledFromRepo.isNullOrEmpty() -> enrolledFromRepo
            seedData -> BASE_STUDENTS.map { (id, name, qr) ->
                StudentAttendanceEntry(
                    studentId = id,
                    studentName = name,
                    qrCode = qr,
                    status = AttendanceStatus.ABSENT,
                )
            }
            else -> emptyList()
        }
        val session = ClassSession(
            id = newId,
            groupId = group.id,
            groupName = group.displayName,
            grade = group.grade,
            date = date,
            startTimeLabel = startTimeLabel.trim(),
            endTimeLabel = endTimeLabel.trim(),
            studentCount = maxOf(group.enrolledStudentCount, roster.size),
            status = ClassSessionStatus.UPCOMING,
            type = ClassSessionType.EXCEPTIONAL,
            contentType = contentType,
            topicNote = topicNote?.trim()?.ifEmpty { null },
        )

        _attendanceByClass.update { it + (newId to roster) }
        _sessions.update { list ->
            (list + session).sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        }
        return session
    }

    override fun syncGroupSchedule(group: StudyGroup) {
        // When GroupsRepository is wired, regular calendar classes are inferred dynamically
        // in sessionsInRange(...). Still keep stored sessions' groupName/grade updated and
        // clean up stale materialized upcoming sessions if schedule changed.
        if (groupsRepository != null) {
            val endTimeLabel = computeEndTimeLabel(group.startTimeLabel, group.durationMinutes)
            val staleIds = mutableSetOf<String>()
            val updatedSessions = _sessions.value.mapNotNull { session ->
                if (session.groupId != group.id) {
                    session
                } else if (
                    session.id.startsWith(INFERRED_ID_PREFIX) &&
                    session.type == ClassSessionType.REGULAR &&
                    session.status == ClassSessionStatus.UPCOMING &&
                    session.topicNote == null &&
                    session.id !in rescheduledInferredIds
                ) {
                    staleIds += session.id
                    null
                } else if (session.type != ClassSessionType.MAKEUP) {
                    session.copy(
                        groupName = group.displayName,
                        grade = group.grade,
                        startTimeLabel = if (session.type == ClassSessionType.REGULAR && session.status == ClassSessionStatus.UPCOMING && session.id !in rescheduledInferredIds) {
                            group.startTimeLabel
                        } else {
                            session.startTimeLabel
                        },
                        endTimeLabel = if (session.type == ClassSessionType.REGULAR && session.status == ClassSessionStatus.UPCOMING && session.id !in rescheduledInferredIds) {
                            endTimeLabel
                        } else {
                            session.endTimeLabel
                        },
                    )
                } else {
                    session
                }
            }
            if (staleIds.isNotEmpty()) {
                _attendanceByClass.update { it - staleIds }
            }
            _sessions.value = updatedSessions.sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
            return
        }

        val today = dateProvider.today()
        val endTimeLabel = computeEndTimeLabel(group.startTimeLabel, group.durationMinutes)
        val idPrefix = "cls-sched-${group.id}-"
        val enrolledRoster = enrolledRosterForGroup(group.id)

        val currentSessions = _sessions.value
        val replacedIds = currentSessions
            .filter {
                it.groupId == group.id &&
                    it.id.startsWith(idPrefix) &&
                    it.type == ClassSessionType.REGULAR &&
                    it.status == ClassSessionStatus.UPCOMING
            }
            .map { it.id }
            .toSet()

        val preservedSessions = currentSessions
            .filterNot { it.id in replacedIds }
            .map { session ->
                if (session.groupId == group.id && session.type != ClassSessionType.MAKEUP) {
                    session.copy(
                        groupName = group.displayName,
                        grade = group.grade,
                    )
                } else {
                    session
                }
            }

        val occupiedScheduledDates = preservedSessions
            .filter { it.groupId == group.id && it.type == ClassSessionType.REGULAR }
            .map { it.date }
            .toSet()

        val generatedSessions = mutableListOf<ClassSession>()
        val existingAttendance = _attendanceByClass.value
        val newAttendanceEntries = mutableMapOf<String, List<StudentAttendanceEntry>>()

        if (group.daysOfWeek.isNotEmpty()) {
            for (offset in 0..SCHEDULE_HORIZON_DAYS) {
                val date = today.plus(offset, DateTimeUnit.DAY)
                if (date.dayOfWeek !in group.daysOfWeek) continue
                if (date in occupiedScheduledDates) continue

                val sessionId = "$idPrefix$date"
                val roster = existingAttendance[sessionId]?.takeIf { it.isNotEmpty() } ?: enrolledRoster
                generatedSessions += ClassSession(
                    id = sessionId,
                    groupId = group.id,
                    groupName = group.displayName,
                    grade = group.grade,
                    date = date,
                    startTimeLabel = group.startTimeLabel,
                    endTimeLabel = endTimeLabel,
                    studentCount = maxOf(group.enrolledStudentCount, roster.size),
                    status = ClassSessionStatus.UPCOMING,
                    type = ClassSessionType.REGULAR,
                    contentType = ClassContentType.EXPLANATION,
                    topicNote = null,
                )
                newAttendanceEntries[sessionId] = roster
            }
        }

        _attendanceByClass.update { map ->
            (map - replacedIds) + newAttendanceEntries
        }
        _sessions.value = (preservedSessions + generatedSessions)
            .sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
    }

    private fun enrolledRosterForGroup(groupId: String): List<StudentAttendanceEntry> =
        studentsRepository?.students?.value
            ?.filter { it.groupId == groupId }
            ?.map { student ->
                StudentAttendanceEntry(
                    studentId = student.id,
                    studentName = student.fullName,
                    qrCode = student.qrCode,
                    status = AttendanceStatus.ABSENT,
                )
            }
            .orEmpty()

    private fun buildInferredSession(
        group: StudyGroup,
        date: LocalDate,
        today: LocalDate,
    ): ClassSession {
        val enrolledCount = studentsRepository?.students?.value?.count { it.groupId == group.id } ?: 0
        return ClassSession(
            id = inferredSessionId(group.id, date),
            groupId = group.id,
            groupName = group.displayName,
            grade = group.grade,
            date = date,
            startTimeLabel = group.startTimeLabel,
            endTimeLabel = computeEndTimeLabel(group.startTimeLabel, group.durationMinutes),
            studentCount = maxOf(group.enrolledStudentCount, enrolledCount),
            status = if (date < today) ClassSessionStatus.MISSED else ClassSessionStatus.UPCOMING,
            type = ClassSessionType.REGULAR,
            contentType = ClassContentType.EXPLANATION,
            topicNote = null,
        )
    }

    private fun resolveInferredSession(classId: String): ClassSession? {
        val (groupId, date) = parseInferredSessionId(classId) ?: return null
        val group = groupsRepository?.getGroupById(groupId) ?: return null
        return buildInferredSession(group, date, dateProvider.today())
    }

    private fun ensureMaterialized(classId: String): ClassSession? {
        _sessions.value.firstOrNull { it.id == classId }?.let { return it }
        val inferred = resolveInferredSession(classId) ?: return null
        val roster = enrolledRosterForGroup(inferred.groupId)
        _attendanceByClass.update { map ->
            if (classId in map) map else map + (classId to roster)
        }
        _sessions.update { list ->
            if (list.any { it.id == classId }) {
                list
            } else {
                (list + inferred).sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
            }
        }
        return inferred
    }

    override fun syncStudentToGroupSessions(student: StudentRecord) {
        val targetSessions = _sessions.value.filter {
            it.groupId == student.groupId &&
                (it.status == ClassSessionStatus.UPCOMING || it.status == ClassSessionStatus.LIVE)
        }
        if (targetSessions.isEmpty()) return

        val updatedCounts = mutableMapOf<String, Int>()
        _attendanceByClass.update { map ->
            val mutable = map.toMutableMap()
            targetSessions.forEach { session ->
                val currentRoster = mutable[session.id].orEmpty()
                if (currentRoster.none { it.studentId == student.id }) {
                    val updatedRoster = currentRoster + StudentAttendanceEntry(
                        studentId = student.id,
                        studentName = student.fullName,
                        qrCode = student.qrCode,
                        status = AttendanceStatus.ABSENT,
                    )
                    mutable[session.id] = updatedRoster
                    updatedCounts[session.id] = updatedRoster.size
                }
            }
            mutable
        }

        if (updatedCounts.isNotEmpty()) {
            _sessions.update { list ->
                list.map { session ->
                    val newCount = updatedCounts[session.id]
                    if (newCount != null) {
                        session.copy(studentCount = maxOf(session.studentCount, newCount))
                    } else {
                        session
                    }
                }
            }
        }
    }

    private fun updateSession(classId: String, transform: (ClassSession) -> ClassSession) {
        _sessions.update { list ->
            list.map { session ->
                if (session.id == classId) transform(session) else session
            }.sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        }
    }

    companion object {
        const val SCHEDULE_HORIZON_DAYS: Int = 180
        const val INFERRED_ID_PREFIX: String = "cls-inferred-"

        fun inferredSessionId(groupId: String, date: LocalDate): String =
            "$INFERRED_ID_PREFIX$groupId-$date"

        fun parseInferredSessionId(classId: String): Pair<String, LocalDate>? {
            if (!classId.startsWith(INFERRED_ID_PREFIX)) return null
            val remainder = classId.removePrefix(INFERRED_ID_PREFIX)
            // ISO date YYYY-MM-DD is 10 chars, preceded by '-'
            if (remainder.length < 12) return null
            val datePart = remainder.takeLast(10)
            val separatorIndex = remainder.length - 11
            if (remainder[separatorIndex] != '-') return null
            val groupId = remainder.substring(0, separatorIndex)
            if (groupId.isBlank()) return null
            val parsedDate = runCatching { LocalDate.parse(datePart) }.getOrNull() ?: return null
            return groupId to parsedDate
        }

        fun parseTime24Hour(label: String): Pair<Int, Int>? {
            val normalized = AuthValidator.normalizeDigits(label.trim())
            val timeMatch = Regex("""(\d{1,2}):(\d{2})""").find(normalized) ?: return null
            val rawHour = timeMatch.groupValues[1].toIntOrNull() ?: return null
            val rawMinute = timeMatch.groupValues[2].toIntOrNull() ?: return null
            val isPm = normalized.contains("م") || normalized.contains("PM", ignoreCase = true)
            val isAm = normalized.contains("ص") || normalized.contains("AM", ignoreCase = true)
            val hour24 = when {
                isPm -> if (rawHour % 12 == 0) 12 else (rawHour % 12) + 12
                isAm -> if (rawHour % 12 == 0) 0 else rawHour % 12
                else -> rawHour.coerceIn(0, 23)
            }
            return hour24 to rawMinute.coerceIn(0, 59)
        }

        fun formatArabic12HourTime(hour24: Int, minute: Int): String {
            val safeHour = ((hour24 % 24) + 24) % 24
            val safeMinute = minute.coerceIn(0, 59)
            val isPm = safeHour >= 12
            val hour12 = when (val h = safeHour % 12) {
                0 -> 12
                else -> h
            }
            val hh = hour12.toString().padStart(2, '0')
            val mm = safeMinute.toString().padStart(2, '0')
            val suffix = if (isPm) "م" else "ص"
            return "$hh:$mm $suffix"
        }

        fun computeEndTimeLabel(startTimeLabel: String, durationMinutes: Int): String {
            val normalized = AuthValidator.normalizeDigits(startTimeLabel.trim())
            val timeMatch = Regex("""(\d{1,2}):(\d{2})""").find(normalized)
                ?: return startTimeLabel.trim()
            val rawHour = timeMatch.groupValues[1].toIntOrNull() ?: return startTimeLabel.trim()
            val rawMinute = timeMatch.groupValues[2].toIntOrNull() ?: return startTimeLabel.trim()

            val isPm = normalized.contains("م") || normalized.contains("PM", ignoreCase = true)
            val isAm = normalized.contains("ص") || normalized.contains("AM", ignoreCase = true)

            val hour24 = when {
                isPm -> if (rawHour % 12 == 0) 12 else (rawHour % 12) + 12
                isAm -> if (rawHour % 12 == 0) 0 else rawHour % 12
                else -> rawHour % 24
            }
            val totalMinutes = ((hour24 * 60 + rawMinute + durationMinutes) % (24 * 60) + (24 * 60)) % (24 * 60)
            val endHour24 = totalMinutes / 60
            val endMinute = totalMinutes % 60

            val useEnglishMeridiem = !normalized.contains("ص") && !normalized.contains("م") &&
                (normalized.contains("AM", ignoreCase = true) || normalized.contains("PM", ignoreCase = true))
            val endIsPm = endHour24 >= 12
            val endHour12 = when (val h = endHour24 % 12) {
                0 -> 12
                else -> h
            }
            val hh = endHour12.toString().padStart(2, '0')
            val mm = endMinute.toString().padStart(2, '0')
            val suffix = when {
                useEnglishMeridiem -> if (endIsPm) "PM" else "AM"
                else -> if (endIsPm) "م" else "ص"
            }
            return "$hh:$mm $suffix"
        }
        val BASE_STUDENTS = listOf(
            Triple("stu-101", "يوسف أحمد علي", "MOALLEM-STU-101"),
            Triple("stu-102", "مريم خالد حسن", "MOALLEM-STU-102"),
            Triple("stu-103", "عمر طارق محمود", "MOALLEM-STU-103"),
            Triple("stu-104", "سلمى إبراهيم سعيد", "MOALLEM-STU-104"),
            Triple("stu-105", "كريم محمد عادل", "MOALLEM-STU-105"),
            Triple("stu-106", "هنا أشرف فتحي", "MOALLEM-STU-106"),
            Triple("stu-107", "زياد حسام الدين", "MOALLEM-STU-107"),
            Triple("stu-108", "نور الدين سامي", "MOALLEM-STU-108"),
        )

        fun seedAttendanceRosters(sessions: List<ClassSession>): Map<String, List<StudentAttendanceEntry>> =
            sessions.associate { session ->
                val roster = BASE_STUDENTS.mapIndexed { index, (id, name, qr) ->
                    val status = when (session.status) {
                        ClassSessionStatus.COMPLETED -> when {
                            index < 5 -> AttendanceStatus.PRESENT
                            index == 5 -> AttendanceStatus.LATE
                            else -> AttendanceStatus.ABSENT
                        }

                        ClassSessionStatus.LIVE -> when {
                            index < 3 -> AttendanceStatus.PRESENT
                            index == 3 -> AttendanceStatus.LATE
                            else -> AttendanceStatus.ABSENT
                        }

                        else -> AttendanceStatus.ABSENT
                    }
                    StudentAttendanceEntry(
                        studentId = id,
                        studentName = name,
                        qrCode = qr,
                        status = status,
                    )
                }
                session.id to roster
            }

        fun seedWeekSessions(today: LocalDate): List<ClassSession> {
            val weekStart = CalendarCalculator.startOfWeekSaturday(today)
            val sat = weekStart
            val sun = weekStart.plus(1, DateTimeUnit.DAY)
            val mon = weekStart.plus(2, DateTimeUnit.DAY)
            val tue = weekStart.plus(3, DateTimeUnit.DAY)
            val wed = weekStart.plus(4, DateTimeUnit.DAY)
            val emptyDayOffset = if (CalendarCalculator.daysFromSaturday(today.dayOfWeek) == 5) 6 else 5
            val extraDay = if (emptyDayOffset == 5) weekStart.plus(6, DateTimeUnit.DAY) else weekStart.plus(5, DateTimeUnit.DAY)

            val todayIndex = CalendarCalculator.daysFromSaturday(today.dayOfWeek)
            val list = mutableListOf<ClassSession>()

            list += ClassSession(
                id = "cls-today-completed",
                groupId = "grp-1a",
                groupName = "مجموعة التفوق — جبر وحساب مثلثات",
                grade = SecondaryGrade.GRADE_ONE,
                date = today,
                startTimeLabel = "02:00 م",
                endTimeLabel = "03:30 م",
                studentCount = BASE_STUDENTS.size,
                status = ClassSessionStatus.COMPLETED,
                contentType = ClassContentType.EXAM,
                topicNote = "اختبار قصير: معادلات الدرجة الثانية وتطبيقات المميز",
            )
            list += ClassSession(
                id = "cls-today-live",
                groupId = "grp-3a",
                groupName = "مجموعة القمة — تفاضل وتكامل",
                grade = SecondaryGrade.GRADE_THREE,
                date = today,
                startTimeLabel = "04:00 م",
                endTimeLabel = "05:30 م",
                studentCount = BASE_STUDENTS.size,
                status = ClassSessionStatus.LIVE,
                contentType = ClassContentType.EXPLANATION,
                topicNote = "تطبيقات القيم العظمى والصغرى",
            )
            list += ClassSession(
                id = "cls-today-upcoming",
                groupId = "grp-2a",
                groupName = "مجموعة النور — ديناميكا",
                grade = SecondaryGrade.GRADE_TWO,
                date = today,
                startTimeLabel = "06:00 م",
                endTimeLabel = "07:30 م",
                studentCount = BASE_STUDENTS.size,
                status = ClassSessionStatus.UPCOMING,
                type = ClassSessionType.EXCEPTIONAL,
                contentType = ClassContentType.REVIEW,
                topicNote = "مراجعة استثنائية قبل اختبار الشهر",
            )

            if (todayIndex != 0) {
                list += ClassSession(
                    id = "cls-sat-1",
                    groupId = "grp-1a",
                    groupName = "مجموعة السبت — جبر",
                    grade = SecondaryGrade.GRADE_ONE,
                    date = sat,
                    startTimeLabel = "03:00 م",
                    endTimeLabel = "04:30 م",
                    studentCount = BASE_STUDENTS.size,
                    status = if (sat < today) ClassSessionStatus.COMPLETED else ClassSessionStatus.UPCOMING,
                )
            }

            if (todayIndex != 1) {
                list += ClassSession(
                    id = "cls-sun-missed",
                    groupId = "grp-2b",
                    groupName = "مجموعة التميز — استاتيكا",
                    grade = SecondaryGrade.GRADE_TWO,
                    date = sun,
                    startTimeLabel = "05:00 م",
                    endTimeLabel = "06:30 م",
                    studentCount = BASE_STUDENTS.size,
                    status = ClassSessionStatus.MISSED,
                    cancellationReason = "تعارض مع جدول امتحانات المدرسة",
                )
            }

            if (todayIndex != 2) {
                list += ClassSession(
                    id = "cls-mon-1",
                    groupId = "grp-3b",
                    groupName = "مجموعة المراجعة النهائية — هندسة فراغية",
                    grade = SecondaryGrade.GRADE_THREE,
                    date = mon,
                    startTimeLabel = "04:30 م",
                    endTimeLabel = "06:00 م",
                    studentCount = BASE_STUDENTS.size,
                    status = if (mon < today) ClassSessionStatus.COMPLETED else ClassSessionStatus.UPCOMING,
                )
            }

            if (todayIndex != 3) {
                list += ClassSession(
                    id = "cls-tue-cancelled",
                    groupId = "grp-1b",
                    groupName = "مجموعة الأمل — هندسة تحليلية",
                    grade = SecondaryGrade.GRADE_ONE,
                    date = tue,
                    startTimeLabel = "03:30 م",
                    endTimeLabel = "05:00 م",
                    studentCount = BASE_STUDENTS.size,
                    status = ClassSessionStatus.CANCELLED,
                    cancellationReason = "إجازة رسمية — سيتم تعويضها لاحقًا",
                )
            }

            if (todayIndex != 4) {
                list += ClassSession(
                    id = "cls-wed-exceptional",
                    groupId = "grp-3a",
                    groupName = "حصة مراجعة ليلة الامتحان — جبر",
                    grade = SecondaryGrade.GRADE_THREE,
                    date = wed,
                    startTimeLabel = "06:30 م",
                    endTimeLabel = "08:00 م",
                    studentCount = BASE_STUDENTS.size,
                    status = ClassSessionStatus.UPCOMING,
                    type = ClassSessionType.EXCEPTIONAL,
                    topicNote = "حل نماذج الوزارة الاسترشادية",
                )
            }

            if (extraDay != today) {
                list += ClassSession(
                    id = "cls-extra-friday",
                    groupId = "grp-2a",
                    groupName = "مجموعة الجمعة الصباحية — رياضيات بحتة",
                    grade = SecondaryGrade.GRADE_TWO,
                    date = extraDay,
                    startTimeLabel = "10:00 ص",
                    endTimeLabel = "11:30 ص",
                    studentCount = BASE_STUDENTS.size,
                    status = ClassSessionStatus.UPCOMING,
                )
            }

            return list.sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        }
    }
}
