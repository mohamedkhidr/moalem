package com.moalim.app.ui.schedule

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.DateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

data class ExceptionalTimeOption(
    val startLabel: String,
    val endLabel: String,
    val durationMinutes: Int,
) {
    val displayLabel: String
        get() = "$startLabel - $endLabel ($durationMinutes دقيقة)"
}

data class AddExceptionalClassUiState(
    val availableGrades: List<SecondaryGrade> = SecondaryGrade.DEFAULT_SUPPORTED_GRADES.sortedBy { it.ordinal },
    val selectedGrade: SecondaryGrade = SecondaryGrade.GRADE_ONE,
    val availableGroups: List<StudyGroup> = emptyList(),
    val selectedGroup: StudyGroup? = null,
    val dateOptions: List<LocalDate> = emptyList(),
    val selectedDate: LocalDate,
    val timeOptions: List<ExceptionalTimeOption> = DEFAULT_TIME_OPTIONS,
    val selectedTimeOption: ExceptionalTimeOption = DEFAULT_TIME_OPTIONS[2],
    val selectedContentType: ClassContentType = ClassContentType.EXPLANATION,
    val topicNote: String = "",
    val groupError: String? = null,
    val createdSession: ClassSession? = null,
) {
    val fixedType: ClassSessionType
        get() = ClassSessionType.EXCEPTIONAL

    companion object {
        val DEFAULT_TIME_OPTIONS = listOf(
            ExceptionalTimeOption("10:00 ص", "11:00 ص", 60),
            ExceptionalTimeOption("02:00 م", "03:30 م", 90),
            ExceptionalTimeOption("04:00 م", "05:30 م", 90),
            ExceptionalTimeOption("06:00 م", "08:00 م", 120),
            ExceptionalTimeOption("08:00 م", "09:30 م", 90),
        )
    }
}

class AddExceptionalClassViewModel(
    private val groupsRepository: GroupsRepository,
    private val scheduleRepository: ScheduleRepository,
    dateProvider: DateProvider,
    private val sessionRepository: SessionRepository? = null,
) : ViewModel() {
    private val today: LocalDate = dateProvider.today()

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<AddExceptionalClassUiState> = _uiState.asStateFlow()

    fun onGradeSelected(grade: SecondaryGrade) {
        val matching = groupsRepository.groupsByGrade(grade)
        _uiState.update {
            it.copy(
                selectedGrade = grade,
                availableGroups = matching,
                selectedGroup = matching.firstOrNull(),
                groupError = null,
            )
        }
    }

    fun onGroupSelected(group: StudyGroup) {
        _uiState.update { it.copy(selectedGroup = group, groupError = null) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onTimeOptionSelected(option: ExceptionalTimeOption) {
        _uiState.update { it.copy(selectedTimeOption = option) }
    }

    fun onContentTypeSelected(contentType: ClassContentType) {
        _uiState.update { it.copy(selectedContentType = contentType) }
    }

    fun onTopicNoteChange(note: String) {
        _uiState.update { it.copy(topicNote = note) }
    }

    fun submit(): Boolean {
        val current = _uiState.value
        val group = current.selectedGroup
        if (group == null) {
            _uiState.update { it.copy(groupError = "يرجى اختيار مجموعة لهذا الصف") }
            return false
        }

        val created = scheduleRepository.createExceptionalClass(
            group = group,
            date = current.selectedDate,
            startTimeLabel = current.selectedTimeOption.startLabel,
            endTimeLabel = current.selectedTimeOption.endLabel,
            topicNote = current.topicNote,
            contentType = current.selectedContentType,
        )
        _uiState.update { it.copy(createdSession = created) }
        return true
    }

    private fun buildInitialState(): AddExceptionalClassUiState {
        val supported = sessionRepository?.sessionState?.value?.orderedSupportedGrades
            ?.takeIf { it.isNotEmpty() }
            ?: SecondaryGrade.DEFAULT_SUPPORTED_GRADES.sortedBy { it.ordinal }
        val groupGrades = groupsRepository.groups.value.map { it.grade }
        val availableGrades = (supported + groupGrades).distinct().sortedBy { it.ordinal }
        val grade = availableGrades.firstOrNull { groupsRepository.groupsByGrade(it).isNotEmpty() }
            ?: availableGrades.first()
        val groups = groupsRepository.groupsByGrade(grade)
        val dates = (0..13).map { offset -> today.plus(offset, DateTimeUnit.DAY) }
        return AddExceptionalClassUiState(
            availableGrades = availableGrades,
            selectedGrade = grade,
            availableGroups = groups,
            selectedGroup = groups.firstOrNull(),
            dateOptions = dates,
            selectedDate = today,
        )
    }
}
