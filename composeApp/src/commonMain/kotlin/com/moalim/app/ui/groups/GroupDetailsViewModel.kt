package com.moalim.app.ui.groups

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.GroupFinancialSummary
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.domain.schedule.ScheduleFilterEngine
import com.moalim.app.domain.schedule.SystemDateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class GroupDetailsTab(val arabicLabel: String) {
    CLASSES("الحصص والجدول"),
    STUDENTS("الطلاب المسجلون"),
    FINANCIAL("الملخص المالي"),
}

data class GroupDetailsUiState(
    val group: StudyGroup? = null,
    val allGroups: List<StudyGroup> = emptyList(),
    val activeTab: GroupDetailsTab = GroupDetailsTab.CLASSES,
    val selectedStatusFilter: ClassStatusFilter = ClassStatusFilter.ALL,
    val selectedContentFilter: ClassContentType? = null,
    val selectedTypeFilter: ClassSessionType? = null,
    val allGroupSessions: List<ClassSession> = emptyList(),
    val filteredSessions: List<ClassSession> = emptyList(),
    val enrolledStudents: List<StudentAttendanceEntry> = emptyList(),
    val financialSummary: GroupFinancialSummary? = null,
) {
    val hasActiveFilters: Boolean
        get() = selectedStatusFilter != ClassStatusFilter.ALL ||
            selectedContentFilter != null ||
            selectedTypeFilter != null

    val primaryAttendanceSessionId: String?
        get() = allGroupSessions.firstOrNull { it.status == ClassSessionStatus.LIVE }?.id
            ?: allGroupSessions.firstOrNull { it.status == ClassSessionStatus.UPCOMING }?.id
            ?: allGroupSessions.firstOrNull()?.id
}

class GroupDetailsViewModel(
    private val groupId: String,
    private val groupsRepository: GroupsRepository,
    private val scheduleRepository: ScheduleRepository,
    private val dateProvider: DateProvider = SystemDateProvider,
) : ViewModel() {
    val groupsSource: StateFlow<List<StudyGroup>> = groupsRepository.groups
    val sessionsSource: StateFlow<List<ClassSession>> = scheduleRepository.sessions

    private val _uiState = MutableStateFlow(
        buildState(
            activeTab = GroupDetailsTab.CLASSES,
            selectedStatusFilter = ClassStatusFilter.ALL,
            selectedContentFilter = null,
            selectedTypeFilter = null,
        ),
    )
    val uiState: StateFlow<GroupDetailsUiState> = _uiState.asStateFlow()

    fun refresh() {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedContentFilter = current.selectedContentFilter,
            selectedTypeFilter = current.selectedTypeFilter,
        )
    }

    fun selectTab(tab: GroupDetailsTab) {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = tab,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedContentFilter = current.selectedContentFilter,
            selectedTypeFilter = current.selectedTypeFilter,
        )
    }

    fun selectStatusFilter(filter: ClassStatusFilter) {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = filter,
            selectedContentFilter = current.selectedContentFilter,
            selectedTypeFilter = current.selectedTypeFilter,
        )
    }

    fun selectContentFilter(content: ClassContentType?) {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedContentFilter = content,
            selectedTypeFilter = current.selectedTypeFilter,
        )
    }

    fun selectTypeFilter(type: ClassSessionType?) {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedContentFilter = current.selectedContentFilter,
            selectedTypeFilter = type,
        )
    }

    fun clearFilters() {
        val current = _uiState.value
        _uiState.value = buildState(
            activeTab = current.activeTab,
            selectedStatusFilter = ClassStatusFilter.ALL,
            selectedContentFilter = null,
            selectedTypeFilter = null,
        )
    }

    private fun buildState(
        activeTab: GroupDetailsTab,
        selectedStatusFilter: ClassStatusFilter,
        selectedContentFilter: ClassContentType?,
        selectedTypeFilter: ClassSessionType?,
    ): GroupDetailsUiState {
        val allGroups = groupsRepository.groups.value
        val group = groupsRepository.getGroupById(groupId)
        val today = dateProvider.today()
        val storedSessions = scheduleRepository.sessions.value.filter { it.groupId == groupId }
        val inferredRange = scheduleRepository.sessionsInRange(
            startDate = today.minus(7, DateTimeUnit.DAY),
            endDate = today.plus(60, DateTimeUnit.DAY),
        ).filter { it.groupId == groupId }
        val groupSessions = (storedSessions + inferredRange)
            .distinctBy { it.id }
            .sortedWith(compareBy<ClassSession> { it.date }.thenBy { it.startTimeLabel })
        val filteredSessions = ScheduleFilterEngine.filterSessions(
            sessions = groupSessions,
            gradeFilter = null,
            statusFilter = selectedStatusFilter,
            contentFilter = selectedContentFilter,
            typeFilter = selectedTypeFilter,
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
            allGroups = allGroups,
            activeTab = activeTab,
            selectedStatusFilter = selectedStatusFilter,
            selectedContentFilter = selectedContentFilter,
            selectedTypeFilter = selectedTypeFilter,
            allGroupSessions = groupSessions,
            filteredSessions = filteredSessions,
            enrolledStudents = roster,
            financialSummary = financialSummary,
        )
    }
}
