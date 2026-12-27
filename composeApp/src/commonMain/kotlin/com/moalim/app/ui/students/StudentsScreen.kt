package com.moalim.app.ui.students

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
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.moalim.app.ui.schedule.SessionBadge
import com.moalim.app.ui.schedule.accentColor
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StudentsScreen(
    onAddStudent: () -> Unit,
    viewModel: StudentsViewModel = koinViewModel(),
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "دليل الطلاب",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${uiState.students.size} طالب مطابق للتصفية",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = onAddStudent,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("إضافة طالب", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = { Text("ابحث بالاسم أو رقم الهاتف أو رمز QR...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Grade filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterPill(
                    label = "الكل",
                    selected = uiState.selectedGrade == null,
                    onClick = { viewModel.selectGrade(null) },
                )
                SecondaryGrade.entries.forEach { grade ->
                    FilterPill(
                        label = grade.arabicLabel,
                        selected = uiState.selectedGrade == grade,
                        onClick = { viewModel.selectGrade(grade) },
                    )
                }
            }

            // Payment status filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterPill(
                    label = "كل الحالات المالية",
                    selected = uiState.selectedPaymentStatus == null,
                    onClick = { viewModel.selectPaymentStatus(null) },
                )
                PaymentStatus.entries.forEach { status ->
                    FilterPill(
                        label = status.arabicLabel,
                        selected = uiState.selectedPaymentStatus == status,
                        onClick = { viewModel.selectPaymentStatus(status) },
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
                    FilterPill(
                        label = "كل المجموعات",
                        selected = uiState.selectedGroupId == null,
                        onClick = { viewModel.selectGroup(null) },
                    )
                    uiState.availableGroups.forEach { group ->
                        FilterPill(
                            label = group.displayName,
                            selected = uiState.selectedGroupId == group.id,
                            onClick = { viewModel.selectGroup(group.id) },
                        )
                    }
                }
            }

            if (uiState.students.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "لا يوجد طلاب مطابقون للبحث أو التصفية الحالية.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.students.forEach { student ->
                        StudentRowCard(
                            student = student,
                            groupName = uiState.groupNamesById[student.groupId] ?: "مجموعة غير محددة",
                            onShowQr = { viewModel.openQrDialog(student) },
                        )
                    }
                }
            }
        }
    }

    uiState.qrDialogStudent?.let { student ->
        AlertDialog(
            onDismissRequest = viewModel::dismissQrDialog,
            containerColor = MoallemTheme.colors.surfaceContainerLowest,
            text = {
                StudentQrCard(
                    studentName = student.fullName,
                    grade = student.grade,
                    groupName = uiState.groupNamesById[student.groupId] ?: "",
                    scheduleSummary = null,
                    monthlyFeeEgp = student.monthlyFeeEgp,
                    qrCode = student.qrCode,
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissQrDialog) {
                    Text("إغلاق")
                }
            },
        )
    }
}

@Composable
private fun StudentRowCard(
    student: StudentRecord,
    groupName: String,
    onShowQr: () -> Unit,
) {
    val gradeColor = student.grade.accentColor()
    val paymentColors = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)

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
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = student.phone,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        SessionBadge(
                            label = student.paymentStatus.arabicLabel,
                            containerColor = paymentColors.first,
                            contentColor = paymentColors.second,
                            showPulseDot = false,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onShowQr,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("QR", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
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
            maxLines = 1,
        )
    }
}

fun paymentBadgeColors(
    status: PaymentStatus,
    isDark: Boolean,
): Pair<Color, Color> = when (status) {
    PaymentStatus.PAID -> if (isDark) {
        Color(0xFF064E3B) to Color(0xFF6EE7B7)
    } else {
        Color(0xFFDCFCE7) to Color(0xFF166534)
    }

    PaymentStatus.PENDING -> if (isDark) {
        Color(0xFF451A03) to Color(0xFFFCD34D)
    } else {
        Color(0xFFFEF3C7) to Color(0xFF92400E)
    }

    PaymentStatus.OVERDUE -> if (isDark) {
        Color(0xFF450A0A) to Color(0xFFFECACA)
    } else {
        Color(0xFFFEE2E2) to Color(0xFF991B1B)
    }
}
