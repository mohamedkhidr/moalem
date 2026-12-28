package com.moalim.app

import androidx.compose.ui.graphics.Color
import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.data.repository.InMemoryStudentsRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.navigation.TopLevelDestination
import com.moalim.app.ui.theme.MoallemPalette
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ComposeAppCommonTest {

    @Test
    fun unseededRepositoriesStartEmptyAndUseRealEnrolledStudents() {
        val fixedDate = LocalDate(2026, 4, 20)
        val dateProvider = object : DateProvider {
            override fun today(): LocalDate = fixedDate
        }
        val groupsRepo = InMemoryGroupsRepository(seedData = false)
        val studentsRepo = InMemoryStudentsRepository(seedData = false)
        val scheduleRepo = InMemoryScheduleRepository(
            dateProvider = dateProvider,
            seedData = false,
            studentsRepository = studentsRepo,
        )

        assertTrue(groupsRepo.groups.value.isEmpty())
        assertTrue(studentsRepo.students.value.isEmpty())
        assertTrue(scheduleRepo.sessions.value.isEmpty())
        assertTrue(scheduleRepo.attendanceByClass.value.isEmpty())

        val group = groupsRepo.saveGroup(
            groupId = null,
            name = "مجموعة النخبة",
            grade = SecondaryGrade.GRADE_THREE,
            daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.TUESDAY),
            startTimeLabel = "04:00 م",
            durationMinutes = 90,
            monthlyFeeEgp = 500,
        )
        val student = studentsRepo.addStudent(
            fullName = "عمر حسام",
            phone = "01011112222",
            parentPhone = "01033334444",
            grade = SecondaryGrade.GRADE_THREE,
            groupId = group.id,
            monthlyFeeEgp = group.monthlyFeeEgp,
        )
        val session = scheduleRepo.createExceptionalClass(
            group = group,
            date = fixedDate,
            startTimeLabel = "06:00 م",
            endTimeLabel = "07:30 م",
            topicNote = "مراجعة نهائية",
            contentType = ClassContentType.EXPLANATION,
        )

        assertEquals(1, session.studentCount)
        val roster = scheduleRepo.getAttendanceForClass(session.id)
        assertEquals(listOf(student.id), roster.map { it.studentId })
        assertEquals(listOf("عمر حسام"), roster.map { it.studentName })
    }

    @Test
    fun desktopTopNavigationExposesExactFiveArabicTabs() {
        assertEquals(
            listOf(
                "الجدول والحصص",
                "المجموعات",
                "الطلاب",
                "المالية",
                "الإحصائيات",
            ),
            TopLevelDestination.desktopTabs.map { it.desktopLabel },
        )
    }

    @Test
    fun mobileBottomNavigationExposesExactFourArabicTabs() {
        assertEquals(
            listOf(
                "الرئيسية",
                "المجموعات",
                "الطلاب",
                "المالية",
            ),
            TopLevelDestination.mobileTabs.map { it.mobileLabel },
        )
    }

    @Test
    fun designSystemTokensMatchMoallemPalette() {
        assertEquals(Color(0xFF0B1120), MoallemPalette.DarkBackground)
        assertEquals(Color(0xFF111827), MoallemPalette.DarkSurfaceContainerLowest)
        assertEquals(Color(0xFF1E293B), MoallemPalette.DarkSurfaceContainerLow)
        assertEquals(Color(0xFF60A5FA), MoallemPalette.DarkPrimary)
        assertEquals(Color(0xFF0B1120), MoallemPalette.DarkOnPrimary)
        assertEquals(Color(0xFFF8FAFC), MoallemPalette.DarkOnSurface)
        assertEquals(Color(0xFFCBD5E1), MoallemPalette.DarkOnSurfaceVariant)
        assertEquals(Color(0xFF94A3B8), MoallemPalette.DarkOutline)

        assertEquals(Color(0xFFF7F8FA), MoallemPalette.LightBackground)
        assertEquals(Color(0xFF0037B0), MoallemPalette.LightPrimary)
        assertEquals(Color(0xFFEFF4FF), MoallemPalette.LightPrimaryContainer)
        assertEquals(Color(0xFF1E3A8A), MoallemPalette.DarkPrimaryContainer)
        assertEquals(Color(0xFF0F172A), MoallemPalette.LightOnSurface)
        assertEquals(Color(0xFF475569), MoallemPalette.LightOnSurfaceVariant)

        assertEquals(Color(0xFF2563EB), MoallemPalette.GradeOne)
        assertEquals(Color(0xFF16A34A), MoallemPalette.GradeTwo)
        assertEquals(Color(0xFFEA580C), MoallemPalette.GradeThree)
    }
}
