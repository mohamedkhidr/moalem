package com.moalim.app.ui.groups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchSegmentedTabs
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.schedule.ClassSessionCard
import com.moalim.app.ui.schedule.ScheduleFilterBar
import com.moalim.app.ui.theme.MoallemTheme

/**
 * Group Details Screen matched to Stitch (`node_2237690974781302882` & `node_2471626678803286545`):
 * - Breadcrumb + Grade Pill + Edit Group button
 * - 3 Stitch KPI Summary Cards (Students, Monthly Sessions, Monthly Revenue)
 * - 1:1 Home Schedule filter parity (`ScheduleFilterBar` + Stitch `ClassSessionCard`).
 */
@Composable
fun GroupDetailsScreen(
    viewModel: GroupDetailsViewModel,
    onBack: () -> Unit,
    onOpenClass: (classId: String) -> Unit,
    onEditGroup: ((groupId: String) -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val groupsSource by viewModel.groupsSource.collectAsStateWithLifecycle()
    val sessionsSource by viewModel.sessionsSource.collectAsStateWithLifecycle()

    LaunchedEffect(groupsSource, sessionsSource) {
        viewModel.refresh()
    }

    val group = uiState.group

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 900.dp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = if (isDesktop) 1140.dp else 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Stitch Breadcrumb
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "المجموعات",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "المجموعات",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (group != null) {
                    Text(
                        text = "/ ${group.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (group == null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "تعذّر العثور على بيانات هذه المجموعة.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            } else {
                // Group Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = group.displayName,
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            StitchGradePill(grade = group.grade)
                        }
                        Text(
                            text = "المواعيد الثابتة: ${group.scheduleSummary} • ${group.durationMinutes} دقيقة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (onEditGroup != null) {
                        OutlinedButton(
                            onClick = { onEditGroup(group.id) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("تعديل المجموعة", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // 3 Stitch Group Summary KPIs
                val (gradeBg, gradeFg, _) = group.grade.containerColors()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GroupKpiCard(
                        title = "طلاب المجموعة",
                        value = "${group.enrolledStudentCount}",
                        badgeText = "طالب مسجّل",
                        icon = Icons.Outlined.Groups,
                        iconBg = gradeBg,
                        iconFg = gradeFg,
                        modifier = Modifier.weight(1f),
                    )
                    GroupKpiCard(
                        title = "حصص المجموعة",
                        value = "${uiState.allGroupSessions.size}",
                        badgeText = "مطابق للجدول",
                        icon = Icons.Outlined.CalendarMonth,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    GroupKpiCard(
                        title = "الاشتراك الشهري",
                        value = "${group.monthlyFeeEgp} ج.م",
                        badgeText = uiState.financialSummary?.let { "متوقع ${it.expectedMonthlyRevenueEgp} ج.م" } ?: "",
                        icon = Icons.Outlined.Payments,
                        iconBg = MoallemTheme.colors.warningContainer,
                        iconFg = MoallemTheme.colors.onWarningContainer,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Stitch Segmented Tabs
                StitchSegmentedTabs(
                    options = GroupDetailsTab.entries,
                    selected = uiState.activeTab,
                    label = { it.arabicLabel },
                    onSelect = viewModel::selectTab,
                )

                when (uiState.activeTab) {
                    GroupDetailsTab.CLASSES -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MoallemTheme.colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "تصفية حصص المجموعة (مطابقة للشاشة الرئيسية)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                ScheduleFilterBar(
                                    selectedGrade = null,
                                    onSelectGrade = {},
                                    selectedStatus = uiState.selectedStatusFilter,
                                    onSelectStatus = viewModel::selectStatusFilter,
                                    showGradeFilters = false,
                                )
                            }
                        }

                        if (uiState.filteredSessions.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MoallemTheme.colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "لا توجد حصص مطابقة لهذه الحالة داخل المجموعة.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(20.dp),
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.filteredSessions.forEach { session ->
                                    ClassSessionCard(
                                        session = session,
                                        onClick = { onOpenClass(session.id) },
                                    )
                                }
                            }
                        }
                    }

                    GroupDetailsTab.STUDENTS -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MoallemTheme.colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.People,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "قائمة طلاب المجموعة (${uiState.enrolledStudents.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                uiState.enrolledStudents.forEachIndexed { index, student ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = student.studentName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = student.qrCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (index < uiState.enrolledStudents.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    }
                                }
                            }
                        }
                    }

                    GroupDetailsTab.FINANCIAL -> {
                        uiState.financialSummary?.let { finance ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                GroupFinanceTile(
                                    label = "المتوقع شهريًا",
                                    value = "${finance.expectedMonthlyRevenueEgp} ج.م",
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                GroupFinanceTile(
                                    label = "المحصّل",
                                    value = "${finance.collectedRevenueEgp} ج.م",
                                    accent = MoallemTheme.colors.success,
                                    modifier = Modifier.weight(1f),
                                )
                                GroupFinanceTile(
                                    label = "المتبقي",
                                    value = "${finance.pendingRevenueEgp} ج.م",
                                    accent = MoallemTheme.colors.gradeThree,
                                    modifier = Modifier.weight(1f),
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
private fun GroupKpiCard(
    title: String,
    value: String,
    badgeText: String,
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
            modifier = Modifier.padding(14.dp),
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
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (badgeText.isNotBlank()) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GroupFinanceTile(
    label: String,
    value: String,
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
            )
        }
    }
}
