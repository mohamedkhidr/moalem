package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.ui.schedule.AddExceptionalClassViewModel
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AddExceptionalClassViewModelTest {

    private class FixedDateProvider(private val date: LocalDate) : DateProvider {
        override fun today(): LocalDate = date
    }

    private val fixedToday = LocalDate(2026, Month.DECEMBER, 27)

    @Test
    fun standaloneAddClassAlwaysCreatesExceptionalUpcomingSessionOnSelectedDate() {
        val dateProvider = FixedDateProvider(fixedToday)
        val groupsRepo = InMemoryGroupsRepository()
        val scheduleRepo = InMemoryScheduleRepository(dateProvider)
        val vm = AddExceptionalClassViewModel(groupsRepo, scheduleRepo, dateProvider)

        assertEquals(ClassSessionType.EXCEPTIONAL, vm.uiState.value.fixedType)

        vm.onGradeSelected(SecondaryGrade.GRADE_TWO)
        assertTrue(vm.uiState.value.availableGroups.all { it.grade == SecondaryGrade.GRADE_TWO })

        val targetDate = fixedToday.plus(3, DateTimeUnit.DAY)
        vm.onDateSelected(targetDate)
        vm.onTopicNoteChange("مراجعة استثنائية على الديناميكا")

        assertTrue(vm.submit())
        val created = vm.uiState.value.createdSession
        assertNotNull(created)
        assertEquals(ClassSessionType.EXCEPTIONAL, created.type)
        assertEquals(ClassSessionStatus.UPCOMING, created.status)
        assertEquals(targetDate, created.date)
        assertEquals(SecondaryGrade.GRADE_TWO, created.grade)
        assertEquals("مراجعة استثنائية على الديناميكا", created.topicNote)
        assertNotNull(scheduleRepo.getSessionById(created.id))
    }
}
