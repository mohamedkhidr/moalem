package com.moalim.app.domain.model

import kotlinx.datetime.LocalDate

enum class EducationStage(
    val arabicLabel: String,
    val arabicFullLabel: String,
    val englishLabel: String,
) {
    PRIMARY("ابتدائي", "المرحلة الابتدائية", "Primary"),
    PREPARATORY("إعدادي", "المرحلة الإعدادية", "Preparatory"),
    SECONDARY("ثانوي", "المرحلة الثانوية", "Secondary");

    val grades: List<SecondaryGrade>
        get() = SecondaryGrade.entries.filter { it.stage == this }
}

enum class SecondaryGrade(
    val arabicLabel: String,
    val shortArabicLabel: String,
    val compactCode: String,
    val englishLabel: String,
    val englishShortLabel: String,
    val stage: EducationStage,
) {
    PRIMARY_ONE("الأول الابتدائي", "أولى ابتدائي", "1ب", "1st Primary", "1st Prim", EducationStage.PRIMARY),
    PRIMARY_TWO("الثاني الابتدائي", "ثانية ابتدائي", "2ب", "2nd Primary", "2nd Prim", EducationStage.PRIMARY),
    PRIMARY_THREE("الثالث الابتدائي", "ثالثة ابتدائي", "3ب", "3rd Primary", "3rd Prim", EducationStage.PRIMARY),
    PRIMARY_FOUR("الرابع الابتدائي", "رابعة ابتدائي", "4ب", "4th Primary", "4th Prim", EducationStage.PRIMARY),
    PRIMARY_FIVE("الخامس الابتدائي", "خامسة ابتدائي", "5ب", "5th Primary", "5th Prim", EducationStage.PRIMARY),
    PRIMARY_SIX("السادس الابتدائي", "سادسة ابتدائي", "6ب", "6th Primary", "6th Prim", EducationStage.PRIMARY),

    PREP_ONE("الأول الإعدادي", "أولى إعدادي", "1ع", "1st Preparatory", "1st Prep", EducationStage.PREPARATORY),
    PREP_TWO("الثاني الإعدادي", "ثانية إعدادي", "2ع", "2nd Preparatory", "2nd Prep", EducationStage.PREPARATORY),
    PREP_THREE("الثالث الإعدادي", "ثالثة إعدادي", "3ع", "3rd Preparatory", "3rd Prep", EducationStage.PREPARATORY),

    GRADE_ONE("الأول الثانوي", "أولى ثانوي", "1ث", "1st Secondary", "1st Sec", EducationStage.SECONDARY),
    GRADE_TWO("الثاني الثانوي", "ثانية ثانوي", "2ث", "2nd Secondary", "2nd Sec", EducationStage.SECONDARY),
    GRADE_THREE("الثالث الثانوي", "ثالثة ثانوي", "3ث", "3rd Secondary", "3rd Sec", EducationStage.SECONDARY);

    companion object {
        val DEFAULT_SUPPORTED_GRADES: Set<SecondaryGrade> = setOf(
            GRADE_ONE,
            GRADE_TWO,
            GRADE_THREE,
        )

        fun byStage(stage: EducationStage): List<SecondaryGrade> =
            entries.filter { it.stage == stage }

        fun serialize(grades: Set<SecondaryGrade>): String =
            grades.sortedBy { it.ordinal }.joinToString(",") { it.name }

        fun deserialize(raw: String?): Set<SecondaryGrade> {
            if (raw.isNullOrBlank()) return DEFAULT_SUPPORTED_GRADES
            val parsed = raw.split(",")
                .mapNotNull { token -> entries.firstOrNull { it.name == token.trim() } }
                .toSet()
            return parsed.ifEmpty { DEFAULT_SUPPORTED_GRADES }
        }
    }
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
