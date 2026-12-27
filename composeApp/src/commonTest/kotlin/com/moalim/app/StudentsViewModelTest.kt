package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryStudentsRepository
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.students.AddStudentViewModel
import com.moalim.app.ui.students.StudentsViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class StudentsViewModelTest {

    @Test
    fun studentsDirectoryFiltersByGradePaymentAndSearchQuery() {
        val studentsRepo = InMemoryStudentsRepository()
        val groupsRepo = InMemoryGroupsRepository()
        val vm = StudentsViewModel(studentsRepo, groupsRepo)

        assertEquals(8, vm.uiState.value.students.size)

        vm.selectGrade(SecondaryGrade.GRADE_THREE)
        assertTrue(vm.uiState.value.students.all { it.grade == SecondaryGrade.GRADE_THREE })
        assertTrue(vm.uiState.value.availableGroups.all { it.grade == SecondaryGrade.GRADE_THREE })

        vm.selectPaymentStatus(PaymentStatus.OVERDUE)
        assertEquals(1, vm.uiState.value.students.size)
        assertEquals("نور الدين سامي", vm.uiState.value.students.first().fullName)

        vm.selectGrade(null)
        vm.selectPaymentStatus(null)
        vm.onSearchQueryChange("MOALLEM-STU-101")
        assertEquals(1, vm.uiState.value.students.size)
        assertEquals("يوسف أحمد علي", vm.uiState.value.students.first().fullName)
    }

    @Test
    fun addStudentDynamicallyFiltersGroupsByGradeAndUpdatesAutoFeeAndQrPreview() {
        val studentsRepo = InMemoryStudentsRepository()
        val groupsRepo = InMemoryGroupsRepository()
        val vm = AddStudentViewModel(studentsRepo, groupsRepo)

        // Initially Grade 1 -> fee 350
        assertEquals(SecondaryGrade.GRADE_ONE, vm.uiState.value.selectedGrade)
        assertTrue(vm.uiState.value.availableGroups.all { it.grade == SecondaryGrade.GRADE_ONE })
        assertEquals(350, vm.uiState.value.autoCalculatedFeeEgp)

        // Switch to Grade 3 -> groups immediately filter to Grade 3 and fee updates to 500
        vm.onGradeChange(SecondaryGrade.GRADE_THREE)
        assertTrue(vm.uiState.value.availableGroups.all { it.grade == SecondaryGrade.GRADE_THREE })
        assertEquals(500, vm.uiState.value.autoCalculatedFeeEgp)

        // Empty submission blocked
        assertFalse(vm.submit())
        assertNotNull(vm.uiState.value.fullNameError)

        // Valid submission persists student with matching grade, group, fee, and QR code
        vm.onFullNameChange("أحمد مصطفى كامل")
        vm.onPhoneChange("01055566677")
        vm.onParentPhoneChange("01088899900")
        assertTrue(vm.submit())

        val saved = vm.uiState.value.savedStudent
        assertNotNull(saved)
        assertEquals(SecondaryGrade.GRADE_THREE, saved.grade)
        assertEquals(500, saved.monthlyFeeEgp)
        assertTrue(saved.qrCode.startsWith("MOALLEM-STU-"))
    }
}
