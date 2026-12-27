package com.moalim.app.ui.statistics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.ui.components.StitchSegmentedTabs
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.schedule.accentColor
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.statistics_attendance_rate
import moalim.composeapp.generated.resources.statistics_collection_rate
import moalim.composeapp.generated.resources.statistics_completed_classes
import moalim.composeapp.generated.resources.statistics_period_month
import moalim.composeapp.generated.resources.statistics_period_term
import moalim.composeapp.generated.resources.statistics_period_week
import moalim.composeapp.generated.resources.statistics_subtitle
import moalim.composeapp.generated.resources.statistics_title
import moalim.composeapp.generated.resources.statistics_total_students
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private enum class StatsPeriod {
    WEEK,
    MONTH,
    TERM,
    ;

    @Composable
    fun localizedLabel(): String = when (this) {
        WEEK -> stringResource(Res.string.statistics_period_week)
        MONTH -> stringResource(Res.string.statistics_period_month)
        TERM -> stringResource(Res.string.statistics_period_term)
    }
}

/**
 * Statistics & Reports Dashboard matched 1:1 to Stitch (`node_8445094955758067231` & `node_5672084680423228131`):
 * - Period Switcher (`هذا الأسبوع` / `هذا الشهر` / `الفصل الدراسي`)
 * - 4 Stitch KPI Cards with tinted icon tiles
 * - 12-Col Row 1: Revenue by Grade/Group Bars + 3-Segment Grade Distribution Canvas Donut Chart
 * - 12-Col Row 2: Group Revenue Performance Bars + Stacked Horizontal Class Status Breakdown Card
 */
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessionsSource.collectAsStateWithLifecycle()
    val attendance by viewModel.attendanceSource.collectAsStateWithLifecycle()
    val groups by viewModel.groupsSource.collectAsStateWithLifecycle()
    val students by viewModel.studentsSource.collectAsStateWithLifecycle()
    var selectedPeriod by remember { mutableStateOf(StatsPeriod.MONTH) }

    LaunchedEffect(sessions, attendance, groups, students) {
        viewModel.refresh()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 900.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header & Period Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.statistics_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.statistics_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (isDesktop) {
                    StitchSegmentedTabs(
                        options = StatsPeriod.entries,
                        selected = selectedPeriod,
                        label = { it.localizedLabel() },
                        onSelect = { selectedPeriod = it },
                    )
                }
            }

            if (!isDesktop) {
                StitchSegmentedTabs(
                    options = StatsPeriod.entries,
                    selected = selectedPeriod,
                    label = { it.localizedLabel() },
                    onSelect = { selectedPeriod = it },
                )
            }

            // Top 4 Stitch KPI Cards
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StitchStatKpiCard(
                        title = stringResource(Res.string.statistics_attendance_rate),
                        value = "${uiState.overallAttendancePercent}%",
                        subtitle = selectedPeriod.localizedLabel(),
                        icon = Icons.Outlined.HowToReg,
                        iconBg = MoallemTheme.colors.successContainer,
                        iconFg = MoallemTheme.colors.onSuccessContainer,
                        modifier = Modifier.weight(1f),
                    )
                    StitchStatKpiCard(
                        title = stringResource(Res.string.statistics_collection_rate),
                        value = "${uiState.totalCollectedEgp} ج.م",
                        subtitle = "${uiState.collectionPercent}%",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    StitchStatKpiCard(
                        title = stringResource(Res.string.statistics_completed_classes),
                        value = "${uiState.classOutcome.completedCount}",
                        subtitle = "${uiState.classOutcome.completedCount}/${uiState.classOutcome.totalCount}",
                        icon = Icons.Outlined.EventAvailable,
                        iconBg = MoallemTheme.colors.gradeThreeContainer,
                        iconFg = MoallemTheme.colors.onGradeThreeContainer,
                        modifier = Modifier.weight(1f),
                    )
                    StitchStatKpiCard(
                        title = stringResource(Res.string.statistics_total_students),
                        value = "${uiState.totalStudents}",
                        subtitle = "على ${uiState.activeGroupsCount} مجموعات",
                        icon = Icons.Outlined.Groups,
                        iconBg = MoallemTheme.colors.gradeOneContainer,
                        iconFg = MoallemTheme.colors.onGradeOneContainer,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StitchStatKpiCard(
                            title = "نسبة الحضور",
                            value = "${uiState.overallAttendancePercent}%",
                            subtitle = "معدل الحضور",
                            icon = Icons.Outlined.HowToReg,
                            iconBg = MoallemTheme.colors.successContainer,
                            iconFg = MoallemTheme.colors.onSuccessContainer,
                            modifier = Modifier.weight(1f),
                        )
                        StitchStatKpiCard(
                            title = "إجمالي التحصيل",
                            value = "${uiState.totalCollectedEgp} ج.م",
                            subtitle = "${uiState.collectionPercent}% محصّل",
                            icon = Icons.Outlined.AccountBalanceWallet,
                            iconBg = MaterialTheme.colorScheme.primaryContainer,
                            iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StitchStatKpiCard(
                            title = "الحصص المكتملة",
                            value = "${uiState.classOutcome.completedCount}",
                            subtitle = "من ${uiState.classOutcome.totalCount} حصة",
                            icon = Icons.Outlined.EventAvailable,
                            iconBg = MoallemTheme.colors.gradeThreeContainer,
                            iconFg = MoallemTheme.colors.onGradeThreeContainer,
                            modifier = Modifier.weight(1f),
                        )
                        StitchStatKpiCard(
                            title = "إجمالي الطلاب",
                            value = "${uiState.totalStudents}",
                            subtitle = "${uiState.activeGroupsCount} مجموعات",
                            icon = Icons.Outlined.Groups,
                            iconBg = MoallemTheme.colors.gradeOneContainer,
                            iconFg = MoallemTheme.colors.onGradeOneContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Row 1 Diagrams: Revenue by Grade + Grade Distribution Donut
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RevenueByGradeCard(
                        gradeAnalytics = uiState.gradeAnalytics,
                        modifier = Modifier.weight(7f),
                    )
                    GradeDistributionDonutCard(
                        totalStudents = uiState.totalStudents,
                        gradeAnalytics = uiState.gradeAnalytics,
                        modifier = Modifier.weight(5f),
                    )
                }
            } else {
                GradeDistributionDonutCard(
                    totalStudents = uiState.totalStudents,
                    gradeAnalytics = uiState.gradeAnalytics,
                    modifier = Modifier.fillMaxWidth(),
                )
                RevenueByGradeCard(
                    gradeAnalytics = uiState.gradeAnalytics,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Row 2 Diagrams: Group Revenue Bars + Stacked Class Outcome Card
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    RevenueByGroupCard(
                        groupRevenues = uiState.groupRevenues,
                        modifier = Modifier.weight(7f),
                    )
                    StackedClassOutcomeCard(
                        outcome = uiState.classOutcome,
                        modifier = Modifier.weight(5f),
                    )
                }
            } else {
                StackedClassOutcomeCard(
                    outcome = uiState.classOutcome,
                    modifier = Modifier.fillMaxWidth(),
                )
                RevenueByGroupCard(
                    groupRevenues = uiState.groupRevenues,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun StitchStatKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconFg,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GradeDistributionDonutCard(
    totalStudents: Int,
    gradeAnalytics: List<GradeAnalytics>,
    modifier: Modifier = Modifier,
) {
    val trackColor = MoallemTheme.colors.surfaceContainerLow
    val gradeColors = gradeAnalytics.map { it.grade.accentColor() }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "توزيع الطلاب والحضور حسب المرحلة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "إجمالي $totalStudents طالب موزعين على 3 مراحل دراسية",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Butt)
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke,
                        )
                        val total = totalStudents.coerceAtLeast(1).toFloat()
                        var startAngle = -90f
                        gradeAnalytics.forEachIndexed { idx, metric ->
                            val sweep = (metric.studentCount / total) * 360f
                            if (sweep > 0f) {
                                drawArc(
                                    color = gradeColors[idx],
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    style = stroke,
                                )
                                startAngle += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = totalStudents.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "طالب",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    gradeAnalytics.forEach { metric ->
                        val (bg, fg, dot) = metric.grade.containerColors()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dot),
                                    )
                                    Text(
                                        text = metric.grade.localizedShortLabel(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = fg,
                                    )
                                }
                                Text(
                                    text = "${metric.studentCount} (${metric.attendancePercent}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = fg,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StackedClassOutcomeCard(
    outcome: ClassOutcomeBreakdown,
    modifier: Modifier = Modifier,
) {
    val total = outcome.totalCount.coerceAtLeast(1)
    val upcomingAndLive = outcome.upcomingCount + outcome.liveCount
    val completedFraction = outcome.completedCount.toFloat() / total
    val upcomingFraction = upcomingAndLive.toFloat() / total
    val missedFraction = outcome.missedCount.toFloat() / total
    val cancelledFraction = outcome.cancelledCount.toFloat() / total

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "ملخص حالات الحصص",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "إجمالي ${outcome.totalCount} حصة في الجدول الأسبوعي الحالي",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Stitch Stacked Horizontal Multi-Segment Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(MoallemTheme.colors.surfaceContainerLow),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (completedFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(completedFraction)
                            .fillMaxHeight()
                            .background(MoallemTheme.colors.success),
                    )
                }
                if (upcomingFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(upcomingFraction)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                if (missedFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(missedFraction)
                            .fillMaxHeight()
                            .background(MoallemTheme.colors.warning),
                    )
                }
                if (cancelledFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(cancelledFraction)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.error),
                    )
                }
            }

            // 2x2 Status Tiles
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutcomeMiniTile(
                        label = "تمت",
                        count = outcome.completedCount,
                        bg = MoallemTheme.colors.successContainer,
                        fg = MoallemTheme.colors.onSuccessContainer,
                        dot = MoallemTheme.colors.success,
                        modifier = Modifier.weight(1f),
                    )
                    OutcomeMiniTile(
                        label = "قادمة / جارية",
                        count = upcomingAndLive,
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        fg = MaterialTheme.colorScheme.onPrimaryContainer,
                        dot = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutcomeMiniTile(
                        label = "فائتة",
                        count = outcome.missedCount,
                        bg = MoallemTheme.colors.warningContainer,
                        fg = MoallemTheme.colors.onWarningContainer,
                        dot = MoallemTheme.colors.warning,
                        modifier = Modifier.weight(1f),
                    )
                    OutcomeMiniTile(
                        label = "ملغاة",
                        count = outcome.cancelledCount,
                        bg = MaterialTheme.colorScheme.errorContainer,
                        fg = MaterialTheme.colorScheme.onErrorContainer,
                        dot = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MoallemTheme.colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "معدل إتمام الحصص",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${outcome.completionPercent}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = MoallemTheme.colors.success,
                    )
                }
            }
        }
    }
}

@Composable
private fun OutcomeMiniTile(
    label: String,
    count: Int,
    bg: Color,
    fg: Color,
    dot: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dot),
                )
                Text(text = label, style = MaterialTheme.typography.labelMedium, color = fg)
            }
            Text(text = count.toString(), style = MaterialTheme.typography.titleMedium, color = fg)
        }
    }
}

@Composable
private fun RevenueByGradeCard(
    gradeAnalytics: List<GradeAnalytics>,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "تحصيل الاشتراكات حسب الصف الدراسي",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "مقارنة المبالغ المحصّلة بالمستهدف لكل مرحلة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            gradeAnalytics.forEachIndexed { index, metric ->
                val accent = metric.grade.accentColor()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                            )
                            Text(
                                text = "${metric.grade.arabicLabel} (${metric.studentCount} طالب)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "${metric.collectedEgp} / ${metric.expectedEgp} ج.م (${metric.collectionPercent}%)",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                    }
                    MetricProgressBar(
                        progress = metric.collectionPercent / 100f,
                        barColor = accent,
                    )
                }
                if (index < gradeAnalytics.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun RevenueByGroupCard(
    groupRevenues: List<GroupRevenueItem>,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "أداء وإيرادات المجموعات",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            groupRevenues.forEachIndexed { index, item ->
                val accent = item.grade.accentColor()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                )
                                Text(
                                    text = item.groupName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "${item.grade.localizedShortLabel()} • ${item.studentCount} طالب",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "${item.collectedEgp} / ${item.expectedEgp} ج.م",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                    }
                    MetricProgressBar(
                        progress = item.collectionPercent / 100f,
                        barColor = accent,
                    )
                }
                if (index < groupRevenues.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun MetricProgressBar(
    progress: Float,
    barColor: Color,
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape)
            .background(MoallemTheme.colors.surfaceContainerLow),
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(barColor),
            )
        }
    }
}
