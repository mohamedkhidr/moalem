package com.moalim.app.domain.model

enum class AttendanceStatus(val arabicLabel: String) {
    PRESENT("حاضر"),
    ABSENT("غائب"),
    LATE("متأخر"),
}

data class StudentAttendanceEntry(
    val studentId: String,
    val studentName: String,
    val qrCode: String,
    val status: AttendanceStatus = AttendanceStatus.ABSENT,
)

data class AttendanceSummary(
    val total: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
) {
    val attendedCount: Int
        get() = presentCount + lateCount

    val attendancePercent: Int
        get() = if (total == 0) 0 else (attendedCount * 100) / total

    companion object {
        fun fromRoster(roster: List<StudentAttendanceEntry>): AttendanceSummary =
            AttendanceSummary(
                total = roster.size,
                presentCount = roster.count { it.status == AttendanceStatus.PRESENT },
                absentCount = roster.count { it.status == AttendanceStatus.ABSENT },
                lateCount = roster.count { it.status == AttendanceStatus.LATE },
            )
    }
}

sealed interface QrCheckInResult {
    data class CheckedIn(val studentName: String) : QrCheckInResult
    data class AlreadyPresent(val studentName: String) : QrCheckInResult
    data class NotFound(val code: String) : QrCheckInResult
}
