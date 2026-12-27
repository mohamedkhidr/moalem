package com.moalim.app

import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.QrCheckInResult
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.ui.attendance.AttendanceViewModel
import com.moalim.app.ui.classdetail.ClassDetailDialog
import com.moalim.app.ui.classdetail.ClassDetailViewModel
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClassLifecycleAndAttendanceTest {

    private class FixedDateProvider(private val fixedDate: LocalDate) : DateProvider {
        override fun today(): LocalDate = fixedDate
    }

    private val fixedToday = LocalDate(2026, Month.DECEMBER, 27)

    @Test
    fun qrCheckInAndManualTogglesUpdateLiveCountersImmediately() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val viewModel = AttendanceViewModel("cls-today-upcoming", repository)

        // Upcoming class starts with all students absent
        assertEquals(8, viewModel.uiState.value.summary.total)
        assertEquals(0, viewModel.uiState.value.summary.presentCount)
        assertEquals(8, viewModel.uiState.value.summary.absentCount)

        // QR check-in marks student present
        val qrResult = viewModel.submitQrCode("MOALLEM-STU-101")
        assertTrue(qrResult is QrCheckInResult.CheckedIn)
        assertEquals(1, viewModel.uiState.value.summary.presentCount)
        assertEquals(7, viewModel.uiState.value.summary.absentCount)
        assertFalse(viewModel.uiState.value.qrFeedback!!.isError)

        // Duplicate QR check-in does not double count
        val duplicate = viewModel.submitQrCode("moallem-stu-101")
        assertTrue(duplicate is QrCheckInResult.AlreadyPresent)
        assertEquals(1, viewModel.uiState.value.summary.presentCount)

        // Invalid QR returns error without changing counts
        val invalid = viewModel.submitQrCode("UNKNOWN-999")
        assertTrue(invalid is QrCheckInResult.NotFound)
        assertTrue(viewModel.uiState.value.qrFeedback!!.isError)
        assertEquals(1, viewModel.uiState.value.summary.presentCount)

        // Manual toggle to LATE updates counters
        viewModel.markStudent("stu-102", AttendanceStatus.LATE)
        assertEquals(1, viewModel.uiState.value.summary.presentCount)
        assertEquals(1, viewModel.uiState.value.summary.lateCount)
        assertEquals(6, viewModel.uiState.value.summary.absentCount)

        // Bulk mark all present
        viewModel.markAllPresent()
        assertEquals(8, viewModel.uiState.value.summary.presentCount)
        assertEquals(0, viewModel.uiState.value.summary.absentCount)
        assertEquals(0, viewModel.uiState.value.summary.lateCount)
    }

    @Test
    fun finalizingAttendanceCompletesClassAndLocksCompletedRosterByDefault() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)

        val detailVm = ClassDetailViewModel("cls-today-upcoming", repository, dateProvider)
        assertTrue(detailVm.startAttendance())
        assertEquals(ClassSessionStatus.LIVE, repository.getSessionById("cls-today-upcoming")?.status)

        val attendanceVm = AttendanceViewModel("cls-today-upcoming", repository)
        attendanceVm.markStudent("stu-101", AttendanceStatus.PRESENT)
        attendanceVm.markStudent("stu-102", AttendanceStatus.LATE)
        assertTrue(attendanceVm.finishAndCompleteClass())

        val completedDetailVm = ClassDetailViewModel("cls-today-upcoming", repository, dateProvider)
        assertEquals(ClassSessionStatus.COMPLETED, completedDetailVm.uiState.value.session?.status)
        assertEquals(1, completedDetailVm.uiState.value.summary.presentCount)
        assertEquals(1, completedDetailVm.uiState.value.summary.lateCount)
        assertEquals(6, completedDetailVm.uiState.value.summary.absentCount)
        assertFalse(completedDetailVm.uiState.value.isRosterUnlockedForEditing)

        // Locked roster ignores edits until explicitly unlocked
        completedDetailVm.updateRosterStatus("stu-103", AttendanceStatus.PRESENT)
        assertEquals(1, completedDetailVm.uiState.value.summary.presentCount)

        completedDetailVm.toggleRosterEditLock()
        assertTrue(completedDetailVm.uiState.value.isRosterUnlockedForEditing)
        completedDetailVm.updateRosterStatus("stu-103", AttendanceStatus.PRESENT)
        assertEquals(2, completedDetailVm.uiState.value.summary.presentCount)

        // Save lesson notes
        completedDetailVm.onLessonNotesChange("تم شرح قوانين نيوتن بالكامل")
        completedDetailVm.saveLessonNotes()
        assertEquals(
            "تم شرح قوانين نيوتن بالكامل",
            repository.getSessionById("cls-today-upcoming")?.topicNote,
        )
    }

    @Test
    fun reschedulingAndCancellingUpcomingClassUpdatesSchedule() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val detailVm = ClassDetailViewModel("cls-today-upcoming", repository, dateProvider)

        val nextDay = fixedToday.plus(1, DateTimeUnit.DAY)
        assertTrue(detailVm.confirmReschedule(nextDay, "07:00 م", "08:30 م"))
        assertEquals(nextDay, repository.getSessionById("cls-today-upcoming")?.date)
        assertEquals("07:00 م", repository.getSessionById("cls-today-upcoming")?.startTimeLabel)

        assertTrue(detailVm.confirmCancel("ظرف طارئ للمعلم"))
        val cancelled = repository.getSessionById("cls-today-upcoming")
        assertEquals(ClassSessionStatus.CANCELLED, cancelled?.status)
        assertEquals("ظرف طارئ للمعلم", cancelled?.cancellationReason)
    }

    @Test
    fun makeupClassCreationIsAllowedExclusivelyFromMissedOrCancelledSessions() {
        val dateProvider = FixedDateProvider(fixedToday)
        val repository = InMemoryScheduleRepository(dateProvider)
        val makeupDate = fixedToday.plus(2, DateTimeUnit.DAY)

        // Rejected on UPCOMING, LIVE, and COMPLETED
        assertNull(repository.createMakeupClass("cls-today-upcoming", makeupDate, "05:00 م", "06:30 م"))
        assertNull(repository.createMakeupClass("cls-today-live", makeupDate, "05:00 م", "06:30 م"))
        assertNull(repository.createMakeupClass("cls-today-completed", makeupDate, "05:00 م", "06:30 م"))

        val upcomingVm = ClassDetailViewModel("cls-today-upcoming", repository, dateProvider)
        assertFalse(upcomingVm.uiState.value.canCreateMakeup)
        upcomingVm.openDialog(ClassDetailDialog.CREATE_MAKEUP)
        assertNull(upcomingVm.uiState.value.activeDialog)

        // Allowed on CANCELLED (cls-tue-cancelled)
        val cancelledVm = ClassDetailViewModel("cls-tue-cancelled", repository, dateProvider)
        assertTrue(cancelledVm.uiState.value.canCreateMakeup)
        val created = cancelledVm.confirmCreateMakeup(
            date = makeupDate,
            startTimeLabel = "05:00 م",
            endTimeLabel = "06:30 م",
            note = "تعويض الإجازة الرسمية",
        )

        assertNotNull(created)
        assertEquals(ClassSessionType.MAKEUP, created.type)
        assertEquals(ClassSessionStatus.UPCOMING, created.status)
        assertEquals("cls-tue-cancelled", created.makeupForSessionId)
        assertEquals(created.id, repository.getSessionById("cls-tue-cancelled")?.createdMakeupSessionId)
        assertNotNull(repository.getSessionById(created.id))
    }
}
