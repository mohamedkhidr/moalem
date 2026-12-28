package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.data.repository.InMemoryStudentsRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.ui.groups.GroupFormViewModel
import com.moalim.app.ui.schedule.ScheduleViewModel
import com.moalim.app.ui.students.AddStudentViewModel
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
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

    @Test
    fun creatingNewGroupReflectsIntendedClassesOnCalendarAndSyncsNewStudents() {
        val monday = LocalDate(2026, 4, 20)
        val dateProvider = object : DateProvider {
            override fun today(): LocalDate = monday
        }
        val groupsRepo = InMemoryGroupsRepository(seedData = false)
        val studentsRepo = InMemoryStudentsRepository(seedData = false)
        val scheduleRepo = InMemoryScheduleRepository(
            dateProvider = dateProvider,
            seedData = false,
            studentsRepository = studentsRepo,
        )
        val scheduleVm = ScheduleViewModel(scheduleRepo, dateProvider, groupsRepo)

        val formVm = GroupFormViewModel(
            groupId = null,
            groupsRepository = groupsRepo,
            scheduleRepository = scheduleRepo,
        )
        formVm.onNameChange("مجموعة التفوق")
        formVm.onGradeChange(SecondaryGrade.GRADE_THREE)
        // Clear default Sat & Tue, select Monday & Friday
        formVm.toggleDay(DayOfWeek.SATURDAY)
        formVm.toggleDay(DayOfWeek.TUESDAY)
        formVm.toggleDay(DayOfWeek.MONDAY)
        formVm.toggleDay(DayOfWeek.FRIDAY)
        formVm.onStartTimeChange("04:00 م")
        formVm.onDurationChange(90)
        formVm.onMonthlyFeeChange("500")

        assertTrue(formVm.submit())
        val groupId = formVm.uiState.value.savedGroupId!!
        val sessions = scheduleRepo.sessions.value
        assertTrue(sessions.isNotEmpty())
        assertTrue(sessions.all { it.groupId == groupId })
        assertTrue(sessions.all { it.type == ClassSessionType.REGULAR })
        assertTrue(sessions.all { it.status == ClassSessionStatus.UPCOMING })
        assertTrue(sessions.all { it.date.dayOfWeek == DayOfWeek.MONDAY || it.date.dayOfWeek == DayOfWeek.FRIDAY })
        assertTrue(sessions.all { it.startTimeLabel == "04:00 م" && it.endTimeLabel == "05:30 م" })

        scheduleVm.refresh()
        assertEquals(1, scheduleVm.uiState.value.selectedDaySessions.size)
        assertEquals(monday, scheduleVm.uiState.value.selectedDaySessions.first().date)
        assertTrue(LocalDate(2026, 4, 24) in scheduleVm.uiState.value.sessionsByDate)

        // Adding a student to the group reflects in the upcoming scheduled classes roster
        val addStudentVm = AddStudentViewModel(studentsRepo, groupsRepo, scheduleRepo)
        addStudentVm.onGradeChange(SecondaryGrade.GRADE_THREE)
        addStudentVm.onFullNameChange("يوسف محمود")
        addStudentVm.onPhoneChange("01012345678")
        addStudentVm.onParentPhoneChange("01087654321")
        assertTrue(addStudentVm.submit())

        val firstSession = scheduleRepo.sessions.value.first()
        assertEquals(1, firstSession.studentCount)
        assertEquals(listOf("يوسف محمود"), scheduleRepo.getAttendanceForClass(firstSession.id).map { it.studentName })
    }

    @Test
    fun editingGroupUpdatesFutureScheduledClassesWhilePreservingCompletedAndExceptional() {
        val monday = LocalDate(2026, 4, 20)
        val dateProvider = object : DateProvider {
            override fun today(): LocalDate = monday
        }
        val groupsRepo = InMemoryGroupsRepository(seedData = false)
        val studentsRepo = InMemoryStudentsRepository(seedData = false)
        val scheduleRepo = InMemoryScheduleRepository(
            dateProvider = dateProvider,
            seedData = false,
            studentsRepository = studentsRepo,
        )

        val createVm = GroupFormViewModel(null, groupsRepo, scheduleRepo)
        createVm.onNameChange("المجموعة الأولى")
        createVm.toggleDay(DayOfWeek.SATURDAY)
        createVm.toggleDay(DayOfWeek.TUESDAY)
        createVm.toggleDay(DayOfWeek.MONDAY)
        createVm.toggleDay(DayOfWeek.THURSDAY)
        createVm.onMonthlyFeeChange("400")
        assertTrue(createVm.submit())
        val groupId = createVm.uiState.value.savedGroupId!!
        val group = groupsRepo.getGroupById(groupId)!!

        val todaySession = scheduleRepo.sessions.value.first { it.date == monday }
        assertTrue(scheduleRepo.completeClass(todaySession.id, "الدرس الأول"))
        val exceptional = scheduleRepo.createExceptionalClass(
            group = group,
            date = LocalDate(2026, 4, 22),
            startTimeLabel = "02:00 م",
            endTimeLabel = "03:30 م",
            topicNote = "حصة إضافية",
            contentType = ClassContentType.EXPLANATION,
        )

        // Edit group schedule to Sunday & Tuesday at 06:00 م for 120 mins
        val editVm = GroupFormViewModel(groupId, groupsRepo, scheduleRepo)
        editVm.onNameChange("المجموعة المحدثة")
        editVm.toggleDay(DayOfWeek.MONDAY)
        editVm.toggleDay(DayOfWeek.THURSDAY)
        editVm.toggleDay(DayOfWeek.SUNDAY)
        editVm.toggleDay(DayOfWeek.TUESDAY)
        editVm.onStartTimeChange("06:00 م")
        editVm.onDurationChange(120)
        assertTrue(editVm.submit())

        val allSessions = scheduleRepo.sessions.value
        val preservedCompleted = allSessions.firstOrNull { it.id == todaySession.id }
        assertNotNull(preservedCompleted)
        assertEquals(ClassSessionStatus.COMPLETED, preservedCompleted.status)
        assertEquals("المجموعة المحدثة", preservedCompleted.groupName)

        val preservedExceptional = allSessions.firstOrNull { it.id == exceptional.id }
        assertNotNull(preservedExceptional)
        assertEquals(ClassSessionType.EXCEPTIONAL, preservedExceptional.type)

        val upcomingScheduled = allSessions.filter {
            it.type == ClassSessionType.REGULAR && it.status == ClassSessionStatus.UPCOMING
        }
        assertTrue(upcomingScheduled.isNotEmpty())
        assertTrue(upcomingScheduled.all { it.date.dayOfWeek == DayOfWeek.SUNDAY || it.date.dayOfWeek == DayOfWeek.TUESDAY })
        assertTrue(upcomingScheduled.all { it.startTimeLabel == "06:00 م" && it.endTimeLabel == "08:00 م" })
    }

    @Test
    fun computeEndTimeLabelHandlesMorningNoonAfternoonAndMidnightWrap() {
        assertEquals("05:30 م", InMemoryScheduleRepository.computeEndTimeLabel("04:00 م", 90))
        assertEquals("12:30 م", InMemoryScheduleRepository.computeEndTimeLabel("11:00 ص", 90))
        assertEquals("01:00 م", InMemoryScheduleRepository.computeEndTimeLabel("12:00 م", 60))
        assertEquals("12:30 ص", InMemoryScheduleRepository.computeEndTimeLabel("11:30 م", 60))
        assertEquals("01:30 ص", InMemoryScheduleRepository.computeEndTimeLabel("12:00 ص", 90))

        // Time picker 12-hour <-> 24-hour parsing & formatting round-trip
        assertEquals(8 to 15, InMemoryScheduleRepository.parseTime24Hour("08:15 ص"))
        assertEquals("08:15 ص", InMemoryScheduleRepository.formatArabic12HourTime(8, 15))
        assertEquals(16 to 45, InMemoryScheduleRepository.parseTime24Hour("04:45 م"))
        assertEquals("04:45 م", InMemoryScheduleRepository.formatArabic12HourTime(16, 45))
        assertEquals(0 to 30, InMemoryScheduleRepository.parseTime24Hour("12:30 ص"))
        assertEquals("12:30 ص", InMemoryScheduleRepository.formatArabic12HourTime(0, 30))
        assertEquals(12 to 0, InMemoryScheduleRepository.parseTime24Hour("12:00 م"))
        assertEquals("12:00 م", InMemoryScheduleRepository.formatArabic12HourTime(12, 0))
    }

    @Test
    fun calendarDynamicallyInfersClassesFromCurrentGroupsAcrossAnyFutureMonth() {
        val monday = LocalDate(2026, 4, 20)
        val dateProvider = object : DateProvider {
            override fun today(): LocalDate = monday
        }
        val groupsRepo = InMemoryGroupsRepository(seedData = false, dateProvider = dateProvider)
        val studentsRepo = InMemoryStudentsRepository(seedData = false)
        val scheduleRepo = InMemoryScheduleRepository(
            dateProvider = dateProvider,
            seedData = false,
            studentsRepository = studentsRepo,
            groupsRepository = groupsRepo,
        )
        val scheduleVm = ScheduleViewModel(scheduleRepo, dateProvider, groupsRepo)
        assertTrue(scheduleVm.uiState.value.sessionsByDate.isEmpty())

        // Create a Preparatory group on Monday & Wednesday at 03:15 م
        val formVm = GroupFormViewModel(
            groupId = null,
            groupsRepository = groupsRepo,
            scheduleRepository = scheduleRepo,
        )
        formVm.onNameChange("أولى إعدادي علوم")
        formVm.onGradeChange(SecondaryGrade.PREP_ONE)
        formVm.toggleDay(DayOfWeek.SATURDAY)
        formVm.toggleDay(DayOfWeek.TUESDAY)
        formVm.toggleDay(DayOfWeek.MONDAY)
        formVm.toggleDay(DayOfWeek.WEDNESDAY)
        formVm.onStartTimeChange("03:15 م")
        formVm.onDurationChange(90)
        formVm.onMonthlyFeeChange("300")
        assertTrue(formVm.submit())

        // Calendar infers sessions for today and future months dynamically (even 10 months ahead!)
        scheduleVm.refresh()
        assertEquals(1, scheduleVm.uiState.value.selectedDaySessions.size)
        val inferredToday = scheduleVm.uiState.value.selectedDaySessions.first()
        assertEquals(SecondaryGrade.PREP_ONE, inferredToday.grade)
        assertEquals("03:15 م", inferredToday.startTimeLabel)
        assertEquals("04:45 م", inferredToday.endTimeLabel)

        // Past dates before group creation are NOT inferred
        val pastRange = scheduleRepo.sessionsInRange(LocalDate(2026, 4, 1), LocalDate(2026, 4, 19))
        assertTrue(pastRange.isEmpty())

        // Far future month (Feb 2027) still infers Monday & Wednesday sessions!
        val futureFeb2027 = scheduleRepo.sessionsInRange(LocalDate(2027, 2, 1), LocalDate(2027, 2, 28))
        assertEquals(8, futureFeb2027.size)
        assertTrue(futureFeb2027.all { it.date.dayOfWeek == DayOfWeek.MONDAY || it.date.dayOfWeek == DayOfWeek.WEDNESDAY })

        // Rescheduling an inferred session materializes it without duplicating on the original date
        val rescheduledDate = LocalDate(2026, 4, 21)
        assertTrue(scheduleRepo.rescheduleClass(inferredToday.id, rescheduledDate, "05:00 م", "06:30 م"))
        val weekRange = scheduleRepo.sessionsInRange(LocalDate(2026, 4, 20), LocalDate(2026, 4, 26))
        assertTrue(weekRange.none { it.date == monday })
        assertTrue(weekRange.any { it.date == rescheduledDate && it.startTimeLabel == "05:00 م" })
    }
}
