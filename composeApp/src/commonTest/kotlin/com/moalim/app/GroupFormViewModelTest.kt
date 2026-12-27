package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.groups.GroupFormViewModel
import kotlinx.datetime.DayOfWeek
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GroupFormViewModelTest {

    @Test
    fun groupFormAllowsEmptyNameAndIncludesFridaySelection() {
        val repo = InMemoryGroupsRepository()
        val vm = GroupFormViewModel(groupId = null, groupsRepository = repo)

        vm.onNameChange("")
        vm.onGradeChange(SecondaryGrade.GRADE_TWO)
        vm.toggleDay(DayOfWeek.SATURDAY)
        vm.toggleDay(DayOfWeek.TUESDAY)
        vm.toggleDay(DayOfWeek.FRIDAY)
        vm.onMonthlyFeeChange("٤٥٠")

        assertTrue(vm.submit())
        val savedId = vm.uiState.value.savedGroupId
        assertNotNull(savedId)

        val saved = repo.getGroupById(savedId)
        assertNotNull(saved)
        assertNull(saved.name)
        assertTrue(saved.displayName.contains("الثاني الثانوي"))
        assertTrue(saved.displayName.contains("الجمعة"))
        assertTrue(DayOfWeek.FRIDAY in saved.daysOfWeek)
        assertEquals(450, saved.monthlyFeeEgp)
    }

    @Test
    fun groupFormValidatesDaysAndFeeAndSupportsEditMode() {
        val repo = InMemoryGroupsRepository()
        val createVm = GroupFormViewModel(groupId = null, groupsRepository = repo)
        createVm.toggleDay(DayOfWeek.SATURDAY)
        createVm.toggleDay(DayOfWeek.TUESDAY)
        createVm.onMonthlyFeeChange("0")

        assertFalse(createVm.submit())
        assertNotNull(createVm.uiState.value.daysError)
        assertNotNull(createVm.uiState.value.feeError)

        val editVm = GroupFormViewModel(groupId = "grp-1a", groupsRepository = repo)
        assertTrue(editVm.uiState.value.isEditMode)
        editVm.onMonthlyFeeChange("520")
        editVm.toggleDay(DayOfWeek.FRIDAY)

        assertTrue(editVm.submit())
        val updated = repo.getGroupById("grp-1a")!!
        assertEquals(520, updated.monthlyFeeEgp)
        assertTrue(DayOfWeek.FRIDAY in updated.daysOfWeek)
    }
}
