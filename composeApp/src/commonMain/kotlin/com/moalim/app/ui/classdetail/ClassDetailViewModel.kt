package com.moalim.app.ui.classdetail

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.AttendanceSummary
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.schedule.DateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

enum class ClassDetailDialog {
    RESCHEDULE,
    CANCEL,
    CREATE_MAKEUP,
}

data class ClassDetailUiState(
    val session: ClassSession? = null,
    val roster: List<StudentAttendanceEntry> = emptyList(),
    val summary: AttendanceSummary = AttendanceSummary(0, 0, 0, 0),
    val lessonNotesDraft: String = "",
    val isRosterUnlockedForEditing: Boolean = false,
    val activeDialog: ClassDetailDialog? = null,
    val availableDateOptions: List<LocalDate> = emptyList(),
    val feedbackMessage: String? = null,
    val createdMakeupSession: ClassSession? = null,
) {
    val canCreateMakeup: Boolean
        get() = session?.status == ClassSessionStatus.MISSED ||
            session?.status == ClassSessionStatus.CANCELLED
}

class ClassDetailViewModel(
    private val classId: String,
    private val scheduleRepository: ScheduleRepository,
    dateProvider: DateProvider,
) : ViewModel() {
    private val today: LocalDate = dateProvider.today()
    private val dateOptions: List<LocalDate> = (0..13).map { offset ->
        today.plus(offset, DateTimeUnit.DAY)
    }

    val sessionsSource: StateFlow<List<ClassSession>> = scheduleRepository.sessions
    val attendanceSource: StateFlow<Map<String, List<StudentAttendanceEntry>>> =
        scheduleRepository.attendanceByClass

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<ClassDetailUiState> = _uiState.asStateFlow()

    fun refreshFromRepository() {
        val session = scheduleRepository.getSessionById(classId)
        val roster = scheduleRepository.getAttendanceForClass(classId)
        val linkedMakeup = session?.createdMakeupSessionId?.let { scheduleRepository.getSessionById(it) }
        _uiState.update { current ->
            current.copy(
                session = session,
                roster = roster,
                summary = AttendanceSummary.fromRoster(roster),
                lessonNotesDraft = if (current.lessonNotesDraft.isEmpty() && !session?.topicNote.isNullOrBlank()) {
                    session.topicNote.orEmpty()
                } else {
                    current.lessonNotesDraft
                },
                createdMakeupSession = linkedMakeup ?: current.createdMakeupSession,
            )
        }
    }

    fun startAttendance(): Boolean {
        val started = scheduleRepository.startAttendance(classId)
        if (started) {
            refreshFromRepository()
        }
        return started
    }

    fun openDialog(dialog: ClassDetailDialog) {
        if (dialog == ClassDetailDialog.CREATE_MAKEUP && !_uiState.value.canCreateMakeup) {
            return
        }
        _uiState.update { it.copy(activeDialog = dialog) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(activeDialog = null) }
    }

    fun confirmReschedule(
        newDate: LocalDate,
        startTimeLabel: String,
        endTimeLabel: String,
    ): Boolean {
        val success = scheduleRepository.rescheduleClass(
            classId = classId,
            newDate = newDate,
            newStartTimeLabel = startTimeLabel,
            newEndTimeLabel = endTimeLabel,
        )
        if (success) {
            refreshFromRepository()
            _uiState.update {
                it.copy(
                    activeDialog = null,
                    feedbackMessage = "تمت إعادة جدولة الحصة بنجاح",
                )
            }
        }
        return success
    }

    fun confirmCancel(reason: String): Boolean {
        val success = scheduleRepository.cancelClass(classId = classId, reason = reason)
        if (success) {
            refreshFromRepository()
            _uiState.update {
                it.copy(
                    activeDialog = null,
                    feedbackMessage = "تم إلغاء الحصة ويمكنك إنشاء حصة تعويضية الآن",
                )
            }
        }
        return success
    }

    fun confirmCreateMakeup(
        date: LocalDate,
        startTimeLabel: String,
        endTimeLabel: String,
        note: String,
    ): ClassSession? {
        val created = scheduleRepository.createMakeupClass(
            sourceClassId = classId,
            date = date,
            startTimeLabel = startTimeLabel,
            endTimeLabel = endTimeLabel,
            topicNote = note,
        )
        if (created != null) {
            refreshFromRepository()
            _uiState.update {
                it.copy(
                    activeDialog = null,
                    createdMakeupSession = created,
                    feedbackMessage = "تم إنشاء الحصة التعويضية وإضافتها إلى الجدول",
                )
            }
        }
        return created
    }

    fun onLessonNotesChange(text: String) {
        _uiState.update { it.copy(lessonNotesDraft = text) }
    }

    fun saveLessonNotes() {
        scheduleRepository.updateLessonNotes(classId, _uiState.value.lessonNotesDraft)
        refreshFromRepository()
        _uiState.update { it.copy(feedbackMessage = "تم حفظ ملاحظات الدرس") }
    }

    fun toggleRosterEditLock() {
        _uiState.update { it.copy(isRosterUnlockedForEditing = !it.isRosterUnlockedForEditing) }
    }

    fun updateRosterStatus(studentId: String, status: AttendanceStatus) {
        if (!_uiState.value.isRosterUnlockedForEditing) return
        scheduleRepository.markStudentAttendance(classId, studentId, status)
        refreshFromRepository()
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private fun buildInitialState(): ClassDetailUiState {
        val session = scheduleRepository.getSessionById(classId)
        val roster = scheduleRepository.getAttendanceForClass(classId)
        val linkedMakeup = session?.createdMakeupSessionId?.let { scheduleRepository.getSessionById(it) }
        return ClassDetailUiState(
            session = session,
            roster = roster,
            summary = AttendanceSummary.fromRoster(roster),
            lessonNotesDraft = session?.topicNote.orEmpty(),
            isRosterUnlockedForEditing = false,
            availableDateOptions = dateOptions,
            createdMakeupSession = linkedMakeup,
        )
    }
}
