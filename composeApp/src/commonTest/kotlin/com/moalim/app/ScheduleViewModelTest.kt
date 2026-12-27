package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.domain.schedule.ScheduleFilterEngine
import com.moalim.app.ui.schedule.CalendarViewMode
import com.moalim.app.ui.schedule.ScheduleViewModel
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ScheduleViewModelTest {

    private class FixedDateProvider(private val fixedDate: LocalDate) : DateProvider {
        override fun today(): LocalDate = fixedDate
    }

    // Sunday, December 27, 2026
    private val fixedToday = LocalDate(2026, Month.DECEMBER, 27)

    @Test
    fun weeklyAndMonthlyGridsRunFromSaturdayToFriday() {
        val weekCells = CalendarCalculator.weekDaysContaining(fixedToday)
        assertEquals(7, weekCells.size)
        assertEquals(DayOfWeek.SATURDAY, weekCells.first().date.dayOfWeek)
        assertEquals(DayOfWeek.FRIDAY, weekCells.last().date.dayOfWeek)
        assertEquals(LocalDate(2026, Month.DECEMBER, 26), weekCells.first().date)

        val monthCells = CalendarCalculator.monthGridDays(2026, Month.DECEMBER)
        assertTrue(monthCells.size % 7 == 0)
        assertEquals(DayOfWeek.SATURDAY, monthCells.first().date.dayOfWeek)
        assertEquals(DayOfWeek.FRIDAY, monthCells.last().date.dayOfWeek)
    }

    @Test
    fun selectingDaysUpdatesSideClassListImmediatelyIncludingEmptyDay() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val viewModel = ScheduleViewModel(repository, dateProvider)

        // Today (Sunday) has 3 seeded sessions (completed, live, upcoming exceptional)
        assertEquals(fixedToday, viewModel.uiState.value.selectedDate)
        assertEquals(3, viewModel.uiState.value.selectedDaySessions.size)
        assertTrue(viewModel.uiState.value.selectedDaySessions.any { it.type == ClassSessionType.EXCEPTIONAL })

        // Select Thursday (empty day in seeded week starting Sat Dec 26 -> Thu Dec 31)
        val thursday = LocalDate(2026, Month.DECEMBER, 26).plus(5, DateTimeUnit.DAY)
        viewModel.selectDate(thursday)

        assertEquals(thursday, viewModel.uiState.value.selectedDate)
        assertTrue(viewModel.uiState.value.selectedDaySessions.isEmpty())
        assertEquals(0, viewModel.uiState.value.totalSessionsOnSelectedDay)
    }

    @Test
    fun gradeAndStatusFiltersMatchUpcomingLiveMissedAndCancelledAccurately() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val viewModel = ScheduleViewModel(repository, dateProvider)

        // Upcoming filter on today should match both LIVE and UPCOMING (2 sessions)
        viewModel.selectStatusFilter(ClassStatusFilter.UPCOMING)
        assertEquals(2, viewModel.uiState.value.selectedDaySessions.size)
        assertTrue(
            viewModel.uiState.value.selectedDaySessions.all {
                it.status == ClassSessionStatus.UPCOMING || it.status == ClassSessionStatus.LIVE
            },
        )

        // Combine with Grade 2 -> only the Grade 2 upcoming exceptional session remains
        viewModel.selectGradeFilter(SecondaryGrade.GRADE_TWO)
        assertEquals(1, viewModel.uiState.value.selectedDaySessions.size)
        assertEquals(SecondaryGrade.GRADE_TWO, viewModel.uiState.value.selectedDaySessions.first().grade)

        // Missed / Cancelled filter covers both MISSED and CANCELLED
        assertTrue(ScheduleFilterEngine.matchesStatus(ClassSessionStatus.MISSED, ClassStatusFilter.MISSED_OR_CANCELLED))
        assertTrue(ScheduleFilterEngine.matchesStatus(ClassSessionStatus.CANCELLED, ClassStatusFilter.MISSED_OR_CANCELLED))

        // Clearing filters restores all 3 sessions on today
        viewModel.clearFilters()
        assertEquals(3, viewModel.uiState.value.selectedDaySessions.size)
    }

    @Test
    fun switchingToMonthlyModeAndNavigatingPeriodsPreservesFilters() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val viewModel = ScheduleViewModel(repository, dateProvider)

        viewModel.selectGradeFilter(SecondaryGrade.GRADE_THREE)
        viewModel.setCalendarMode(CalendarViewMode.MONTHLY)

        assertEquals(CalendarViewMode.MONTHLY, viewModel.uiState.value.calendarMode)
        assertEquals(SecondaryGrade.GRADE_THREE, viewModel.uiState.value.selectedGrade)
        assertTrue(viewModel.uiState.value.visibleDays.size >= 28)

        viewModel.navigateNextPeriod()
        assertEquals(Month.JANUARY, viewModel.uiState.value.displayedAnchorDate.month)
        assertEquals(2027, viewModel.uiState.value.displayedAnchorDate.year)

        viewModel.jumpToToday()
        assertEquals(fixedToday, viewModel.uiState.value.selectedDate)
        assertNotNull(repository.getSessionById("cls-today-live"))
        assertNotNull(repository.activeLiveSession())
    }

    @Test
    fun fiveAxisFiltersAndCascadingGroupFilterWorkTogether() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val groupsRepository = InMemoryGroupsRepository()
        val viewModel = ScheduleViewModel(repository, dateProvider, groupsRepository)

        // Default mode matches Stitch Monthly view
        assertEquals(CalendarViewMode.MONTHLY, viewModel.uiState.value.calendarMode)

        // Content filter narrows today's 3 sessions (EXAM, EXPLANATION, REVIEW) to 1
        viewModel.selectContentFilter(ClassContentType.EXAM)
        assertEquals(1, viewModel.uiState.value.selectedDaySessions.size)
        assertEquals(ClassContentType.EXAM, viewModel.uiState.value.selectedDaySessions.first().contentType)

        // Cascading Grade -> Group filter only exposes groups for selected grade
        viewModel.clearFilters()
        viewModel.selectGradeFilter(SecondaryGrade.GRADE_ONE)
        assertTrue(viewModel.uiState.value.availableGroupsForFilter.all { it.grade == SecondaryGrade.GRADE_ONE })

        val firstGradeGroup = viewModel.uiState.value.availableGroupsForFilter.first()
        viewModel.selectGroupFilter(firstGradeGroup.id)
        assertEquals(firstGradeGroup.id, viewModel.uiState.value.selectedGroupId)

        // Switching grade clears incompatible group selection
        viewModel.selectGradeFilter(SecondaryGrade.GRADE_THREE)
        assertEquals(null, viewModel.uiState.value.selectedGroupId)
        assertTrue(viewModel.uiState.value.availableGroupsForFilter.all { it.grade == SecondaryGrade.GRADE_THREE })
    }

    @Test
    fun dailyModeDayOffToggleAndCollapsibleDrawerWorkCorrectly() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val viewModel = ScheduleViewModel(repository, dateProvider)

        viewModel.setCalendarMode(CalendarViewMode.DAILY)
        assertEquals(CalendarViewMode.DAILY, viewModel.uiState.value.calendarMode)

        viewModel.navigateNextPeriod()
        assertEquals(fixedToday.plus(1, DateTimeUnit.DAY), viewModel.uiState.value.selectedDate)

        // Day off toggle updates state cleanly
        assertEquals(false, viewModel.uiState.value.isSelectedDayOff)
        viewModel.toggleSelectedDayOff()
        assertTrue(viewModel.uiState.value.isSelectedDayOff)
        viewModel.toggleSelectedDayOff()
        assertEquals(false, viewModel.uiState.value.isSelectedDayOff)

        // Collapsible drawer and inline session preview
        viewModel.jumpToToday()
        val liveId = viewModel.uiState.value.selectedDaySessions.first().id
        viewModel.openSessionPreview(liveId)
        assertEquals(liveId, viewModel.uiState.value.previewSession?.id)
        assertTrue(viewModel.uiState.value.isDrawerOpen)

        viewModel.setDrawerOpen(false)
        assertEquals(false, viewModel.uiState.value.isDrawerOpen)
        assertEquals(null, viewModel.uiState.value.previewSession)
    }
}
