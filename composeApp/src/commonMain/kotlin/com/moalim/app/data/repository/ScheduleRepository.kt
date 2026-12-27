package com.moalim.app.data.repository

import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.DateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

interface ScheduleRepository {
    val sessions: StateFlow<List<ClassSession>>
    fun getSessionById(id: String): ClassSession?
    fun activeLiveSession(): ClassSession?
}

class InMemoryScheduleRepository(
    dateProvider: DateProvider,
) : ScheduleRepository {
    private val _sessions = MutableStateFlow(seedWeekSessions(dateProvider.today()))
    override val sessions: StateFlow<List<ClassSession>> = _sessions.asStateFlow()

    override fun getSessionById(id: String): ClassSession? =
        _sessions.value.firstOrNull { it.id == id }

    override fun activeLiveSession(): ClassSession? =
        _sessions.value.firstOrNull { it.status == ClassSessionStatus.LIVE }

    private companion object {
        fun seedWeekSessions(today: LocalDate): List<ClassSession> {
            val weekStart = CalendarCalculator.startOfWeekSaturday(today)
            val sat = weekStart
            val sun = weekStart.plus(1, DateTimeUnit.DAY)
            val mon = weekStart.plus(2, DateTimeUnit.DAY)
            val tue = weekStart.plus(3, DateTimeUnit.DAY)
            val wed = weekStart.plus(4, DateTimeUnit.DAY)
            // Keep one day in the week intentionally empty (Thursday unless today is Thursday, in which case Friday)
            val emptyDayOffset = if (CalendarCalculator.daysFromSaturday(today.dayOfWeek) == 5) 6 else 5
            val extraDay = if (emptyDayOffset == 5) weekStart.plus(6, DateTimeUnit.DAY) else weekStart.plus(5, DateTimeUnit.DAY)

            val todayIndex = CalendarCalculator.daysFromSaturday(today.dayOfWeek)
            val list = mutableListOf<ClassSession>()

            // Always ensure today has rich live + upcoming + completed sessions
            list += ClassSession(
                id = "cls-today-completed",
                groupId = "grp-1a",
                groupName = "مجموعة التفوق — جبر وحساب مثلثات",
                grade = SecondaryGrade.GRADE_ONE,
                date = today,
                startTimeLabel = "02:00 م",
                endTimeLabel = "03:30 م",
                studentCount = 28,
                status = ClassSessionStatus.COMPLETED,
                topicNote = "حل معادلات الدرجة الثانية وتطبيقات المميز",
            )
            list += ClassSession(
                id = "cls-today-live",
                groupId = "grp-3a",
                groupName = "مجموعة القمة — تفاضل وتكامل",
                grade = SecondaryGrade.GRADE_THREE,
                date = today,
                startTimeLabel = "04:00 م",
                endTimeLabel = "05:30 م",
                studentCount = 34,
                status = ClassSessionStatus.LIVE,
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
                studentCount = 24,
                status = ClassSessionStatus.UPCOMING,
                type = ClassSessionType.EXCEPTIONAL,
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
                    studentCount = 26,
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
                    studentCount = 22,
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
                    studentCount = 31,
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
                    studentCount = 19,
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
                    studentCount = 36,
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
                    studentCount = 25,
                    status = ClassSessionStatus.UPCOMING,
                )
            }

            return list.sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        }
    }
}
