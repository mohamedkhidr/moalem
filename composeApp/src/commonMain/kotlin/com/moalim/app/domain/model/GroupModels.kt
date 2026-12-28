package com.moalim.app.domain.model

import com.moalim.app.domain.schedule.CalendarCalculator
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

data class StudyGroup(
    val id: String,
    val name: String?,
    val grade: SecondaryGrade,
    val daysOfWeek: Set<DayOfWeek>,
    val startTimeLabel: String,
    val durationMinutes: Int,
    val monthlyFeeEgp: Int,
    val enrolledStudentCount: Int = 0,
    val createdDate: LocalDate? = null,
) {
    val orderedDays: List<DayOfWeek>
        get() = daysOfWeek.sortedBy { CalendarCalculator.daysFromSaturday(it) }

    val scheduleSummary: String
        get() {
            val daysLabel = orderedDays.joinToString(" • ") { CalendarCalculator.arabicDayName(it) }
            return "$daysLabel ($startTimeLabel)"
        }

    val displayName: String
        get() = name?.trim()?.takeIf { it.isNotEmpty() }
            ?: "${grade.arabicLabel} — ${orderedDays.joinToString(" و") { CalendarCalculator.arabicDayName(it) }}"
}

data class GroupFinancialSummary(
    val monthlyFeeEgp: Int,
    val enrolledStudentsCount: Int,
    val expectedMonthlyRevenueEgp: Int,
    val collectedRevenueEgp: Int,
    val pendingRevenueEgp: Int,
) {
    val collectionRatePercent: Int
        get() = if (expectedMonthlyRevenueEgp == 0) 0 else (collectedRevenueEgp * 100) / expectedMonthlyRevenueEgp
}
