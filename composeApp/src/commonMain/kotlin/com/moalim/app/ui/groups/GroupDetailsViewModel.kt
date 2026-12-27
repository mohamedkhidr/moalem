package com.moalim.app.ui.groups

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.GroupFinancialSummary
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.ScheduleFilterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GroupDetailsTab(val arabicLabel: String) {
    CLASSES("الحصص والجدول"),
    STUDENTS("الطلاب المسجلون"),
    FINANCIAL("الملخص المالي"),
}

data class GroupDetailsUiState(
    val group: StudyGroup? = null,
    val activeTab: GroupDetailsTab = GroupDetailsTab.CLASSES,
    val selectedStatusFilter: ClassStatusFilter = ClassStatusFilter.ALL,
    val allGroupSessions: List<ClassSession> = emptyList(),
    val filteredSessions: List<ClassSession> = emptyList(),
    val enrolledStudents: List<StudentAttendanceEntry> = emptyList(),
    val financialSummary: GroupFinancialSummary? = null,
)

class GroupDetailsViewModel(
    private val groupId: String,
    private val groupsRepository: GroupsRepository,
    private val scheduleRepository: ScheduleRepository,
) : ViewModel() {
    val groupsSource: StateFlow<List<StudyGroup>> = groupsRepository.groups
    val sessionsSource: StateFlow<List<ClassSession>> = scheduleRepository.sessions

    private val _uiState = MutableStateFlow(
        buildState(
            activeTab = GroupDetailsTab.CLASSES,
            selectedStatusFilter = ClassStatusFilter.ALL,
        ),
    )
    val uiState: StateFlow<GroupDetailsUiState> = _uiState.asStateFlow()

    fun refresh() {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun selectTab(tab: GroupDetailsTab) {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = tab,
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun selectStatusFilter(filter: ClassStatusFilter) {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = filter,
        )
    }

    private fun buildState(
        activeTab: GroupDetailsTab,
        selectedStatusFilter: ClassStatusFilter,
    ): GroupDetailsUiState {
        val group = groupsRepository.getGroupById(groupId)
        val groupSessions = scheduleRepository.sessions.value.filter { it.groupId == groupId }
        val filteredSessions = ScheduleFilterEngine.filterSessions(
            sessions = groupSessions,
            gradeFilter = null,
            statusFilter = selectedStatusFilter,
        )
        val roster = groupSessions.firstOrNull()?.let {
            scheduleRepository.getAttendanceForClass(it.id)
        }.orEmpty()

        val enrolledCount = maxOf(group?.enrolledStudentCount ?: 0, roster.size)
        val financialSummary = group?.let { g ->
            val expected = g.monthlyFeeEgp * enrolledCount
            val paidCount = (enrolledCount * 3) / 4
            val collected = g.monthlyFeeEgp * paidCount
            GroupFinancialSummary(
                monthlyFeeEgp = g.monthlyFeeEgp,
                enrolledStudentsCount = enrolledCount,
                expectedMonthlyRevenueEgp = expected,
                collectedRevenueEgp = collected,
                pendingRevenueEgp = (expected - collected).coerceAtLeast(0),
            )
        }

        return GroupDetailsUiState(
            group = group,
            activeTab = activeTab,
            selectedStatusFilter = selectedStatusFilter,
            allGroupSessions = groupSessions,
            filteredSessions = filteredSessions,
            enrolledStudents = roster,
            financialSummary = financialSummary,
        )
    }
}
