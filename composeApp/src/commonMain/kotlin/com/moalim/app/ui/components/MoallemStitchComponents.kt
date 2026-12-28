package com.moalim.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.EducationStage
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.navigation.TopLevelDestination
import com.moalim.app.ui.schedule.CalendarViewMode
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_all
import moalim.composeapp.generated.resources.grade_one
import moalim.composeapp.generated.resources.grade_one_short
import moalim.composeapp.generated.resources.grade_three
import moalim.composeapp.generated.resources.grade_three_short
import moalim.composeapp.generated.resources.grade_two
import moalim.composeapp.generated.resources.grade_two_short
import moalim.composeapp.generated.resources.nav_groups
import moalim.composeapp.generated.resources.nav_payments
import moalim.composeapp.generated.resources.nav_schedule_desktop
import moalim.composeapp.generated.resources.nav_schedule_mobile
import moalim.composeapp.generated.resources.nav_settings
import moalim.composeapp.generated.resources.nav_statistics
import moalim.composeapp.generated.resources.nav_students
import moalim.composeapp.generated.resources.schedule_content_exam
import moalim.composeapp.generated.resources.schedule_content_explanation
import moalim.composeapp.generated.resources.schedule_content_review
import moalim.composeapp.generated.resources.schedule_mode_daily
import moalim.composeapp.generated.resources.schedule_mode_monthly
import moalim.composeapp.generated.resources.schedule_mode_weekly
import moalim.composeapp.generated.resources.schedule_status_cancelled
import moalim.composeapp.generated.resources.schedule_status_completed
import moalim.composeapp.generated.resources.schedule_status_live
import moalim.composeapp.generated.resources.schedule_status_missed
import moalim.composeapp.generated.resources.schedule_status_missed_or_cancelled
import moalim.composeapp.generated.resources.schedule_status_upcoming
import moalim.composeapp.generated.resources.schedule_type_exceptional
import moalim.composeapp.generated.resources.schedule_type_makeup
import moalim.composeapp.generated.resources.schedule_type_regular
import org.jetbrains.compose.resources.stringResource

@Composable
fun SecondaryGrade.containerColors(): Triple<Color, Color, Color> {
    val isDark = MoallemTheme.colors.isDark
    return when (this) {
        SecondaryGrade.GRADE_ONE -> Triple(
            MoallemTheme.colors.gradeOneContainer,
            MoallemTheme.colors.onGradeOneContainer,
            MoallemTheme.colors.gradeOne,
        )

        SecondaryGrade.GRADE_TWO -> Triple(
            MoallemTheme.colors.gradeTwoContainer,
            MoallemTheme.colors.onGradeTwoContainer,
            MoallemTheme.colors.gradeTwo,
        )

        SecondaryGrade.GRADE_THREE -> Triple(
            MoallemTheme.colors.gradeThreeContainer,
            MoallemTheme.colors.onGradeThreeContainer,
            MoallemTheme.colors.gradeThree,
        )

        SecondaryGrade.PREP_ONE -> if (isDark) {
            Triple(Color(0xFF2E1065), Color(0xFFD8B4FE), Color(0xFFA855F7))
        } else {
            Triple(Color(0xFFF3E8FF), Color(0xFF6B21A8), Color(0xFF9333EA))
        }

        SecondaryGrade.PREP_TWO -> if (isDark) {
            Triple(Color(0xFF134E4A), Color(0xFF99F6E4), Color(0xFF14B8A6))
        } else {
            Triple(Color(0xFFCCFBF1), Color(0xFF115E59), Color(0xFF0D9488))
        }

        SecondaryGrade.PREP_THREE -> if (isDark) {
            Triple(Color(0xFF78350F), Color(0xFFFDE68A), Color(0xFFF59E0B))
        } else {
            Triple(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFD97706))
        }

        SecondaryGrade.PRIMARY_ONE, SecondaryGrade.PRIMARY_FOUR -> if (isDark) {
            Triple(Color(0xFF164E63), Color(0xFFA5F3FC), Color(0xFF06B6D4))
        } else {
            Triple(Color(0xFFCFFAFE), Color(0xFF155E75), Color(0xFF0891B2))
        }

        SecondaryGrade.PRIMARY_TWO, SecondaryGrade.PRIMARY_FIVE -> if (isDark) {
            Triple(Color(0xFF312E81), Color(0xFFC7D2FE), Color(0xFF818CF8))
        } else {
            Triple(Color(0xFFE0E7FF), Color(0xFF3730A3), Color(0xFF4F46E5))
        }

        SecondaryGrade.PRIMARY_THREE, SecondaryGrade.PRIMARY_SIX -> if (isDark) {
            Triple(Color(0xFF831843), Color(0xFFFBCFE8), Color(0xFFEC4899))
        } else {
            Triple(Color(0xFFFCE7F3), Color(0xFF9D174D), Color(0xFFDB2777))
        }
    }
}

fun SecondaryGrade.shortArabicLabel(): String = shortArabicLabel

@Composable
fun EducationStage.localizedLabel(): String {
    val isArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
    return if (isArabic) arabicLabel else englishLabel
}

@Composable
fun SecondaryGrade.localizedLabel(): String = when (this) {
    SecondaryGrade.GRADE_ONE -> stringResource(Res.string.grade_one)
    SecondaryGrade.GRADE_TWO -> stringResource(Res.string.grade_two)
    SecondaryGrade.GRADE_THREE -> stringResource(Res.string.grade_three)
    else -> if (LocalLayoutDirection.current == LayoutDirection.Rtl) arabicLabel else englishLabel
}

@Composable
fun SecondaryGrade.localizedShortLabel(): String = when (this) {
    SecondaryGrade.GRADE_ONE -> stringResource(Res.string.grade_one_short)
    SecondaryGrade.GRADE_TWO -> stringResource(Res.string.grade_two_short)
    SecondaryGrade.GRADE_THREE -> stringResource(Res.string.grade_three_short)
    else -> if (LocalLayoutDirection.current == LayoutDirection.Rtl) shortArabicLabel else englishShortLabel
}

@Composable
fun SecondaryGrade.localizedCompactCode(): String =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) compactCode else englishShortLabel

@Composable
fun ClassContentType.localizedLabel(): String = when (this) {
    ClassContentType.EXPLANATION -> stringResource(Res.string.schedule_content_explanation)
    ClassContentType.EXAM -> stringResource(Res.string.schedule_content_exam)
    ClassContentType.REVIEW -> stringResource(Res.string.schedule_content_review)
}

@Composable
fun ClassSessionStatus.localizedLabel(): String = when (this) {
    ClassSessionStatus.UPCOMING -> stringResource(Res.string.schedule_status_upcoming)
    ClassSessionStatus.LIVE -> stringResource(Res.string.schedule_status_live)
    ClassSessionStatus.COMPLETED -> stringResource(Res.string.schedule_status_completed)
    ClassSessionStatus.MISSED -> stringResource(Res.string.schedule_status_missed)
    ClassSessionStatus.CANCELLED -> stringResource(Res.string.schedule_status_cancelled)
}

@Composable
fun ClassSessionType.localizedLabel(): String = when (this) {
    ClassSessionType.REGULAR -> stringResource(Res.string.schedule_type_regular)
    ClassSessionType.EXCEPTIONAL -> stringResource(Res.string.schedule_type_exceptional)
    ClassSessionType.MAKEUP -> stringResource(Res.string.schedule_type_makeup)
}

@Composable
fun ClassStatusFilter.localizedLabel(): String = when (this) {
    ClassStatusFilter.ALL -> stringResource(Res.string.action_all)
    ClassStatusFilter.UPCOMING -> stringResource(Res.string.schedule_status_upcoming)
    ClassStatusFilter.COMPLETED -> stringResource(Res.string.schedule_status_completed)
    ClassStatusFilter.MISSED_OR_CANCELLED -> stringResource(Res.string.schedule_status_missed_or_cancelled)
}

@Composable
fun CalendarViewMode.localizedLabel(): String = when (this) {
    CalendarViewMode.MONTHLY -> stringResource(Res.string.schedule_mode_monthly)
    CalendarViewMode.WEEKLY -> stringResource(Res.string.schedule_mode_weekly)
    CalendarViewMode.DAILY -> stringResource(Res.string.schedule_mode_daily)
}

@Composable
fun TopLevelDestination.localizedDesktopLabel(): String = when (this) {
    TopLevelDestination.SCHEDULE -> stringResource(Res.string.nav_schedule_desktop)
    TopLevelDestination.GROUPS -> stringResource(Res.string.nav_groups)
    TopLevelDestination.STUDENTS -> stringResource(Res.string.nav_students)
    TopLevelDestination.PAYMENTS -> stringResource(Res.string.nav_payments)
    TopLevelDestination.STATISTICS -> stringResource(Res.string.nav_statistics)
    TopLevelDestination.SETTINGS -> stringResource(Res.string.nav_settings)
}

@Composable
fun TopLevelDestination.localizedMobileLabel(): String = when (this) {
    TopLevelDestination.SCHEDULE -> stringResource(Res.string.nav_schedule_mobile)
    TopLevelDestination.GROUPS -> stringResource(Res.string.nav_groups)
    TopLevelDestination.STUDENTS -> stringResource(Res.string.nav_students)
    TopLevelDestination.PAYMENTS -> stringResource(Res.string.nav_payments)
    TopLevelDestination.STATISTICS -> stringResource(Res.string.nav_statistics)
    TopLevelDestination.SETTINGS -> stringResource(Res.string.nav_settings)
}

@Composable
fun StitchGradePill(
    grade: SecondaryGrade,
    useShortLabel: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val (container, content, dot) = grade.containerColors()
    Surface(
        shape = CircleShape,
        color = container,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dot),
            )
            Text(
                text = if (useShortLabel) grade.localizedShortLabel() else grade.localizedLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = content,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun StitchStatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    dotColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun StitchNumericBadge(
    text: String,
    containerColor: Color = MoallemTheme.colors.surfaceContainerLow,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun <T> StitchSegmentedTabs(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(option) },
                ) {
                    Text(
                        text = label(option),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

/**
 * Reusable interactive Education Stage + Grades picker supporting:
 * - ابتدائي (Primary 1..6)
 * - إعدادي (Preparatory 1..3)
 * - ثانوي (Secondary 1..3)
 * Used in Onboarding, Account Registration, and Settings.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportedGradesPicker(
    selectedGrades: Set<SecondaryGrade>,
    onToggleGrade: (SecondaryGrade) -> Unit,
    onToggleStage: (EducationStage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
    val initialStage = remember {
        EducationStage.entries.firstOrNull { stage ->
            stage.grades.any { it in selectedGrades }
        } ?: EducationStage.SECONDARY
    }
    var activeStage by rememberSaveable { mutableStateOf(initialStage) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 3 Stage Tabs: ابتدائي / إعدادي / ثانوي with selection counters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EducationStage.entries.forEach { stage ->
                val stageGrades = stage.grades
                val selectedInStage = stageGrades.count { it in selectedGrades }
                val isCurrentTab = activeStage == stage
                val hasAnySelected = selectedInStage > 0

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isCurrentTab -> MaterialTheme.colorScheme.primaryContainer
                        hasAnySelected -> MoallemTheme.colors.surfaceContainerLow
                        else -> MoallemTheme.colors.surfaceContainerLowest
                    },
                    border = BorderStroke(
                        width = if (isCurrentTab) 1.5.dp else 1.dp,
                        color = when {
                            isCurrentTab -> MaterialTheme.colorScheme.primary
                            hasAnySelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activeStage = stage },
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stage.localizedLabel(),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isCurrentTab) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                        )
                        StitchNumericBadge(
                            text = "$selectedInStage/${stageGrades.size}",
                            containerColor = if (hasAnySelected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            } else {
                                MoallemTheme.colors.surfaceContainer
                            },
                            contentColor = if (hasAnySelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        // Stage Action Row (Select All / Clear Stage)
        val stageGrades = activeStage.grades
        val allStageSelected = stageGrades.all { it in selectedGrades }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isArabic) activeStage.arabicFullLabel else activeStage.englishLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = { onToggleStage(activeStage) }) {
                Text(
                    text = if (allStageSelected) {
                        if (isArabic) "إلغاء تحديد المرحلة" else "Clear stage"
                    } else {
                        if (isArabic) "تحديد كل المرحلة" else "Select all"
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        // Grade Chips inside Active Stage
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            stageGrades.forEach { grade ->
                val selected = grade in selectedGrades
                val (bg, fg, dot) = grade.containerColors()
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) bg else MoallemTheme.colors.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) dot else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleGrade(grade) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dot),
                        )
                        Text(
                            text = grade.localizedLabel(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) fg else MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) dot else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        // Compact summary of total selected grades across all stages
        val selectedSummary = selectedGrades.sortedBy { it.ordinal }
        if (selectedSummary.isNotEmpty()) {
            Text(
                text = if (isArabic) {
                    "الصفوف المختارة (${selectedSummary.size}): " +
                        selectedSummary.joinToString(" • ") { it.shortArabicLabel }
                } else {
                    "Selected grades (${selectedSummary.size}): " +
                        selectedSummary.joinToString(" • ") { it.englishShortLabel }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Interactive Stitch-styled Time Picker Field & Dialog using Material3 TimePicker / TimeInput.
 * Lets the teacher pick any hour & minute (12-hour format with ص/م) on Desktop, Android, and iOS.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoallemTimePickerField(
    label: String,
    timeLabel: String,
    durationMinutes: Int,
    onTimeSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val endTimeLabel = remember(timeLabel, durationMinutes) {
        InMemoryScheduleRepository.computeEndTimeLabel(timeLabel, durationMinutes)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { showPicker = true },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isArabic) "ينتهي الساعة $endTimeLabel" else "Ends at $endTimeLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                StitchNumericBadge(
                    text = if (isArabic) "تغيير الوقت" else "Pick time",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }

    if (showPicker) {
        val (initialHour, initialMinute) = remember(timeLabel) {
            InMemoryScheduleRepository.parseTime24Hour(timeLabel) ?: (16 to 0)
        }
        val pickerState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = false,
        )
        var useKeyboardInput by rememberSaveable { mutableStateOf(false) }

        StitchAdaptiveModal(
            title = if (isArabic) "اختر وقت الحصة" else "Select Class Time",
            subtitle = if (isArabic) {
                "حدد ساعة ودقيقة بداية الحصة (صباحًا / مساءً)"
            } else {
                "Pick the class start hour and minute"
            },
            onDismiss = { showPicker = false },
            maxDesktopWidth = 420.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (useKeyboardInput) {
                    TimeInput(state = pickerState)
                } else {
                    TimePicker(state = pickerState)
                }
                val previewStart = InMemoryScheduleRepository.formatArabic12HourTime(
                    hour24 = pickerState.hour,
                    minute = pickerState.minute,
                )
                val previewEnd = InMemoryScheduleRepository.computeEndTimeLabel(previewStart, durationMinutes)
                StitchNumericBadge(
                    text = "$previewStart — $previewEnd",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { useKeyboardInput = !useKeyboardInput }) {
                        Icon(
                            imageVector = if (useKeyboardInput) Icons.Outlined.Schedule else Icons.Outlined.Keyboard,
                            contentDescription = if (useKeyboardInput) "Clock dial" else "Keyboard input",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showPicker = false },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(if (isArabic) "إلغاء" else "Cancel")
                        }
                        Button(
                            onClick = {
                                val formatted = InMemoryScheduleRepository.formatArabic12HourTime(
                                    hour24 = pickerState.hour,
                                    minute = pickerState.minute,
                                )
                                onTimeSelected(formatted)
                                showPicker = false
                            },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(if (isArabic) "تأكيد الوقت" else "Confirm")
                        }
                    }
                }
            }
        }
    }
}
