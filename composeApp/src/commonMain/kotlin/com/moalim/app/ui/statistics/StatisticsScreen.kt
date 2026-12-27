package com.moalim.app.ui.statistics

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.ui.schedule.accentColor
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessionsSource.collectAsStateWithLifecycle()
    val attendance by viewModel.attendanceSource.collectAsStateWithLifecycle()
    val groups by viewModel.groupsSource.collectAsStateWithLifecycle()
    val students by viewModel.studentsSource.collectAsStateWithLifecycle()

    LaunchedEffect(sessions, attendance, groups, students) {
        viewModel.refresh()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "الإحصائيات والتقارير",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "مؤشرات حية للحضور والإيرادات وإتمام الحصص عبر جميع الصفوف",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // KPI Summary Strip
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatKpiCard(
                        title = "نسبة الحضور العامة",
                        value = "${uiState.overallAttendancePercent}%",
                        subtitle = "من الحصص المكتملة والجارية",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        title = "الإيرادات المحصّلة",
                        value = "${uiState.totalCollectedEgp} ج.م",
                        subtitle = "من أصل ${uiState.totalExpectedEgp} ج.م (${uiState.collectionPercent}%)",
                        accent = MoallemTheme.colors.gradeTwo,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        title = "معدل إتمام الحصص",
                        value = "${uiState.classOutcome.completionPercent}%",
                        subtitle = "${uiState.classOutcome.completedCount} مكتملة من ${uiState.classOutcome.totalCount}",
                        accent = MoallemTheme.colors.gradeThree,
                        modifier = Modifier.weight(1f),
                    )
                    StatKpiCard(
                        title = "إجمالي الطلاب",
                        value = "${uiState.totalStudents}",
                        subtitle = "موزعين على ${uiState.activeGroupsCount} مجموعات",
                        accent = MoallemTheme.colors.gradeOne,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatKpiCard(
                            title = "نسبة الحضور",
                            value = "${uiState.overallAttendancePercent}%",
                            subtitle = "معدل الحضور الفعلي",
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        StatKpiCard(
                            title = "الإيرادات المحصّلة",
                            value = "${uiState.totalCollectedEgp} ج.م",
                            subtitle = "${uiState.collectionPercent}% من الإجمالي",
                            accent = MoallemTheme.colors.gradeTwo,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatKpiCard(
                            title = "إتمام الحصص",
                            value = "${uiState.classOutcome.completionPercent}%",
                            subtitle = "${uiState.classOutcome.completedCount} / ${uiState.classOutcome.totalCount} حصة",
                            accent = MoallemTheme.colors.gradeThree,
                            modifier = Modifier.weight(1f),
                        )
                        StatKpiCard(
                            title = "إجمالي الطلاب",
                            value = "${uiState.totalStudents}",
                            subtitle = "${uiState.activeGroupsCount} مجموعات نشطة",
                            accent = MoallemTheme.colors.gradeOne,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    AttendanceTrendsCard(
                        gradeAnalytics = uiState.gradeAnalytics,
                        modifier = Modifier.weight(1f),
                    )
                    ClassCompletionCard(
                        outcome = uiState.classOutcome,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                AttendanceTrendsCard(
                    gradeAnalytics = uiState.gradeAnalytics,
                    modifier = Modifier.fillMaxWidth(),
                )
                ClassCompletionCard(
                    outcome = uiState.classOutcome,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            RevenueByGradeCard(gradeAnalytics = uiState.gradeAnalytics)
            RevenueByGroupCard(groupRevenues = uiState.groupRevenues)
        }
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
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
private fun AttendanceTrendsCard(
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "مؤشرات الحضور حسب الصف",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "نسبة الطلاب الحاضرين والمتأخرين في الحصص المسجّلة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            gradeAnalytics.forEach { metric ->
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
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                            )
                            Text(
                                text = metric.grade.arabicLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "${metric.attendancePercent}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = accent,
                        )
                    }
                    MetricProgressBar(
                        progress = metric.attendancePercent / 100f,
                        barColor = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassCompletionCard(
    outcome: ClassOutcomeBreakdown,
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "إتمام الحصص مقابل الفائتة والملغاة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "توزيع حالات الحصص في الجدول الأسبوعي الحالي",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val total = outcome.totalCount.coerceAtLeast(1)
            val upcomingAndLive = outcome.upcomingCount + outcome.liveCount

            OutcomeMetricRow(
                label = "حصص مكتملة",
                count = outcome.completedCount,
                percent = outcome.completionPercent,
                color = MoallemTheme.colors.gradeTwo,
            )
            OutcomeMetricRow(
                label = "قادمة وجارية الآن",
                count = upcomingAndLive,
                percent = (upcomingAndLive * 100) / total,
                color = MaterialTheme.colorScheme.primary,
            )
            OutcomeMetricRow(
                label = "فائتة / ملغاة (${outcome.missedCount} فائتة • ${outcome.cancelledCount} ملغاة)",
                count = outcome.missedOrCancelledCount,
                percent = outcome.missedOrCancelledPercent,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun OutcomeMetricRow(
    label: String,
    count: Int,
    percent: Int,
    color: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "$count حصة ($percent%)",
                style = MaterialTheme.typography.labelLarge,
                color = color,
            )
        }
        MetricProgressBar(
            progress = percent / 100f,
            barColor = color,
        )
    }
}

@Composable
private fun RevenueByGradeCard(
    gradeAnalytics: List<GradeAnalytics>,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "توزيع الإيرادات حسب الصف الدراسي",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            gradeAnalytics.forEachIndexed { index, metric ->
                val accent = metric.grade.accentColor()
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${metric.grade.arabicLabel} (${metric.studentCount} طالب)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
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
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "الإيرادات حسب المجموعة",
                style = MaterialTheme.typography.titleMedium,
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
                            Text(
                                text = item.groupName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${item.grade.arabicLabel} • ${item.studentCount} طالب",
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
            .height(9.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MoallemTheme.colors.surfaceContainerLow),
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor),
            )
        }
    }
}
