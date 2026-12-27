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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchSegmentedTabs
import com.moalim.app.ui.components.localizedLabel
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.schedule.ClassSessionCard
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_all
import moalim.composeapp.generated.resources.action_reset
import moalim.composeapp.generated.resources.nav_groups
import moalim.composeapp.generated.resources.schedule_filter_content
import moalim.composeapp.generated.resources.schedule_filter_status
import moalim.composeapp.generated.resources.schedule_filter_type
import moalim.composeapp.generated.resources.schedule_filters_title
import org.jetbrains.compose.resources.stringResource

/**
 * Group Details Screen matched 1:1 to Stitch (`node_2237690974781302882` Desktop & `node_2471626678803286545` Mobile):
 * - Breadcrumb + Inline Group Switcher Dropdown + Grade Pill + Primary Attendance / Exceptional Class / Edit CTAs
 * - 3 Stitch KPI Summary Cards
 * - 2-Column Desktop Workspace with Sidebar Filters matching Home Schedule 1:1 (Content, Status, Type)
 *   alongside Group Schedule/Classes, Enrolled Students, and Financial Summary tabs.
 */
@Composable
fun GroupDetailsScreen(
    viewModel: GroupDetailsViewModel,
    onBack: () -> Unit,
    onOpenClass: (classId: String) -> Unit,
    onStartAttendance: ((classId: String) -> Unit)? = null,
    onAddExceptionalClass: (() -> Unit)? = null,
    onSwitchGroup: ((groupId: String) -> Unit)? = null,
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
                .widthIn(max = if (isDesktop) 1280.dp else 720.dp)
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
                    contentDescription = stringResource(Res.string.nav_groups),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(Res.string.nav_groups),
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
                // Stitch Header: Group Switcher Dropdown + Grade Pill + Primary CTAs
                if (isDesktop) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (onSwitchGroup != null && uiState.allGroups.size > 1) {
                                    Box(modifier = Modifier.widthIn(min = 260.dp, max = 380.dp)) {
                                        MoallemDropdown(
                                            label = "",
                                            options = uiState.allGroups,
                                            selectedOption = group,
                                            optionLabel = { "${it.displayName} (${it.grade.arabicLabel})" },
                                            onOptionSelected = { selected ->
                                                if (selected.id != group.id) onSwitchGroup(selected.id)
                                            },
                                        )
                                    }
                                } else {
                                    Text(
                                        text = group.displayName,
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                StitchGradePill(grade = group.grade)
                            }
                            Text(
                                text = "المواعيد الثابتة: ${group.scheduleSummary} • ${group.monthlyFeeEgp} ج.م/شهر",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val attendanceClassId = uiState.primaryAttendanceSessionId
                            if (onStartAttendance != null && attendanceClassId != null) {
                                Button(
                                    onClick = { onStartAttendance(attendanceClassId) },
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.QrCodeScanner,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("تسجيل الحضور", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            if (onAddExceptionalClass != null) {
                                OutlinedButton(
                                    onClick = onAddExceptionalClass,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("حصة استثنائية", style = MaterialTheme.typography.labelLarge)
                                }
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
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("تعديل", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = group.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            StitchGradePill(grade = group.grade)
                        }
                        Text(
                            text = "المواعيد الثابتة: ${group.scheduleSummary} • ${group.monthlyFeeEgp} ج.م/شهر",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val attendanceClassId = uiState.primaryAttendanceSessionId
                            if (onStartAttendance != null && attendanceClassId != null) {
                                Button(
                                    onClick = { onStartAttendance(attendanceClassId) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Outlined.QrCodeScanner, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("الحضور", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            if (onEditGroup != null) {
                                OutlinedButton(
                                    onClick = { onEditGroup(group.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text("تعديل المجموعة", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // 3 Stitch KPI Summary Cards
                val summary = uiState.financialSummary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GroupKpiCard(
                        title = "إجمالي الطلاب",
                        value = "${summary?.enrolledStudentsCount ?: group.enrolledStudentCount}",
                        subtitle = group.grade.localizedShortLabel(),
                        icon = Icons.Outlined.People,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    GroupKpiCard(
                        title = "الحصص المسجلة",
                        value = "${uiState.allGroupSessions.size}",
                        subtitle = "معروض ${uiState.filteredSessions.size}",
                        icon = Icons.Outlined.CalendarMonth,
                        iconBg = MoallemTheme.colors.gradeTwoContainer,
                        iconFg = MoallemTheme.colors.onGradeTwoContainer,
                        modifier = Modifier.weight(1f),
                    )
                    GroupKpiCard(
                        title = "التحصيل المتوقع",
                        value = "${summary?.expectedMonthlyRevenueEgp ?: 0} ج.م",
                        subtitle = "محصّل ${summary?.collectedRevenueEgp ?: 0} ج.م",
                        icon = Icons.Outlined.Payments,
                        iconBg = MoallemTheme.colors.successContainer,
                        iconFg = MoallemTheme.colors.onSuccessContainer,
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
                        if (isDesktop) {
                            // 2-Column Desktop Workspace matching Stitch Home Schedule Filter Sidebar 1:1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                GroupScheduleSidebarFilters(
                                    uiState = uiState,
                                    onSelectContent = viewModel::selectContentFilter,
                                    onSelectStatus = viewModel::selectStatusFilter,
                                    onSelectType = viewModel::selectTypeFilter,
                                    onReset = viewModel::clearFilters,
                                    modifier = Modifier.width(248.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    GroupSessionsListContent(
                                        uiState = uiState,
                                        onOpenClass = onOpenClass,
                                        onClearFilters = viewModel::clearFilters,
                                    )
                                }
                            }
                        } else {
                            GroupScheduleSidebarFilters(
                                uiState = uiState,
                                onSelectContent = viewModel::selectContentFilter,
                                onSelectStatus = viewModel::selectStatusFilter,
                                onSelectType = viewModel::selectTypeFilter,
                                onReset = viewModel::clearFilters,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            GroupSessionsListContent(
                                uiState = uiState,
                                onOpenClass = onOpenClass,
                                onClearFilters = viewModel::clearFilters,
                            )
                        }
                    }

                    GroupDetailsTab.STUDENTS -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MoallemTheme.colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "قائمة الطلاب المسجلين (${uiState.enrolledStudents.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                if (uiState.enrolledStudents.isEmpty()) {
                                    Text(
                                        text = "لا يوجد طلاب مسجلون في هذه المجموعة حاليًا.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                } else {
                                    uiState.enrolledStudents.forEach { student ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = student.studentName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = student.qrCode,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            StitchNumericBadge(text = "${group.monthlyFeeEgp} ج.م")
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }

                    GroupDetailsTab.FINANCIAL -> {
                        if (summary != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MoallemTheme.colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "الملخص المالي للمجموعة",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    FinancialRow("قيمة الاشتراك الشهري للطالب", "${summary.monthlyFeeEgp} ج.م")
                                    FinancialRow("إجمالي المتوقع شهريًا", "${summary.expectedMonthlyRevenueEgp} ج.م")
                                    FinancialRow("المحصّل حتى الآن", "${summary.collectedRevenueEgp} ج.م", MoallemTheme.colors.success)
                                    FinancialRow("المتبقي قيد التحصيل", "${summary.pendingRevenueEgp} ج.م", MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupScheduleSidebarFilters(
    uiState: GroupDetailsUiState,
    onSelectContent: (ClassContentType?) -> Unit,
    onSelectStatus: (ClassStatusFilter) -> Unit,
    onSelectType: (ClassSessionType?) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FilterList,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(Res.string.schedule_filters_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (uiState.hasActiveFilters) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onReset)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(Res.string.action_reset),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Content Filter
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.schedule_filter_content),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val allLabel = stringResource(Res.string.action_all)
                val items = listOf(
                    null to allLabel,
                    ClassContentType.EXPLANATION to ClassContentType.EXPLANATION.localizedLabel(),
                    ClassContentType.EXAM to ClassContentType.EXAM.localizedLabel(),
                    ClassContentType.REVIEW to ClassContentType.REVIEW.localizedLabel(),
                )
                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pair.forEach { (value, label) ->
                            GroupFilterChip(
                                label = label,
                                selected = uiState.selectedContentFilter == value,
                                onClick = { onSelectContent(value) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Status Filter Dropdown
            val statusLabels = ClassStatusFilter.entries.associateWith { it.localizedLabel() }
            MoallemDropdown(
                label = stringResource(Res.string.schedule_filter_status),
                options = ClassStatusFilter.entries,
                selectedOption = uiState.selectedStatusFilter,
                optionLabel = { statusLabels[it] ?: it.arabicLabel },
                onOptionSelected = onSelectStatus,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Type Filter
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.schedule_filter_type),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val allLabel = stringResource(Res.string.action_all)
                val items = listOf(
                    null to allLabel,
                    ClassSessionType.REGULAR to ClassSessionType.REGULAR.localizedLabel(),
                    ClassSessionType.EXCEPTIONAL to ClassSessionType.EXCEPTIONAL.localizedLabel(),
                    ClassSessionType.MAKEUP to ClassSessionType.MAKEUP.localizedLabel(),
                )
                items.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pair.forEach { (value, label) ->
                            GroupFilterChip(
                                label = label,
                                selected = uiState.selectedTypeFilter == value,
                                onClick = { onSelectType(value) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupSessionsListContent(
    uiState: GroupDetailsUiState,
    onOpenClass: (String) -> Unit,
    onClearFilters: () -> Unit,
) {
    if (uiState.filteredSessions.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "لا توجد حصص مطابقة لخيارات التصفية الحالية.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (uiState.hasActiveFilters) {
                    OutlinedButton(onClick = onClearFilters, shape = RoundedCornerShape(10.dp)) {
                        Text(stringResource(Res.string.action_reset))
                    }
                }
            }
        }
    } else {
        uiState.filteredSessions.forEach { session ->
            ClassSessionCard(
                session = session,
                onClick = { onOpenClass(session.id) },
            )
        }
    }
}

@Composable
private fun GroupFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else Color.Transparent,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun GroupKpiCard(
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
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconFg,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FinancialRow(
    label: String,
    value: String,
    valueColor: Color? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface,
        )
    }
}
