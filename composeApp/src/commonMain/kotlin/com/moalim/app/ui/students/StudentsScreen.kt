package com.moalim.app.ui.students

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_all
import moalim.composeapp.generated.resources.students_add_button
import moalim.composeapp.generated.resources.students_search_hint
import moalim.composeapp.generated.resources.students_subtitle
import moalim.composeapp.generated.resources.students_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Students Directory Screen matched to Stitch (`node_9921519253485080896` & `node_14175966396517215216`).
 */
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

    val overdueCount = studentsSource.count { it.paymentStatus == PaymentStatus.OVERDUE }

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
            // Stitch Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.students_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.students_subtitle),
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
                    Text(stringResource(Res.string.students_add_button), style = MaterialTheme.typography.labelLarge)
                }
            }

            // Search & Grade Filter Bar (Stitch rounded-full grade pills)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text(stringResource(Res.string.students_search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MoallemTheme.colors.surfaceContainerLowest,
                        unfocusedContainerColor = MoallemTheme.colors.surfaceContainerLowest,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Grade Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val allSelected = uiState.selectedGrade == null
                    Surface(
                        shape = CircleShape,
                        color = if (allSelected) MaterialTheme.colorScheme.primary else MoallemTheme.colors.surfaceContainerLowest,
                        border = if (allSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { viewModel.selectGrade(null) },
                    ) {
                        Text(
                            text = stringResource(Res.string.action_all),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (allSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }

                    SecondaryGrade.entries.forEach { grade ->
                        val selected = uiState.selectedGrade == grade
                        val (bg, fg, dot) = grade.containerColors()
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            border = if (selected) BorderStroke(2.dp, dot) else null,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.selectGrade(grade) },
                        ) {
                            Text(
                                text = grade.localizedShortLabel(),
                                style = MaterialTheme.typography.labelMedium,
                                color = fg,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                // Payment status & Group filters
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.students.forEach { student ->
                        StitchStudentCard(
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
private fun StitchStudentCard(
    student: StudentRecord,
    groupName: String,
    onShowQr: () -> Unit,
) {
    val paymentColors = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            StitchNumericBadge(text = student.qrCode)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StitchGradePill(grade = student.grade)
                            StitchStatusPill(
                                label = student.paymentStatus.arabicLabel,
                                containerColor = paymentColors.first,
                                contentColor = paymentColors.second,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onShowQr),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "بطاقة QR",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Student & Group Info Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$groupName • ${student.monthlyFeeEgp} ج.م / شهر",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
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
        Color(0xFFDCFCE7) to Color(0xFF14532D)
    }

    PaymentStatus.PENDING -> if (isDark) {
        Color(0xFF451A03) to Color(0xFFFCD34D)
    } else {
        Color(0xFFFEF3C7) to Color(0xFF78350F)
    }

    PaymentStatus.OVERDUE -> if (isDark) {
        Color(0xFF7F1D1D) to Color(0xFFFEE2E2)
    } else {
        Color(0xFFFEF2F2) to Color(0xFF991B1B)
    }
}
