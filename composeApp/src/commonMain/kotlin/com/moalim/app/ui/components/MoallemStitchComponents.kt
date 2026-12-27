package com.moalim.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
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
fun SecondaryGrade.containerColors(): Triple<Color, Color, Color> = when (this) {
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
}

fun SecondaryGrade.shortArabicLabel(): String = when (this) {
    SecondaryGrade.GRADE_ONE -> "أولى ثانوي"
    SecondaryGrade.GRADE_TWO -> "ثانية ثانوي"
    SecondaryGrade.GRADE_THREE -> "ثالثة ثانوي"
}

@Composable
fun SecondaryGrade.localizedLabel(): String = when (this) {
    SecondaryGrade.GRADE_ONE -> stringResource(Res.string.grade_one)
    SecondaryGrade.GRADE_TWO -> stringResource(Res.string.grade_two)
    SecondaryGrade.GRADE_THREE -> stringResource(Res.string.grade_three)
}

@Composable
fun SecondaryGrade.localizedShortLabel(): String = when (this) {
    SecondaryGrade.GRADE_ONE -> stringResource(Res.string.grade_one_short)
    SecondaryGrade.GRADE_TWO -> stringResource(Res.string.grade_two_short)
    SecondaryGrade.GRADE_THREE -> stringResource(Res.string.grade_three_short)
}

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
