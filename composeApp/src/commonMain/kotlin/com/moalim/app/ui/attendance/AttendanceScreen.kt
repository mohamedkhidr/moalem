package com.moalim.app.ui.attendance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.ui.classdetail.attendanceStatusColor
import com.moalim.app.ui.theme.MoallemTheme

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onFinished()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = if (isDesktop) 1080.dp else 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column {
                        Text(
                            text = "تسجيل الحضور",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        uiState.session?.let { session ->
                            Text(
                                text = "${session.groupName} • ${session.timeRangeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.finishAndCompleteClass() },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("إنهاء الحصة وحفظ الحضور", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Live Counters Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiveCounterCard(
                    label = "الإجمالي",
                    count = uiState.summary.total,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                LiveCounterCard(
                    label = "حاضر",
                    count = uiState.summary.presentCount,
                    accent = MoallemTheme.colors.gradeTwo,
                    modifier = Modifier.weight(1f),
                )
                LiveCounterCard(
                    label = "متأخر",
                    count = uiState.summary.lateCount,
                    accent = MoallemTheme.colors.gradeThree,
                    modifier = Modifier.weight(1f),
                )
                LiveCounterCard(
                    label = "غائب",
                    count = uiState.summary.absentCount,
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
            }

            // QR Check-In Card
            QrCheckInCard(
                qrInput = uiState.qrInput,
                feedback = uiState.qrFeedback,
                pendingStudents = uiState.roster.filter { it.status != AttendanceStatus.PRESENT }.take(4),
                onQrInputChange = viewModel::onQrInputChange,
                onSubmitQr = { code -> viewModel.submitQrCode(code) },
            )

            // Search + Bulk Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("ابحث باسم الطالب أو رمز QR...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )

                OutlinedButton(
                    onClick = viewModel::markAllPresent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(54.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("تحضير الكل", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Manual Roster List
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "التحضير اليدوي (${uiState.filteredRoster.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    if (uiState.filteredRoster.isEmpty()) {
                        Text(
                            text = "لا يوجد طلاب مطابقون لبحثك.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    } else {
                        uiState.filteredRoster.forEach { entry ->
                            AttendanceRosterRow(
                                entry = entry,
                                onSelectStatus = { status -> viewModel.markStudent(entry.studentId, status) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveCounterCard(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QrCheckInCard(
    qrInput: String,
    feedback: QrFeedbackBanner?,
    pendingStudents: List<StudentAttendanceEntry>,
    onQrInputChange: (String) -> Unit,
    onSubmitQr: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "تسجيل الحضور السريع عبر QR",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = qrInput,
                    onValueChange = onQrInputChange,
                    placeholder = { Text("أدخل أو امسح رمز QR (مثال: MOALLEM-STU-101)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = { onSubmitQr(qrInput) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(54.dp),
                ) {
                    Text("تسجيل", style = MaterialTheme.typography.labelLarge)
                }
            }

            if (pendingStudents.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "مسح سريع:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    pendingStudents.forEach { student ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MoallemTheme.colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSubmitQr(student.qrCode) },
                        ) {
                            Text(
                                text = student.qrCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }

            if (feedback != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (feedback.isError) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    } else {
                        MoallemTheme.colors.livePillContainer
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (feedback.isError) {
                                Icons.Outlined.ErrorOutline
                            } else {
                                Icons.Outlined.CheckCircle
                            },
                            contentDescription = null,
                            tint = if (feedback.isError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MoallemTheme.colors.livePillContent
                            },
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = feedback.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (feedback.isError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MoallemTheme.colors.livePillContent
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceRosterRow(
    entry: StudentAttendanceEntry,
    onSelectStatus: (AttendanceStatus) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.studentName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = entry.qrCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AttendanceStatus.entries.forEach { status ->
                    val selected = entry.status == status
                    val statusColor = attendanceStatusColor(status)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) statusColor.copy(alpha = 0.22f) else Color.Transparent,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) statusColor else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectStatus(status) },
                    ) {
                        Text(
                            text = status.arabicLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) statusColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
