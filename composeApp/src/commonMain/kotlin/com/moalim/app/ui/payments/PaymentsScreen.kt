package com.moalim.app.ui.payments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.students.paymentBadgeColors
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.payments_collected
import moalim.composeapp.generated.resources.payments_overdue
import moalim.composeapp.generated.resources.payments_pending
import moalim.composeapp.generated.resources.payments_subtitle
import moalim.composeapp.generated.resources.payments_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Payments Screen matched 1:1 to Stitch (`node_13280962568165345432` & `node_9873648514883342771`):
 * - 3 Stitch KPI Summary Cards (Collected with % pill, Pending, Overdue with alert border)
 * - Month, Grade, Group, and Status multi-criteria filters
 * - Clean table-style student payment list with one-tap Mark as Paid + receipt timestamp.
 */
@Composable
fun PaymentsScreen(
    viewModel: PaymentsViewModel = koinViewModel(),
    sessionRepository: SessionRepository = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val studentsSource by viewModel.studentsSource.collectAsStateWithLifecycle()
    val groupsSource by viewModel.groupsSource.collectAsStateWithLifecycle()
    val sessionState by sessionRepository.sessionState.collectAsStateWithLifecycle()
    val activeGrades = (sessionState.supportedGrades + studentsSource.map { it.grade } + groupsSource.map { it.grade })
        .sortedBy { it.ordinal }

    LaunchedEffect(studentsSource, groupsSource) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.payments_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.payments_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Box(modifier = Modifier.width(if (isDesktop) 210.dp else 155.dp)) {
                    MoallemDropdown(
                        label = "",
                        options = uiState.availableMonths,
                        selectedOption = uiState.selectedMonth,
                        optionLabel = { it },
                        onOptionSelected = viewModel::selectMonth,
                    )
                }
            }

            // 3 Stitch KPI Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StitchPaymentKpiCard(
                    title = stringResource(Res.string.payments_collected),
                    amountText = "${uiState.summary.collectedEgp} ج.م",
                    badgeText = "${uiState.summary.collectionPercent}%",
                    badgeContainer = MoallemTheme.colors.successContainer,
                    badgeContent = MoallemTheme.colors.onSuccessContainer,
                    icon = Icons.Outlined.AccountBalanceWallet,
                    iconBg = MoallemTheme.colors.successContainer,
                    iconFg = MoallemTheme.colors.onSuccessContainer,
                    amountColor = MaterialTheme.colorScheme.onSurface,
                    isErrorBorder = false,
                    modifier = Modifier.weight(1f),
                )
                StitchPaymentKpiCard(
                    title = stringResource(Res.string.payments_pending),
                    amountText = "${uiState.summary.pendingEgp} ج.م",
                    badgeText = "${uiState.summary.pendingCount}",
                    badgeContainer = MaterialTheme.colorScheme.primaryContainer,
                    badgeContent = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = Icons.Outlined.Today,
                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                    iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                    amountColor = MaterialTheme.colorScheme.onSurface,
                    isErrorBorder = false,
                    modifier = Modifier.weight(1f),
                )
                StitchPaymentKpiCard(
                    title = stringResource(Res.string.payments_overdue),
                    amountText = "${uiState.summary.overdueEgp} ج.م",
                    badgeText = "${uiState.summary.overdueCount} طالب",
                    badgeContainer = MaterialTheme.colorScheme.errorContainer,
                    badgeContent = MaterialTheme.colorScheme.onErrorContainer,
                    icon = Icons.Outlined.WarningAmber,
                    iconBg = MoallemTheme.colors.warningContainer,
                    iconFg = MoallemTheme.colors.onWarningContainer,
                    amountColor = MaterialTheme.colorScheme.error,
                    isErrorBorder = uiState.summary.overdueCount > 0,
                    modifier = Modifier.weight(1f),
                )
            }

            uiState.lastActionFeedback?.let { feedback ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.successContainer,
                    border = BorderStroke(1.dp, MoallemTheme.colors.success.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MoallemTheme.colors.onSuccessContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = feedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = MoallemTheme.colors.onSuccessContainer,
                        )
                    }
                }
            }

            // Grade & Group Filter Chips
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PaymentFilterChip(
                        label = "الكل",
                        selected = uiState.selectedGrade == null,
                        onClick = { viewModel.selectGrade(null) },
                    )
                    activeGrades.forEach { grade ->
                        PaymentFilterChip(
                            label = grade.localizedShortLabel(),
                            selected = uiState.selectedGrade == grade,
                            onClick = { viewModel.selectGrade(grade) },
                        )
                    }
                }

                if (uiState.availableGroups.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PaymentFilterChip(
                            label = "كل المجموعات",
                            selected = uiState.selectedGroupId == null,
                            onClick = { viewModel.selectGroup(null) },
                        )
                        uiState.availableGroups.forEach { group ->
                            PaymentFilterChip(
                                label = group.displayName,
                                selected = uiState.selectedGroupId == group.id,
                                onClick = { viewModel.selectGroup(group.id) },
                            )
                        }
                    }
                }
            }

            // Stitch Table Card with Segmented Status Tabs Header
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
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusTabPill(
                            label = "كل الحالات (${uiState.summary.paidCount + uiState.summary.pendingCount + uiState.summary.overdueCount})",
                            selected = uiState.selectedPaymentStatus == null,
                            onClick = { viewModel.selectPaymentStatus(null) },
                        )
                        PaymentStatus.entries.forEach { status ->
                            val count = when (status) {
                                PaymentStatus.PAID -> uiState.summary.paidCount
                                PaymentStatus.PENDING -> uiState.summary.pendingCount
                                PaymentStatus.OVERDUE -> uiState.summary.overdueCount
                            }
                            StatusTabPill(
                                label = "${status.arabicLabel} ($count)",
                                selected = uiState.selectedPaymentStatus == status,
                                onClick = { viewModel.selectPaymentStatus(status) },
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (uiState.filteredRecords.isEmpty()) {
                        Text(
                            text = "لا توجد سجلات مالية مطابقة للتصفية الحالية.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp),
                        )
                    } else {
                        uiState.filteredRecords.forEachIndexed { index, student ->
                            PaymentTableRow(
                                student = student,
                                groupName = uiState.groupNamesById[student.groupId].orEmpty(),
                                onMarkPaid = { viewModel.markAsPaid(student.id) },
                            )
                            if (index < uiState.filteredRecords.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StitchPaymentKpiCard(
    title: String,
    amountText: String,
    badgeText: String,
    badgeContainer: Color,
    badgeContent: Color,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    amountColor: Color,
    isErrorBorder: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (isErrorBorder) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
        ),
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
                    color = if (isErrorBorder) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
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
                text = amountText,
                style = MaterialTheme.typography.headlineMedium,
                color = amountColor,
            )
            StitchStatusPill(
                label = badgeText,
                containerColor = badgeContainer,
                contentColor = badgeContent,
            )
        }
    }
}

@Composable
private fun PaymentTableRow(
    student: StudentRecord,
    groupName: String,
    onMarkPaid: () -> Unit,
) {
    val badgeColors = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = student.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                StitchGradePill(grade = student.grade)
            }
            Text(
                text = groupName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${student.monthlyFeeEgp} ج.م",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (student.paymentStatus == PaymentStatus.OVERDUE) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
                StitchStatusPill(
                    label = student.paymentStatus.arabicLabel,
                    containerColor = badgeColors.first,
                    contentColor = badgeColors.second,
                )
            }
            student.lastReceiptLabel?.let { receipt ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = receipt,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (student.paymentStatus != PaymentStatus.PAID) {
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onMarkPaid,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("تسجيل الدفع", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun StatusTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLow,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun PaymentFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}
