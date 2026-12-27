package com.moalim.app.ui.attendance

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.classdetail.attendanceStatusColor
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.ic_whatsapp_alert
import moalim.composeapp.generated.resources.modal_absent_all_present
import moalim.composeapp.generated.resources.modal_absent_review_action
import moalim.composeapp.generated.resources.modal_absent_review_subtitle
import moalim.composeapp.generated.resources.modal_absent_review_title
import moalim.composeapp.generated.resources.modal_absent_whatsapp_send
import moalim.composeapp.generated.resources.modal_absent_whatsapp_sent
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Active Attendance Taking Screen matched 1:1 to Stitch (`node_15715416595596969295` & `node_7995993850246942739`):
 * - Contextual top bar with Grade + Live pills and Finish button
 * - Desktop 12-column split (5 cols QR Scanner + Feedback, 7 cols Live Counters + Roster Table)
 */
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
        val isDesktop = maxWidth >= 900.dp
        var showAbsentReviewModal by rememberSaveable { mutableStateOf(false) }
        var alertedStudentIds by remember { mutableStateOf<Set<String>>(emptySet()) }
        val absentStudents = uiState.roster.filter { it.status == AttendanceStatus.ABSENT }

        Column(modifier = Modifier.fillMaxSize()) {
            // Contextual Stitch Task Flow Header
            Surface(
                color = MoallemTheme.colors.surfaceContainerLowest,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MoallemTheme.colors.surfaceContainerLow,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onBack),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = "رجوع",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = uiState.session?.let { "تسجيل الحضور — ${it.groupName}" }
                                            ?: "تسجيل الحضور",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    uiState.session?.let { session ->
                                        if (isDesktop) {
                                            StitchGradePill(grade = session.grade)
                                            StitchStatusPill(
                                                label = "جارية الآن",
                                                containerColor = MoallemTheme.colors.successContainer,
                                                contentColor = MoallemTheme.colors.onSuccessContainer,
                                                dotColor = MoallemTheme.colors.success,
                                            )
                                        }
                                    }
                                }
                                uiState.session?.let { session ->
                                    Text(
                                        text = "${CalendarCalculator.formatFullArabicDate(session.date)} • ${session.timeRangeLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { showAbsentReviewModal = true },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_whatsapp_alert),
                                    contentDescription = null,
                                    tint = MoallemTheme.colors.success,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "${stringResource(Res.string.modal_absent_review_action)} (${absentStudents.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            Button(
                                onClick = { viewModel.finishAndCompleteClass() },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.FactCheck,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (isDesktop) "إنهاء الحصة وحفظ الحضور" else "إنهاء وحفظ",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            // Main Workspace
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (isDesktop) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 1240.dp)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        // Start Column (5/12): QR Scanner + Live Feedback
                        Column(
                            modifier = Modifier.weight(5f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            QrCheckInCard(
                                qrInput = uiState.qrInput,
                                feedback = uiState.qrFeedback,
                                pendingStudents = uiState.roster.filter { it.status != AttendanceStatus.PRESENT }.take(5),
                                onQrInputChange = viewModel::onQrInputChange,
                                onSubmitQr = { code -> viewModel.submitQrCode(code) },
                            )
                        }

                        // End Column (7/12): Summary Counters + Roster Table
                        Column(
                            modifier = Modifier.weight(7f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            LiveCountersStrip(uiState = uiState)
                            RosterSearchAndTableCard(
                                uiState = uiState,
                                onSearchChange = viewModel::onSearchQueryChange,
                                onMarkAllPresent = viewModel::markAllPresent,
                                onSelectStatus = viewModel::markStudent,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        LiveCountersStrip(uiState = uiState)
                        QrCheckInCard(
                            qrInput = uiState.qrInput,
                            feedback = uiState.qrFeedback,
                            pendingStudents = uiState.roster.filter { it.status != AttendanceStatus.PRESENT }.take(4),
                            onQrInputChange = viewModel::onQrInputChange,
                            onSubmitQr = { code -> viewModel.submitQrCode(code) },
                        )
                        RosterSearchAndTableCard(
                            uiState = uiState,
                            onSearchChange = viewModel::onSearchQueryChange,
                            onMarkAllPresent = viewModel::markAllPresent,
                            onSelectStatus = viewModel::markStudent,
                        )
                    }
                }
            }
        }

        // Stitch Absent Review Modal (`#absent-modal`) with WhatsApp Parent Alert Buttons
        if (showAbsentReviewModal) {
            StitchAdaptiveModal(
                title = stringResource(Res.string.modal_absent_review_title),
                subtitle = stringResource(Res.string.modal_absent_review_subtitle),
                onDismiss = { showAbsentReviewModal = false },
                maxDesktopWidth = 600.dp,
                headerBadge = {
                    StitchNumericBadge(
                        text = "${absentStudents.size}",
                        containerColor = if (absentStudents.isNotEmpty()) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MoallemTheme.colors.successContainer
                        },
                        contentColor = if (absentStudents.isNotEmpty()) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MoallemTheme.colors.onSuccessContainer
                        },
                    )
                },
            ) {
                if (absentStudents.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MoallemTheme.colors.successContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MoallemTheme.colors.onSuccessContainer,
                            )
                            Text(
                                text = stringResource(Res.string.modal_absent_all_present),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoallemTheme.colors.onSuccessContainer,
                            )
                        }
                    }
                } else {
                    absentStudents.forEach { student ->
                        val sent = student.studentId in alertedStudentIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MoallemTheme.colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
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

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sent) {
                                        MoallemTheme.colors.surfaceContainer
                                    } else {
                                        MoallemTheme.colors.successContainer
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = !sent) {
                                            alertedStudentIds = alertedStudentIds + student.studentId
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_whatsapp_alert),
                                            contentDescription = null,
                                            tint = if (sent) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MoallemTheme.colors.onSuccessContainer
                                            },
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = if (sent) {
                                                stringResource(Res.string.modal_absent_whatsapp_sent)
                                            } else {
                                                stringResource(Res.string.modal_absent_whatsapp_send)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (sent) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MoallemTheme.colors.onSuccessContainer
                                            },
                                        )
                                    }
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
private fun LiveCountersStrip(uiState: AttendanceUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        LiveCounterCard(
            label = "حضر",
            count = uiState.summary.presentCount,
            subtitle = "من أصل ${uiState.summary.total}",
            accent = MoallemTheme.colors.success,
            modifier = Modifier.weight(1f),
        )
        LiveCounterCard(
            label = "متأخر",
            count = uiState.summary.lateCount,
            subtitle = "حضور متأخر",
            accent = MoallemTheme.colors.gradeThree,
            modifier = Modifier.weight(1f),
        )
        LiveCounterCard(
            label = "غاب",
            count = uiState.summary.absentCount,
            subtitle = "لم يسجلوا بعد",
            accent = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LiveCounterCard(
    label: String,
    count: Int,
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
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineLarge,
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
private fun QrCheckInCard(
    qrInput: String,
    feedback: QrFeedbackBanner?,
    pendingStudents: List<StudentAttendanceEntry>,
    onQrInputChange: (String) -> Unit,
    onSubmitQr: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "مسح كارت الطالب",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "قارئ QR جاهز ومفعّل للتحضير الفوري",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                StitchStatusPill(
                    label = "متصل",
                    containerColor = MoallemTheme.colors.successContainer,
                    contentColor = MoallemTheme.colors.onSuccessContainer,
                    dotColor = MoallemTheme.colors.success,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = qrInput,
                    onValueChange = onQrInputChange,
                    placeholder = { Text("امسح الكارت أو أدخل كود الطالب (MOALLEM-STU-101)...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MoallemTheme.colors.surfaceContainerLowest,
                        unfocusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    ),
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "معاينة مسح سريع لبطاقات الطلاب:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pendingStudents.forEach { student ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSubmitQr(student.qrCode) },
                            ) {
                                Text(
                                    text = student.qrCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (feedback != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (feedback.isError) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MoallemTheme.colors.successContainer
                    },
                    border = BorderStroke(
                        1.dp,
                        if (feedback.isError) MaterialTheme.colorScheme.error else MoallemTheme.colors.success,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (feedback.isError) {
                                Icons.Outlined.ErrorOutline
                            } else {
                                Icons.Outlined.CheckCircle
                            },
                            contentDescription = null,
                            tint = if (feedback.isError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MoallemTheme.colors.onSuccessContainer
                            },
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = feedback.message,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (feedback.isError) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MoallemTheme.colors.onSuccessContainer
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RosterSearchAndTableCard(
    uiState: AttendanceUiState,
    onSearchChange: (String) -> Unit,
    onMarkAllPresent: () -> Unit,
    onSelectStatus: (String, AttendanceStatus) -> Unit,
) {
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "الطلاب المسجلون الآن (${uiState.filteredRoster.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(
                    onClick = onMarkAllPresent,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("تحضير الكل", style = MaterialTheme.typography.labelMedium)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("ابحث باسم الطالب أو رمز QR...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (uiState.filteredRoster.isEmpty()) {
                Text(
                    text = "لا يوجد طلاب مطابقون لبحثك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(20.dp),
                )
            } else {
                uiState.filteredRoster.forEachIndexed { index, entry ->
                    AttendanceRosterRow(
                        entry = entry,
                        onSelectStatus = { status -> onSelectStatus(entry.studentId, status) },
                    )
                    if (index < uiState.filteredRoster.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.studentName,
                style = MaterialTheme.typography.titleMedium,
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
                    color = if (selected) statusColor.copy(alpha = 0.2f) else MoallemTheme.colors.surfaceContainerLow,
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
