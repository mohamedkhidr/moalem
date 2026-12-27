package com.moalim.app.domain.schedule

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

interface DateProvider {
    fun today(): LocalDate
}

object SystemDateProvider : DateProvider {
    @OptIn(ExperimentalTime::class)
    override fun today(): LocalDate =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
}

data class CalendarDayCell(
    val date: LocalDate,
    val isInDisplayedMonth: Boolean = true,
)

object CalendarCalculator {
    val ARABIC_WEEKDAYS_SAT_TO_FRI: List<String> = listOf(
        "السبت",
        "الأحد",
        "الإثنين",
        "الثلاثاء",
        "الأربعاء",
        "الخميس",
        "الجمعة",
    )

    fun daysFromSaturday(dayOfWeek: DayOfWeek): Int = when (dayOfWeek) {
        DayOfWeek.SATURDAY -> 0
        DayOfWeek.SUNDAY -> 1
        DayOfWeek.MONDAY -> 2
        DayOfWeek.TUESDAY -> 3
        DayOfWeek.WEDNESDAY -> 4
        DayOfWeek.THURSDAY -> 5
        DayOfWeek.FRIDAY -> 6
    }

    fun startOfWeekSaturday(date: LocalDate): LocalDate =
        date.minus(daysFromSaturday(date.dayOfWeek), DateTimeUnit.DAY)

    fun weekDaysContaining(anchorDate: LocalDate): List<CalendarDayCell> {
        val saturday = startOfWeekSaturday(anchorDate)
        return (0 until 7).map { offset ->
            CalendarDayCell(
                date = saturday.plus(offset, DateTimeUnit.DAY),
                isInDisplayedMonth = true,
            )
        }
    }

    fun monthGridDays(year: Int, month: Month): List<CalendarDayCell> {
        val firstOfMonth = LocalDate(year, month, 1)
        val lastOfMonth = firstOfMonth.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
        val gridStart = startOfWeekSaturday(firstOfMonth)
        val trailingDays = 6 - daysFromSaturday(lastOfMonth.dayOfWeek)
        val gridEnd = lastOfMonth.plus(trailingDays, DateTimeUnit.DAY)

        val cells = mutableListOf<CalendarDayCell>()
        var cursor = gridStart
        while (cursor <= gridEnd) {
            cells += CalendarDayCell(
                date = cursor,
                isInDisplayedMonth = cursor.month == month && cursor.year == year,
            )
            cursor = cursor.plus(1, DateTimeUnit.DAY)
        }
        return cells
    }

    fun arabicDayName(dayOfWeek: DayOfWeek): String =
        ARABIC_WEEKDAYS_SAT_TO_FRI[daysFromSaturday(dayOfWeek)]

    fun arabicMonthName(month: Month): String = when (month) {
        Month.JANUARY -> "يناير"
        Month.FEBRUARY -> "فبراير"
        Month.MARCH -> "مارس"
        Month.APRIL -> "أبريل"
        Month.MAY -> "مايو"
        Month.JUNE -> "يونيو"
        Month.JULY -> "يوليو"
        Month.AUGUST -> "أغسطس"
        Month.SEPTEMBER -> "سبتمبر"
        Month.OCTOBER -> "أكتوبر"
        Month.NOVEMBER -> "نوفمبر"
        Month.DECEMBER -> "ديسمبر"
    }

    fun formatArabicMonthYear(year: Int, month: Month): String =
        "${arabicMonthName(month)} $year"

    fun formatFullArabicDate(date: LocalDate): String =
        "${arabicDayName(date.dayOfWeek)}، ${date.day} ${arabicMonthName(date.month)} ${date.year}"

    fun formatWeekRangeLabel(anchorDate: LocalDate): String {
        val saturday = startOfWeekSaturday(anchorDate)
        val friday = saturday.plus(6, DateTimeUnit.DAY)
        return if (saturday.month == friday.month && saturday.year == friday.year) {
            "${saturday.day} - ${friday.day} ${arabicMonthName(saturday.month)} ${saturday.year}"
        } else {
            "${saturday.day} ${arabicMonthName(saturday.month)} - ${friday.day} ${arabicMonthName(friday.month)} ${friday.year}"
        }
    }
}
