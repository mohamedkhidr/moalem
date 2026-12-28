package com.moalim.app.ui.statistics

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.StudentsRepository
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.domain.model.StudyGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GradeAnalytics(
    val grade: SecondaryGrade,
    val attendancePercent: Int,
    val recordedAttendanceEntries: Int,
    val collectedEgp: Int,
    val expectedEgp: Int,
    val studentCount: Int,
) {
    val collectionPercent: Int
        get() = if (expectedEgp == 0) 0 else (collectedEgp * 100) / expectedEgp
}

data class GroupRevenueItem(
    val groupId: String,
    val groupName: String,
    val grade: SecondaryGrade,
    val collectedEgp: Int,
    val expectedEgp: Int,
    val studentCount: Int,
) {
    val collectionPercent: Int
        get() = if (expectedEgp == 0) 0 else (collectedEgp * 100) / expectedEgp
}

data class ClassOutcomeBreakdown(
    val completedCount: Int = 0,
    val upcomingCount: Int = 0,
    val liveCount: Int = 0,
    val missedCount: Int = 0,
    val cancelledCount: Int = 0,
) {
    val totalCount: Int
        get() = completedCount + upcomingCount + liveCount + missedCount + cancelledCount

    val missedOrCancelledCount: Int
        get() = missedCount + cancelledCount

    val completionPercent: Int
        get() = if (totalCount == 0) 0 else (completedCount * 100) / totalCount

    val missedOrCancelledPercent: Int
        get() = if (totalCount == 0) 0 else (missedOrCancelledCount * 100) / totalCount
}

data class StatisticsUiState(
    val overallAttendancePercent: Int = 0,
    val totalCollectedEgp: Int = 0,
    val totalExpectedEgp: Int = 0,
    val totalStudents: Int = 0,
    val activeGroupsCount: Int = 0,
    val classOutcome: ClassOutcomeBreakdown = ClassOutcomeBreakdown(),
    val gradeAnalytics: List<GradeAnalytics> = emptyList(),
    val groupRevenues: List<GroupRevenueItem> = emptyList(),
) {
    val collectionPercent: Int
        get() = if (totalExpectedEgp == 0) 0 else (totalCollectedEgp * 100) / totalExpectedEgp
}

class StatisticsViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val groupsRepository: GroupsRepository,
    private val studentsRepository: StudentsRepository,
    private val sessionRepository: SessionRepository? = null,
) : ViewModel() {
    val sessionsSource: StateFlow<List<ClassSession>> = scheduleRepository.sessions
    val attendanceSource: StateFlow<Map<String, List<StudentAttendanceEntry>>> =
        scheduleRepository.attendanceByClass
    val groupsSource: StateFlow<List<StudyGroup>> = groupsRepository.groups
    val studentsSource: StateFlow<List<StudentRecord>> = studentsRepository.students

    private val _uiState = MutableStateFlow(computeState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.value = computeState()
    }

    private fun computeState(): StatisticsUiState {
        val sessions = scheduleRepository.sessions.value
        val attendanceByClass = scheduleRepository.attendanceByClass.value
        val groups = groupsRepository.groups.value
        val students = studentsRepository.students.value

        val trackedSessions = sessions.filter {
            it.status == ClassSessionStatus.COMPLETED || it.status == ClassSessionStatus.LIVE
        }
        val allTrackedEntries = trackedSessions.flatMap { attendanceByClass[it.id].orEmpty() }
        val overallAttendancePercent = calculateAttendancePercent(allTrackedEntries)

        val totalCollectedEgp = students
            .filter { it.paymentStatus == PaymentStatus.PAID }
            .sumOf { it.monthlyFeeEgp }
        val totalExpectedEgp = students.sumOf { it.monthlyFeeEgp }

        val classOutcome = ClassOutcomeBreakdown(
            completedCount = sessions.count { it.status == ClassSessionStatus.COMPLETED },
            upcomingCount = sessions.count { it.status == ClassSessionStatus.UPCOMING },
            liveCount = sessions.count { it.status == ClassSessionStatus.LIVE },
            missedCount = sessions.count { it.status == ClassSessionStatus.MISSED },
            cancelledCount = sessions.count { it.status == ClassSessionStatus.CANCELLED },
        )

        val activeGrades = (
            (sessionRepository?.sessionState?.value?.supportedGrades ?: SecondaryGrade.DEFAULT_SUPPORTED_GRADES) +
                groups.map { it.grade } +
                students.map { it.grade }
            ).distinct().sortedBy { it.ordinal }

        val gradeAnalytics = activeGrades.map { grade ->
            val gradeEntries = trackedSessions
                .filter { it.grade == grade }
                .flatMap { attendanceByClass[it.id].orEmpty() }
            val gradeStudents = students.filter { it.grade == grade }
            val gradeCollected = gradeStudents
                .filter { it.paymentStatus == PaymentStatus.PAID }
                .sumOf { it.monthlyFeeEgp }
            val gradeExpected = gradeStudents.sumOf { it.monthlyFeeEgp }

            GradeAnalytics(
                grade = grade,
                attendancePercent = calculateAttendancePercent(gradeEntries),
                recordedAttendanceEntries = gradeEntries.size,
                collectedEgp = gradeCollected,
                expectedEgp = gradeExpected,
                studentCount = gradeStudents.size,
            )
        }

        val groupRevenues = groups.map { group ->
            val groupStudents = students.filter { it.groupId == group.id }
            GroupRevenueItem(
                groupId = group.id,
                groupName = group.displayName,
                grade = group.grade,
                collectedEgp = groupStudents
                    .filter { it.paymentStatus == PaymentStatus.PAID }
                    .sumOf { it.monthlyFeeEgp },
                expectedEgp = groupStudents.sumOf { it.monthlyFeeEgp },
                studentCount = groupStudents.size,
            )
        }.sortedWith(
            compareByDescending<GroupRevenueItem> { it.collectedEgp }
                .thenByDescending { it.expectedEgp },
        )

        return StatisticsUiState(
            overallAttendancePercent = overallAttendancePercent,
            totalCollectedEgp = totalCollectedEgp,
            totalExpectedEgp = totalExpectedEgp,
            totalStudents = students.size,
            activeGroupsCount = groups.size,
            classOutcome = classOutcome,
            gradeAnalytics = gradeAnalytics,
            groupRevenues = groupRevenues,
        )
    }

    private fun calculateAttendancePercent(entries: List<StudentAttendanceEntry>): Int {
        if (entries.isEmpty()) return 0
        val attended = entries.count {
            it.status == AttendanceStatus.PRESENT || it.status == AttendanceStatus.LATE
        }
        return (attended * 100) / entries.size
    }
}
