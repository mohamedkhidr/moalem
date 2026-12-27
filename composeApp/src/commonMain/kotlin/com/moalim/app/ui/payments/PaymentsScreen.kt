package com.moalim.app.ui.payments

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.schedule.SessionBadge
import com.moalim.app.ui.schedule.accentColor
import com.moalim.app.ui.students.paymentBadgeColors
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PaymentsScreen(
    viewModel: PaymentsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val studentsSource by viewModel.studentsSource.collectAsStateWithLifecycle()
    val groupsSource by viewModel.groupsSource.collectAsStateWithLifecycle()

    LaunchedEffect(studentsSource, groupsSource) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "المالية والاشتراكات",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "نسبة التحصيل: ${uiState.summary.collectionPercent}% لشهر ${uiState.selectedMonth}",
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

            // Monthly KPI Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PaymentKpiCard(
                    title = "المحصّل",
                    amountEgp = uiState.summary.collectedEgp,
                    subtitle = "${uiState.summary.paidCount} طالب",
                    accent = MoallemTheme.colors.gradeTwo,
                    modifier = Modifier.weight(1f),
                )
                PaymentKpiCard(
                    title = "المعلق",
                    amountEgp = uiState.summary.pendingEgp,
                    subtitle = "${uiState.summary.pendingCount} طالب",
                    accent = MoallemTheme.colors.gradeThree,
                    modifier = Modifier.weight(1f),
                )
                PaymentKpiCard(
                    title = "المتأخر",
                    amountEgp = uiState.summary.overdueEgp,
                    subtitle = "${uiState.summary.overdueCount} طالب",
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
            }

            uiState.lastActionFeedback?.let { feedback ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.livePillContainer,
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
                            tint = MoallemTheme.colors.livePillContent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = feedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = MoallemTheme.colors.livePillContent,
                        )
                    }
                }
            }

            // Grade filter chips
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
                SecondaryGrade.entries.forEach { grade ->
                    PaymentFilterChip(
                        label = grade.arabicLabel,
                        selected = uiState.selectedGrade == grade,
                        onClick = { viewModel.selectGrade(grade) },
                    )
                }
            }

            // Group filter chips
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

            // Status filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PaymentFilterChip(
                    label = "كل الحالات",
                    selected = uiState.selectedPaymentStatus == null,
                    onClick = { viewModel.selectPaymentStatus(null) },
                )
                PaymentStatus.entries.forEach { status ->
                    PaymentFilterChip(
                        label = status.arabicLabel,
                        selected = uiState.selectedPaymentStatus == status,
                        onClick = { viewModel.selectPaymentStatus(status) },
                    )
                }
            }

            if (uiState.filteredRecords.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "لا توجد سجلات مالية مطابقة للتصفية الحالية.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.filteredRecords.forEach { student ->
                        PaymentRowCard(
                            student = student,
                            groupName = uiState.groupNamesById[student.groupId].orEmpty(),
                            onMarkPaid = { viewModel.markAsPaid(student.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentKpiCard(
    title: String,
    amountEgp: Int,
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
                text = "$amountEgp ج.م",
                style = MaterialTheme.typography.titleLarge,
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
private fun PaymentRowCard(
    student: StudentRecord,
    groupName: String,
    onMarkPaid: () -> Unit,
) {
    val gradeColor = student.grade.accentColor()
    val badgeColors = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(gradeColor),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${student.grade.arabicLabel} • $groupName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${student.monthlyFeeEgp} ج.م",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        SessionBadge(
                            label = student.paymentStatus.arabicLabel,
                            containerColor = badgeColors.first,
                            contentColor = badgeColors.second,
                            showPulseDot = false,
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
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (MoallemTheme.colors.isDark) 0.22f else 0.14f)
        } else {
            MoallemTheme.colors.surfaceContainerLow
        },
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
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}
