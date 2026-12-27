package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.ui.groups.GroupDetailsTab
import com.moalim.app.ui.groups.GroupDetailsViewModel
import com.moalim.app.ui.groups.GroupsViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GroupsViewModelTest {

    private class FixedDateProvider(private val date: LocalDate) : DateProvider {
        override fun today(): LocalDate = date
    }

    private val fixedToday = LocalDate(2026, Month.DECEMBER, 27)

    @Test
    fun groupsDirectoryFiltersByGradeMatchingHomeSchedule() {
        val groupsRepo = InMemoryGroupsRepository()
        val viewModel = GroupsViewModel(groupsRepo)

        assertEquals(6, viewModel.uiState.value.groups.size)

        viewModel.selectGrade(SecondaryGrade.GRADE_ONE)
        assertTrue(viewModel.uiState.value.groups.isNotEmpty())
        assertTrue(viewModel.uiState.value.groups.all { it.grade == SecondaryGrade.GRADE_ONE })

        viewModel.selectGrade(null)
        assertEquals(6, viewModel.uiState.value.groups.size)
    }

    @Test
    fun groupDetailsAppliesExactHomeScheduleStatusFilterLogicAndTabs() {
        val groupsRepo = InMemoryGroupsRepository()
        val scheduleRepo = InMemoryScheduleRepository(FixedDateProvider(fixedToday))
        val detailVm = GroupDetailsViewModel("grp-3a", groupsRepo, scheduleRepo)

        assertNotNull(detailVm.uiState.value.group)
        assertTrue(detailVm.uiState.value.allGroupSessions.isNotEmpty())

        // UPCOMING filter includes both UPCOMING and LIVE (1:1 parity with home schedule)
        detailVm.selectStatusFilter(ClassStatusFilter.UPCOMING)
        assertTrue(
            detailVm.uiState.value.filteredSessions.all {
                it.status == ClassSessionStatus.UPCOMING || it.status == ClassSessionStatus.LIVE
            },
        )

        // Switching to Financial & Students tabs exposes data cleanly
        detailVm.selectTab(GroupDetailsTab.STUDENTS)
        assertEquals(GroupDetailsTab.STUDENTS, detailVm.uiState.value.activeTab)
        assertTrue(detailVm.uiState.value.enrolledStudents.isNotEmpty())

        detailVm.selectTab(GroupDetailsTab.FINANCIAL)
        assertNotNull(detailVm.uiState.value.financialSummary)
    }
}
