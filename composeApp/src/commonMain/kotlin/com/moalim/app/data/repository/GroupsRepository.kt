package com.moalim.app.data.repository

import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.DateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.DayOfWeek

interface GroupsRepository {
    val groups: StateFlow<List<StudyGroup>>
    fun getGroupById(id: String): StudyGroup?
    fun groupsByGrade(grade: SecondaryGrade): List<StudyGroup>
    fun saveGroup(
        groupId: String?,
        name: String?,
        grade: SecondaryGrade,
        daysOfWeek: Set<DayOfWeek>,
        startTimeLabel: String,
        durationMinutes: Int,
        monthlyFeeEgp: Int,
    ): StudyGroup
}

class InMemoryGroupsRepository(
    seedData: Boolean = true,
    private val dateProvider: DateProvider? = null,
) : GroupsRepository {
    private val _groups = MutableStateFlow(if (seedData) seedGroups() else emptyList())
    override val groups: StateFlow<List<StudyGroup>> = _groups.asStateFlow()
    private var nextCustomId: Int = 1

    override fun getGroupById(id: String): StudyGroup? =
        _groups.value.firstOrNull { it.id == id }

    override fun groupsByGrade(grade: SecondaryGrade): List<StudyGroup> =
        _groups.value.filter { it.grade == grade }

    override fun saveGroup(
        groupId: String?,
        name: String?,
        grade: SecondaryGrade,
        daysOfWeek: Set<DayOfWeek>,
        startTimeLabel: String,
        durationMinutes: Int,
        monthlyFeeEgp: Int,
    ): StudyGroup {
        val cleanName = name?.trim()?.takeIf { it.isNotEmpty() }
        val existing = groupId?.let { getGroupById(it) }
        val saved = if (existing != null) {
            existing.copy(
                name = cleanName,
                grade = grade,
                daysOfWeek = daysOfWeek,
                startTimeLabel = startTimeLabel.trim(),
                durationMinutes = durationMinutes,
                monthlyFeeEgp = monthlyFeeEgp,
            )
        } else {
            StudyGroup(
                id = "grp-custom-${nextCustomId++}",
                name = cleanName,
                grade = grade,
                daysOfWeek = daysOfWeek,
                startTimeLabel = startTimeLabel.trim(),
                durationMinutes = durationMinutes,
                monthlyFeeEgp = monthlyFeeEgp,
                enrolledStudentCount = 0,
                createdDate = dateProvider?.today(),
            )
        }

        _groups.value = if (existing != null) {
            _groups.value.map { if (it.id == existing.id) saved else it }
        } else {
            _groups.value + saved
        }
        return saved
    }

    private companion object {
        fun seedGroups(): List<StudyGroup> = listOf(
            StudyGroup(
                id = "grp-1a",
                name = "مجموعة التفوق — جبر وحساب مثلثات",
                grade = SecondaryGrade.GRADE_ONE,
                daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.TUESDAY),
                startTimeLabel = "02:00 م",
                durationMinutes = 90,
                monthlyFeeEgp = 350,
                enrolledStudentCount = 8,
            ),
            StudyGroup(
                id = "grp-1b",
                name = "مجموعة الأمل — هندسة تحليلية",
                grade = SecondaryGrade.GRADE_ONE,
                daysOfWeek = setOf(DayOfWeek.SUNDAY, DayOfWeek.WEDNESDAY),
                startTimeLabel = "03:30 م",
                durationMinutes = 90,
                monthlyFeeEgp = 350,
                enrolledStudentCount = 8,
            ),
            StudyGroup(
                id = "grp-2a",
                name = "مجموعة النور — ديناميكا وبحتة",
                grade = SecondaryGrade.GRADE_TWO,
                daysOfWeek = setOf(DayOfWeek.SUNDAY, DayOfWeek.FRIDAY),
                startTimeLabel = "06:00 م",
                durationMinutes = 90,
                monthlyFeeEgp = 400,
                enrolledStudentCount = 8,
            ),
            StudyGroup(
                id = "grp-2b",
                name = "مجموعة التميز — استاتيكا",
                grade = SecondaryGrade.GRADE_TWO,
                daysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
                startTimeLabel = "05:00 م",
                durationMinutes = 90,
                monthlyFeeEgp = 400,
                enrolledStudentCount = 8,
            ),
            StudyGroup(
                id = "grp-3a",
                name = "مجموعة القمة — تفاضل وتكامل",
                grade = SecondaryGrade.GRADE_THREE,
                daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY),
                startTimeLabel = "04:00 م",
                durationMinutes = 120,
                monthlyFeeEgp = 500,
                enrolledStudentCount = 8,
            ),
            StudyGroup(
                id = "grp-3b",
                name = "مجموعة المراجعة النهائية — هندسة فراغية",
                grade = SecondaryGrade.GRADE_THREE,
                daysOfWeek = setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
                startTimeLabel = "04:30 م",
                durationMinutes = 120,
                monthlyFeeEgp = 500,
                enrolledStudentCount = 8,
            ),
        )
    }
}
