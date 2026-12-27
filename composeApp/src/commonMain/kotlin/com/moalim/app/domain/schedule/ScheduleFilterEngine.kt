package com.moalim.app.domain.schedule

import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import kotlinx.datetime.LocalDate

object ScheduleFilterEngine {
    fun matchesStatus(
        status: ClassSessionStatus,
        filter: ClassStatusFilter,
    ): Boolean = when (filter) {
        ClassStatusFilter.ALL -> true
        ClassStatusFilter.UPCOMING -> status == ClassSessionStatus.UPCOMING || status == ClassSessionStatus.LIVE
        ClassStatusFilter.COMPLETED -> status == ClassSessionStatus.COMPLETED
        ClassStatusFilter.MISSED_OR_CANCELLED -> status == ClassSessionStatus.MISSED || status == ClassSessionStatus.CANCELLED
    }

    fun filterSessions(
        sessions: List<ClassSession>,
        gradeFilter: SecondaryGrade?,
        statusFilter: ClassStatusFilter,
    ): List<ClassSession> = sessions.filter { session ->
        val gradeMatches = gradeFilter == null || session.grade == gradeFilter
        val statusMatches = matchesStatus(session.status, statusFilter)
        gradeMatches && statusMatches
    }

    fun filterForDate(
        sessions: List<ClassSession>,
        date: LocalDate,
        gradeFilter: SecondaryGrade?,
        statusFilter: ClassStatusFilter,
    ): List<ClassSession> = filterSessions(
        sessions = sessions.filter { it.date == date },
        gradeFilter = gradeFilter,
        statusFilter = statusFilter,
    )

    fun gradesByDate(
        sessions: List<ClassSession>,
        gradeFilter: SecondaryGrade?,
        statusFilter: ClassStatusFilter,
    ): Map<LocalDate, List<SecondaryGrade>> = filterSessions(
        sessions = sessions,
        gradeFilter = gradeFilter,
        statusFilter = statusFilter,
    )
        .groupBy { it.date }
        .mapValues { (_, daySessions) ->
            daySessions.map { it.grade }.distinct().sortedBy { it.ordinal }
        }
}
