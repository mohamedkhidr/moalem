package com.moalim.app.ui.attendance

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.AttendanceSummary
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.QrCheckInResult
import com.moalim.app.domain.model.StudentAttendanceEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class QrFeedbackBanner(
    val message: String,
    val isError: Boolean,
)

data class AttendanceUiState(
    val session: ClassSession? = null,
    val roster: List<StudentAttendanceEntry> = emptyList(),
    val filteredRoster: List<StudentAttendanceEntry> = emptyList(),
    val summary: AttendanceSummary = AttendanceSummary(0, 0, 0, 0),
    val searchQuery: String = "",
    val qrInput: String = "",
    val qrFeedback: QrFeedbackBanner? = null,
    val isCompleted: Boolean = false,
)

class AttendanceViewModel(
    private val classId: String,
    private val scheduleRepository: ScheduleRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(buildState(searchQuery = "", qrInput = "", qrFeedback = null, isCompleted = false))
    val uiState: StateFlow<AttendanceUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        val current = _uiState.value
        _uiState.value = buildState(
            searchQuery = query,
            qrInput = current.qrInput,
            qrFeedback = current.qrFeedback,
            isCompleted = current.isCompleted,
        )
    }

    fun onQrInputChange(code: String) {
        _uiState.update { it.copy(qrInput = code) }
    }

    fun submitQrCode(rawCode: String = _uiState.value.qrInput): QrCheckInResult {
        val result = scheduleRepository.checkInByQrCode(classId, rawCode)
        val banner = when (result) {
            is QrCheckInResult.CheckedIn -> QrFeedbackBanner(
                message = "تم تسجيل حضور ${result.studentName} بنجاح عبر QR",
                isError = false,
            )

            is QrCheckInResult.AlreadyPresent -> QrFeedbackBanner(
                message = "الطالب ${result.studentName} مسجّل حاضر بالفعل",
                isError = false,
            )

            is QrCheckInResult.NotFound -> QrFeedbackBanner(
                message = if (result.code.isBlank()) {
                    "يرجى إدخال أو مسح رمز QR للطالب"
                } else {
                    "لم يتم العثور على طالب برمز QR: ${result.code}"
                },
                isError = true,
            )
        }

        val current = _uiState.value
        _uiState.value = buildState(
            searchQuery = current.searchQuery,
            qrInput = if (result is QrCheckInResult.NotFound) current.qrInput else "",
            qrFeedback = banner,
            isCompleted = current.isCompleted,
        )
        return result
    }

    fun markStudent(studentId: String, status: AttendanceStatus) {
        scheduleRepository.markStudentAttendance(classId, studentId, status)
        val current = _uiState.value
        _uiState.value = buildState(
            searchQuery = current.searchQuery,
            qrInput = current.qrInput,
            qrFeedback = current.qrFeedback,
            isCompleted = current.isCompleted,
        )
    }

    fun markAllPresent() {
        scheduleRepository.markAllPresent(classId)
        val current = _uiState.value
        _uiState.value = buildState(
            searchQuery = current.searchQuery,
            qrInput = current.qrInput,
            qrFeedback = QrFeedbackBanner(
                message = "تم تسجيل حضور جميع الطلاب في الحصة",
                isError = false,
            ),
            isCompleted = current.isCompleted,
        )
    }

    fun finishAndCompleteClass(): Boolean {
        val completed = scheduleRepository.completeClass(classId)
        if (completed) {
            val current = _uiState.value
            _uiState.value = buildState(
                searchQuery = current.searchQuery,
                qrInput = "",
                qrFeedback = current.qrFeedback,
                isCompleted = true,
            )
        }
        return completed
    }

    private fun buildState(
        searchQuery: String,
        qrInput: String,
        qrFeedback: QrFeedbackBanner?,
        isCompleted: Boolean,
    ): AttendanceUiState {
        val session = scheduleRepository.getSessionById(classId)
        val roster = scheduleRepository.getAttendanceForClass(classId)
        val trimmedQuery = searchQuery.trim()
        val filtered = if (trimmedQuery.isEmpty()) {
            roster
        } else {
            roster.filter { entry ->
                entry.studentName.contains(trimmedQuery, ignoreCase = true) ||
                    entry.qrCode.contains(trimmedQuery, ignoreCase = true)
            }
        }
        return AttendanceUiState(
            session = session,
            roster = roster,
            filteredRoster = filtered,
            summary = AttendanceSummary.fromRoster(roster),
            searchQuery = searchQuery,
            qrInput = qrInput,
            qrFeedback = qrFeedback,
            isCompleted = isCompleted,
        )
    }
}
