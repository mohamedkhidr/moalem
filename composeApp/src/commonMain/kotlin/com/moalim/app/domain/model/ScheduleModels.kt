package com.moalim.app.domain.model

import kotlinx.datetime.LocalDate

enum class SecondaryGrade(val arabicLabel: String) {
    GRADE_ONE("الأول الثانوي"),
    GRADE_TWO("الثاني الثانوي"),
    GRADE_THREE("الثالث الثانوي"),
}

enum class ClassSessionStatus(val arabicLabel: String) {
    UPCOMING("قادمة"),
    LIVE("جارية الآن"),
    COMPLETED("مكتملة"),
    MISSED("فائتة"),
    CANCELLED("ملغاة"),
}

enum class ClassSessionType(val arabicLabel: String?) {
    REGULAR(null),
    EXCEPTIONAL("استثنائية"),
    MAKEUP("تعويضية"),
}

enum class ClassContentType(val arabicLabel: String) {
    EXPLANATION("شرح"),
    EXAM("امتحان"),
    REVIEW("مراجعة"),
}

enum class ClassStatusFilter(val arabicLabel: String) {
    ALL("الكل"),
    UPCOMING("قادمة"),
    COMPLETED("مكتملة"),
    MISSED_OR_CANCELLED("فائتة / ملغاة"),
}

data class ClassSession(
    val id: String,
    val groupId: String,
    val groupName: String,
    val grade: SecondaryGrade,
    val date: LocalDate,
    val startTimeLabel: String,
    val endTimeLabel: String,
    val studentCount: Int,
    val status: ClassSessionStatus,
    val type: ClassSessionType = ClassSessionType.REGULAR,
    val contentType: ClassContentType = ClassContentType.EXPLANATION,
    val topicNote: String? = null,
    val cancellationReason: String? = null,
    val makeupForSessionId: String? = null,
    val createdMakeupSessionId: String? = null,
) {
    val timeRangeLabel: String
        get() = "$startTimeLabel - $endTimeLabel"
}
