package com.moalim.app.ui.schedule

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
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
    WEEKLY("أسبوعي"),
    MONTHLY("شهري"),
}

data class ScheduleUiState(
    val today: LocalDate,
    val selectedDate: LocalDate,
    val displayedAnchorDate: LocalDate,
    val calendarMode: CalendarViewMode = CalendarViewMode.WEEKLY,
    val selectedGrade: SecondaryGrade? = null,
    val selectedStatusFilter: ClassStatusFilter = ClassStatusFilter.ALL,
    val visibleDays: List<CalendarDayCell> = emptyList(),
    val indicatorsByDate: Map<LocalDate, List<SecondaryGrade>> = emptyMap(),
    val selectedDaySessions: List<ClassSession> = emptyList(),
    val totalSessionsOnSelectedDay: Int = 0,
    val headerTitle: String = "",
    val selectedDateLabel: String = "",
) {
    val hasActiveFilters: Boolean
        get() = selectedGrade != null || selectedStatusFilter != ClassStatusFilter.ALL
}

class ScheduleViewModel(
    private val scheduleRepository: ScheduleRepository,
    dateProvider: DateProvider,
) : ViewModel() {
    private val today: LocalDate = dateProvider.today()

    private val _uiState = MutableStateFlow(
        buildState(
            selectedDate = today,
            displayedAnchorDate = today,
            calendarMode = CalendarViewMode.WEEKLY,
            selectedGrade = null,
            selectedStatusFilter = ClassStatusFilter.ALL,
        ),
    )
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    val sessionsSource: StateFlow<List<ClassSession>> = scheduleRepository.sessions

    fun refresh() {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedStatusFilter = current.selectedStatusFilter,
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
            selectedStatusFilter = current.selectedStatusFilter,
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
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun navigatePreviousPeriod() {
        val current = _uiState.value
        val nextAnchor = when (current.calendarMode) {
            CalendarViewMode.WEEKLY -> current.displayedAnchorDate.minus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> LocalDate(
                current.displayedAnchorDate.year,
                current.displayedAnchorDate.month,
                1,
            ).minus(1, DateTimeUnit.MONTH)
        }
        val nextSelected = when (current.calendarMode) {
            CalendarViewMode.WEEKLY -> current.selectedDate.minus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> nextAnchor
        }
        _uiState.value = buildState(
            selectedDate = nextSelected,
            displayedAnchorDate = nextAnchor,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun navigateNextPeriod() {
        val current = _uiState.value
        val nextAnchor = when (current.calendarMode) {
            CalendarViewMode.WEEKLY -> current.displayedAnchorDate.plus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> LocalDate(
                current.displayedAnchorDate.year,
                current.displayedAnchorDate.month,
                1,
            ).plus(1, DateTimeUnit.MONTH)
        }
        val nextSelected = when (current.calendarMode) {
            CalendarViewMode.WEEKLY -> current.selectedDate.plus(7, DateTimeUnit.DAY)
            CalendarViewMode.MONTHLY -> nextAnchor
        }
        _uiState.value = buildState(
            selectedDate = nextSelected,
            displayedAnchorDate = nextAnchor,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun jumpToToday() {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = today,
            displayedAnchorDate = today,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun selectGradeFilter(grade: SecondaryGrade?) {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = grade,
            selectedStatusFilter = current.selectedStatusFilter,
        )
    }

    fun selectStatusFilter(filter: ClassStatusFilter) {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = current.selectedGrade,
            selectedStatusFilter = filter,
        )
    }

    fun clearFilters() {
        val current = _uiState.value
        _uiState.value = buildState(
            selectedDate = current.selectedDate,
            displayedAnchorDate = current.displayedAnchorDate,
            calendarMode = current.calendarMode,
            selectedGrade = null,
            selectedStatusFilter = ClassStatusFilter.ALL,
        )
    }

    private fun buildState(
        selectedDate: LocalDate,
        displayedAnchorDate: LocalDate,
        calendarMode: CalendarViewMode,
        selectedGrade: SecondaryGrade?,
        selectedStatusFilter: ClassStatusFilter,
    ): ScheduleUiState {
        val allSessions = scheduleRepository.sessions.value
        val visibleDays = when (calendarMode) {
            CalendarViewMode.WEEKLY -> CalendarCalculator.weekDaysContaining(displayedAnchorDate)
            CalendarViewMode.MONTHLY -> CalendarCalculator.monthGridDays(
                year = displayedAnchorDate.year,
                month = displayedAnchorDate.month,
            )
        }
        val headerTitle = when (calendarMode) {
            CalendarViewMode.WEEKLY -> CalendarCalculator.formatWeekRangeLabel(displayedAnchorDate)
            CalendarViewMode.MONTHLY -> CalendarCalculator.formatArabicMonthYear(
                year = displayedAnchorDate.year,
                month = displayedAnchorDate.month,
            )
        }
        val totalOnDay = allSessions.count { it.date == selectedDate }
        val filteredForDay = ScheduleFilterEngine.filterForDate(
            sessions = allSessions,
            date = selectedDate,
            gradeFilter = selectedGrade,
            statusFilter = selectedStatusFilter,
        )
        val indicatorsByDate = ScheduleFilterEngine.gradesByDate(
            sessions = allSessions,
            gradeFilter = selectedGrade,
            statusFilter = selectedStatusFilter,
        )

        return ScheduleUiState(
            today = today,
            selectedDate = selectedDate,
            displayedAnchorDate = displayedAnchorDate,
            calendarMode = calendarMode,
            selectedGrade = selectedGrade,
            selectedStatusFilter = selectedStatusFilter,
            visibleDays = visibleDays,
            indicatorsByDate = indicatorsByDate,
            selectedDaySessions = filteredForDay,
            totalSessionsOnSelectedDay = totalOnDay,
            headerTitle = headerTitle,
            selectedDateLabel = CalendarCalculator.formatFullArabicDate(selectedDate),
        )
    }
}
