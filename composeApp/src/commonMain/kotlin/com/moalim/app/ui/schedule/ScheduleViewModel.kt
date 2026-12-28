package com.moalim.app.ui.schedule

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.CalendarDayCell
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.domain.schedule.ScheduleFilterEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class CalendarViewMode(val arabicLabel: String) {
    MONTHLY("شهري"),
    WEEKLY("أسبوعي"),
    DAILY("يومي"),
}

data class ScheduleGroupFilterOption(
    val id: String,
    val label: String,
    val grade: SecondaryGrade,
)

data class ScheduleUiState(
    val today: LocalDate,
    val selectedDate: LocalDate,
    val displayedAnchorDate: LocalDate,
    val calendarMode: CalendarViewMode = CalendarViewMode.MONTHLY,
    val selectedGrade: SecondaryGrade? = null,
    val selectedGroupId: String? = null,
    val availableGroupsForFilter: List<ScheduleGroupFilterOption> = emptyList(),
    val selectedContentFilter: ClassContentType? = null,
    val selectedStatusFilter: ClassStatusFilter = ClassStatusFilter.ALL,
    val selectedTypeFilter: ClassSessionType? = null,
    val dayOffDates: Set<LocalDate> = emptySet(),
    val isSelectedDayOff: Boolean = false,
    val isDrawerOpen: Boolean = true,
    val previewSessionId: String? = null,
    val visibleDays: List<CalendarDayCell> = emptyList(),
    val indicatorsByDate: Map<LocalDate, List<SecondaryGrade>> = emptyMap(),
    val sessionsByDate: Map<LocalDate, List<ClassSession>> = emptyMap(),
    val selectedDaySessions: List<ClassSession> = emptyList(),
    val totalSessionsOnSelectedDay: Int = 0,
    val headerTitle: String = "",
    val selectedDateLabel: String = "",
    val todaySubtitle: String = "",
) {
    val hasActiveFilters: Boolean
        get() = selectedGrade != null ||
            selectedGroupId != null ||
            selectedContentFilter != null ||
            selectedStatusFilter != ClassStatusFilter.ALL ||
            selectedTypeFilter != null

    val previewSession: ClassSession?
        get() = previewSessionId?.let { id ->
            selectedDaySessions.firstOrNull { it.id == id }
                ?: sessionsByDate.values.flatten().firstOrNull { it.id == id }
        }
}

class ScheduleViewModel(
    private val scheduleRepository: ScheduleRepository,
    dateProvider: DateProvider,
    private val groupsRepository: GroupsRepository? = null,
) : ViewModel() {
    private val today: LocalDate = dateProvider.today()

    private val _uiState = MutableStateFlow(
        buildState(
            selectedDate = today,
            displayedAnchorDate = today,
            calendarMode = CalendarViewMode.MONTHLY,
            selectedGrade = null,
            selectedGroupId = null,
            selectedContentFilter = null,
            selectedStatusFilter = ClassStatusFilter.ALL,
            selectedTypeFilter = null,
            isDrawerOpen = true,
            previewSessionId = null,
        ),
    )
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    val sessionsSource: StateFlow<List<ClassSession>> = scheduleRepository.sessions
    val dayOffSource: StateFlow<Set<LocalDate>> = scheduleRepository.dayOffDates
    val groupsSource: StateFlow<List<StudyGroup>>? = groupsRepository?.groups

    fun refresh() {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun selectDate(date: LocalDate) {
        val current = _uiState.value
        val nextAnchor = if (
            current.calendarMode == CalendarViewMode.MONTHLY &&
            (date.month != current.displayedAnchorDate.month || date.year != current.displayedAnchorDate.year)
        ) {
            date
        } else {
            current.displayedAnchorDate
        }
        _uiState.value = buildState(
            selectedDate = date,
            displayedAnchorDate = nextAnchor,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = true,
            previewSessionId = null,
        )
    }

    fun setCalendarMode(mode: CalendarViewMode) {
        val current = _uiState.value
        if (current.calendarMode == mode) return
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.selectedDate,
            calendarMode = mode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun navigatePreviousPeriod() {
        val current = _uiState.value
        val nextAnchor = when (current.calendarMode) {
            CalendarViewMode.DAILY -> current.displayedAnchorDate.minus(1, DateTimeUnit.DAY)
            CalendarViewMode.WEEKLY -> current.displayedAnchorDate.minus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> LocalDate(
                current.displayedAnchorDate.year,
                current.displayedAnchorDate.month,
                1,
            ).minus(1, DateTimeUnit.MONTH)
        }
        val nextSelected = when (current.calendarMode) {
            CalendarViewMode.DAILY -> current.selectedDate.minus(1, DateTimeUnit.DAY)
            CalendarViewMode.WEEKLY -> current.selectedDate.minus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> nextAnchor
        }
        _uiState.value = buildState(
            selectedDate = nextSelected,
            displayedAnchorDate = nextAnchor,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = null,
        )
    }

    fun navigateNextPeriod() {
        val current = _uiState.value
        val nextAnchor = when (current.calendarMode) {
            CalendarViewMode.DAILY -> current.displayedAnchorDate.plus(1, DateTimeUnit.DAY)
            CalendarViewMode.WEEKLY -> current.displayedAnchorDate.plus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> LocalDate(
                current.displayedAnchorDate.year,
                current.displayedAnchorDate.month,
                1,
            ).plus(1, DateTimeUnit.MONTH)
        }
        val nextSelected = when (current.calendarMode) {
            CalendarViewMode.DAILY -> current.selectedDate.plus(1, DateTimeUnit.DAY)
            CalendarViewMode.WEEKLY -> current.selectedDate.plus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> nextAnchor
        }
        _uiState.value = buildState(
            selectedDate = nextSelected,
            displayedAnchorDate = nextAnchor,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = null,
        )
    }

    fun jumpToToday() {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = today,
            displayedAnchorDate = today,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = null,
        )
    }

    fun selectGradeFilter(grade: SecondaryGrade?) {
        val current = _uiState.value
        val availableAfterGrade = computeGroupOptions(grade)
        val retainedGroupId = current.selectedGroupId?.takeIf { id ->
            availableAfterGrade.any { it.id == id }
        }
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = grade,
            selectedGroupId = retainedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun selectGroupFilter(groupId: String?) {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = groupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun selectContentFilter(content: ClassContentType?) {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = content,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun selectStatusFilter(filter: ClassStatusFilter) {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = filter,
            selectedTypeFilter = current.selectedTypeFilter,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun selectTypeFilter(type: ClassSessionType?) {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedGroupId = current.selectedGroupId,
            selectedContentFilter = current.selectedContentFilter,
            selectedStatusFilter = current.selectedStatusFilter,
            selectedTypeFilter = type,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun clearFilters() {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = null,
            selectedGroupId = null,
            selectedContentFilter = null,
            selectedStatusFilter = ClassStatusFilter.ALL,
            selectedTypeFilter = null,
            isDrawerOpen = current.isDrawerOpen,
            previewSessionId = current.previewSessionId,
        )
    }

    fun toggleSelectedDayOff() {
        scheduleRepository.toggleDayOff(_uiState.value.selectedDate)
        refresh()
    }

    fun setDrawerOpen(open: Boolean) {
        val current = _uiState.value
        _uiState.value = current.copy(
            isDrawerOpen = open,
            previewSessionId = if (open) current.previewSessionId else null,
        )
    }

    fun openSessionPreview(sessionId: String?) {
        val current = _uiState.value
        _uiState.value = current.copy(
            isDrawerOpen = true,
            previewSessionId = sessionId,
        )
    }

    private fun computeGroupOptions(selectedGrade: SecondaryGrade?): List<ScheduleGroupFilterOption> {
        val fromRepo = groupsRepository?.groups?.value?.map { group ->
            ScheduleGroupFilterOption(
                id = group.id,
                label = group.displayName,
                grade = group.grade,
            )
        }
        val base = if (!fromRepo.isNullOrEmpty()) {
            fromRepo
        } else {
            scheduleRepository.sessions.value
                .distinctBy { it.groupId }
                .map { session ->
                    ScheduleGroupFilterOption(
                        id = session.groupId,
                        label = session.groupName,
                        grade = session.grade,
                    )
                }
        }
        return if (selectedGrade == null) {
            base
        } else {
            base.filter { it.grade == selectedGrade }
        }
    }

    private fun buildState(
        selectedDate: LocalDate,
        displayedAnchorDate: LocalDate,
        calendarMode: CalendarViewMode,
        selectedGrade: SecondaryGrade?,
        selectedGroupId: String?,
        selectedContentFilter: ClassContentType?,
        selectedStatusFilter: ClassStatusFilter,
        selectedTypeFilter: ClassSessionType?,
        isDrawerOpen: Boolean,
        previewSessionId: String?,
    ): ScheduleUiState {
        val dayOffDates = scheduleRepository.dayOffDates.value
        val availableGroups = computeGroupOptions(selectedGrade)

        val visibleDays = when (calendarMode) {
            CalendarViewMode.DAILY,
            CalendarViewMode.WEEKLY,
            -> CalendarCalculator.weekDaysContaining(displayedAnchorDate)

            CalendarViewMode.MONTHLY -> CalendarCalculator.monthGridDays(
                year = displayedAnchorDate.year,
                month = displayedAnchorDate.month,
            )
        }
        val rangeStart = minOf(visibleDays.first().date, selectedDate)
        val rangeEnd = maxOf(visibleDays.last().date, selectedDate)
        val allSessions = scheduleRepository.sessionsInRange(rangeStart, rangeEnd)
        val headerTitle = when (calendarMode) {
            CalendarViewMode.DAILY -> CalendarCalculator.formatFullArabicDate(selectedDate)
            CalendarViewMode.WEEKLY -> CalendarCalculator.formatWeekRangeLabel(displayedAnchorDate)
            CalendarViewMode.MONTHLY -> CalendarCalculator.formatArabicMonthYear(
                year = displayedAnchorDate.year,
                month = displayedAnchorDate.month,
            )
        }

        val totalOnDay = allSessions.count { it.date == selectedDate }
        val filteredAll = ScheduleFilterEngine.filterSessions(
            sessions = allSessions,
            gradeFilter = selectedGrade,
            statusFilter = selectedStatusFilter,
            groupIdFilter = selectedGroupId,
            contentFilter = selectedContentFilter,
            typeFilter = selectedTypeFilter,
        )
        val filteredForDay = filteredAll.filter { it.date == selectedDate }
        val indicatorsByDate = ScheduleFilterEngine.gradesByDate(
            sessions = allSessions,
            gradeFilter = selectedGrade,
            statusFilter = selectedStatusFilter,
            groupIdFilter = selectedGroupId,
            contentFilter = selectedContentFilter,
            typeFilter = selectedTypeFilter,
        )
        val sessionsByDate = filteredAll.groupBy { it.date }

        return ScheduleUiState(
            today = today,
            selectedDate = selectedDate,
            displayedAnchorDate = displayedAnchorDate,
            calendarMode = calendarMode,
            selectedGrade = selectedGrade,
            selectedGroupId = selectedGroupId,
            availableGroupsForFilter = availableGroups,
            selectedContentFilter = selectedContentFilter,
            selectedStatusFilter = selectedStatusFilter,
            selectedTypeFilter = selectedTypeFilter,
            dayOffDates = dayOffDates,
            isSelectedDayOff = selectedDate in dayOffDates,
            isDrawerOpen = isDrawerOpen,
            previewSessionId = previewSessionId,
            visibleDays = visibleDays,
            indicatorsByDate = indicatorsByDate,
            sessionsByDate = sessionsByDate,
            selectedDaySessions = filteredForDay,
            totalSessionsOnSelectedDay = totalOnDay,
            headerTitle = headerTitle,
            selectedDateLabel = CalendarCalculator.formatFullArabicDate(selectedDate),
            todaySubtitle = "${CalendarCalculator.formatArabicMonthYear(today.year, today.month)} • اليوم: ${CalendarCalculator.formatFullArabicDate(today)}",
        )
    }
}
