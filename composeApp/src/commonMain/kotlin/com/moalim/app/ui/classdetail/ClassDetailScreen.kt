package com.moalim.app.ui.classdetail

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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.AttendanceSummary
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.schedule.SessionBadge
import com.moalim.app.ui.schedule.accentColor
import com.moalim.app.ui.schedule.statusBadgeColors
import com.moalim.app.ui.schedule.typeBadgeColors
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.LocalDate

private val TIME_SLOT_PRESETS = listOf(
    "10:00 ص" to "11:30 ص",
    "02:00 م" to "03:30 م",
    "04:00 م" to "05:30 م",
    "06:00 م" to "07:30 م",
    "08:00 م" to "09:30 م",
)

@Composable
fun ClassDetailScreen(
    viewModel: ClassDetailViewModel,
    onBack: () -> Unit,
    onOpenAttendance: (classId: String) -> Unit,
    onOpenClass: (classId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionsSource by viewModel.sessionsSource.collectAsStateWithLifecycle()
    val attendanceSource by viewModel.attendanceSource.collectAsStateWithLifecycle()

    LaunchedEffect(sessionsSource, attendanceSource) {
        viewModel.refreshFromRepository()
    }

    val session = uiState.session

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = if (isDesktop) 1040.dp else 720.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
                Text(
                    text = "تفاصيل الحصة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            uiState.feedbackMessage?.let { feedback ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.livePillContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = MoallemTheme.colors.livePillContent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = feedback,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoallemTheme.colors.livePillContent,
                            )
                        }
                        TextButton(onClick = viewModel::clearFeedback) {
                            Text("إغلاق", color = MoallemTheme.colors.livePillContent)
                        }
                    }
                }
            }

            if (session == null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "تعذّر العثور على بيانات هذه الحصة.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            } else {
                ClassHeaderCard(session = session)

                when (session.status) {
                    ClassSessionStatus.UPCOMING,
                    ClassSessionStatus.LIVE,
                    -> UpcomingOrLiveSection(
                        session = session,
                        summary = uiState.summary,
                        onStartAttendance = {
                            if (viewModel.startAttendance()) {
                                onOpenAttendance(session.id)
                            }
                        },
                        onReschedule = { viewModel.openDialog(ClassDetailDialog.RESCHEDULE) },
                        onCancel = { viewModel.openDialog(ClassDetailDialog.CANCEL) },
                    )

                    ClassSessionStatus.COMPLETED -> CompletedClassSection(
                        uiState = uiState,
                        onLessonNotesChange = viewModel::onLessonNotesChange,
                        onSaveNotes = viewModel::saveLessonNotes,
                        onToggleRosterLock = viewModel::toggleRosterEditLock,
                        onUpdateRosterStatus = viewModel::updateRosterStatus,
                    )

                    ClassSessionStatus.MISSED,
                    ClassSessionStatus.CANCELLED,
                    -> MissedOrCancelledSection(
                        session = session,
                        createdMakeupSession = uiState.createdMakeupSession,
                        onCreateMakeup = { viewModel.openDialog(ClassDetailDialog.CREATE_MAKEUP) },
                        onOpenMakeup = { makeup -> onOpenClass(makeup.id) },
                    )
                }
            }
        }
    }

    // Lifecycle Dialogs
    if (session != null) {
        when (uiState.activeDialog) {
            ClassDetailDialog.RESCHEDULE -> ScheduleDateTimeDialog(
                title = "إعادة جدولة الحصة",
                confirmLabel = "تأكيد إعادة الجدولة",
                dateOptions = uiState.availableDateOptions,
                initialDate = session.date,
                initialStart = session.startTimeLabel,
                initialEnd = session.endTimeLabel,
                includeNoteField = false,
                onDismiss = viewModel::dismissDialog,
                onConfirm = { date, start, end, _ ->
                    viewModel.confirmReschedule(date, start, end)
                },
            )

            ClassDetailDialog.CANCEL -> CancelClassDialog(
                onDismiss = viewModel::dismissDialog,
                onConfirm = { reason -> viewModel.confirmCancel(reason) },
            )

            ClassDetailDialog.CREATE_MAKEUP -> ScheduleDateTimeDialog(
                title = "إنشاء حصة تعويضية",
                confirmLabel = "إنشاء الحصة التعويضية",
                dateOptions = uiState.availableDateOptions,
                initialDate = uiState.availableDateOptions.getOrElse(1) { session.date },
                initialStart = session.startTimeLabel,
                initialEnd = session.endTimeLabel,
                includeNoteField = true,
                onDismiss = viewModel::dismissDialog,
                onConfirm = { date, start, end, note ->
                    viewModel.confirmCreateMakeup(date, start, end, note)
                },
            )

            null -> Unit
        }
    }
}

@Composable
private fun ClassHeaderCard(session: ClassSession) {
    val gradeColor = session.grade.accentColor()
    val statusColors = statusBadgeColors(session.status, isDark = MoallemTheme.colors.isDark)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(gradeColor),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = session.groupName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = session.grade.arabicLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = gradeColor,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    session.type.arabicLabel?.let { typeLabel ->
                        val typeColors = typeBadgeColors(session.type, isDark = MoallemTheme.colors.isDark)
                        SessionBadge(
                            label = typeLabel,
                            containerColor = typeColors.first,
                            contentColor = typeColors.second,
                            showPulseDot = false,
                        )
                    }
                    SessionBadge(
                        label = session.status.arabicLabel,
                        containerColor = statusColors.first,
                        contentColor = statusColors.second,
                        showPulseDot = session.status == ClassSessionStatus.LIVE,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = CalendarCalculator.formatFullArabicDate(session.date),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = session.timeRangeLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.People,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${session.studentCount} طالب",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingOrLiveSection(
    session: ClassSession,
    summary: AttendanceSummary,
    onStartAttendance: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit,
) {
    val isLive = session.status == ClassSessionStatus.LIVE

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isLive) {
                    MoallemTheme.colors.livePillContainer
                } else {
                    MoallemTheme.colors.surfaceContainerLow
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = if (isLive) {
                            MoallemTheme.colors.livePillContent
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isLive) {
                                "الحصة جارية الآن"
                            } else {
                                "حصة قادمة — الموعد ${session.startTimeLabel}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isLive) {
                                MoallemTheme.colors.livePillContent
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = if (isLive) {
                                "تم تحضير ${summary.attendedCount} من ${summary.total} طلاب حتى الآن."
                            } else {
                                "يمكنك بدء تسجيل الحضور بـ QR أو تعديل الموعد أو إلغاء الحصة."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isLive) {
                                MoallemTheme.colors.livePillContent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }

            if (!session.topicNote.isNullOrBlank()) {
                Text(
                    text = "موضوع الحصة: ${session.topicNote}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(
                onClick = onStartAttendance,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (isLive) "متابعة تسجيل الحضور" else "بدء تسجيل الحضور",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onReschedule,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EventRepeat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("إعادة جدولة", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("إلغاء الحصة", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun CompletedClassSection(
    uiState: ClassDetailUiState,
    onLessonNotesChange: (String) -> Unit,
    onSaveNotes: () -> Unit,
    onToggleRosterLock: () -> Unit,
    onUpdateRosterStatus: (String, AttendanceStatus) -> Unit,
) {
    val summary = uiState.summary

    // Attendance KPI cards
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AttendanceMetricTile(
            label = "نسبة الحضور",
            value = "${summary.attendancePercent}%",
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        AttendanceMetricTile(
            label = "حاضر",
            value = summary.presentCount.toString(),
            accent = MoallemTheme.colors.gradeTwo,
            modifier = Modifier.weight(1f),
        )
        AttendanceMetricTile(
            label = "متأخر",
            value = summary.lateCount.toString(),
            accent = MoallemTheme.colors.gradeThree,
            modifier = Modifier.weight(1f),
        )
        AttendanceMetricTile(
            label = "غائب",
            value = summary.absentCount.toString(),
            accent = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
    }

    // Lesson Notes Card
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "ملاحظات الدرس",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = uiState.lessonNotesDraft,
                onValueChange = onLessonNotesChange,
                placeholder = { Text("أضف ملخص ما تم شرحه أو الواجب المنزلي...") },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = onSaveNotes,
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("حفظ الملاحظات", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    // Student Roster (Locked by default, explicitly unlockable)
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "كشف حضور الطلاب",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (uiState.isRosterUnlockedForEditing) {
                            "وضع التعديل مفتوح — يمكنك تعديل حالة أي طالب"
                        } else {
                            "الحضور مقفل بعد إتمام الحصة"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedButton(
                    onClick = onToggleRosterLock,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(
                        imageVector = if (uiState.isRosterUnlockedForEditing) {
                            Icons.Outlined.Lock
                        } else {
                            Icons.Outlined.Edit
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (uiState.isRosterUnlockedForEditing) "قفل الحضور" else "تعديل الحضور",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.roster.forEach { entry ->
                    CompletedRosterRow(
                        entry = entry,
                        editable = uiState.isRosterUnlockedForEditing,
                        onSelectStatus = { status -> onUpdateRosterStatus(entry.studentId, status) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CompletedRosterRow(
    entry: StudentAttendanceEntry,
    editable: Boolean,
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

            if (editable) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AttendanceStatus.entries.forEach { status ->
                        val selected = entry.status == status
                        val chipColor = attendanceStatusColor(status)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) chipColor.copy(alpha = 0.22f) else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (selected) chipColor else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectStatus(status) },
                        ) {
                            Text(
                                text = status.arabicLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) chipColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            } else {
                val badgeColor = attendanceStatusColor(entry.status)
                SessionBadge(
                    label = entry.status.arabicLabel,
                    containerColor = badgeColor.copy(alpha = 0.18f),
                    contentColor = badgeColor,
                    showPulseDot = false,
                )
            }
        }
    }
}

@Composable
private fun MissedOrCancelledSection(
    session: ClassSession,
    createdMakeupSession: ClassSession?,
    onCreateMakeup: () -> Unit,
    onOpenMakeup: (ClassSession) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (session.status == ClassSessionStatus.MISSED) {
                                "سبب فوات الحصة"
                            } else {
                                "سبب إلغاء الحصة"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = session.cancellationReason ?: "لم يتم تسجيل سبب محدد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            if (createdMakeupSession != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "تم جدولة حصة تعويضية",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${CalendarCalculator.formatFullArabicDate(createdMakeupSession.date)} • ${createdMakeupSession.timeRangeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenMakeup(createdMakeupSession) },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text("فتح الحصة", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Button(
                onClick = onCreateMakeup,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.EventRepeat,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "إنشاء حصة تعويضية",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun AttendanceMetricTile(
    label: String,
    value: String,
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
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
private fun ScheduleDateTimeDialog(
    title: String,
    confirmLabel: String,
    dateOptions: List<LocalDate>,
    initialDate: LocalDate,
    initialStart: String,
    initialEnd: String,
    includeNoteField: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, String, String, String) -> Unit,
) {
    var selectedDate by remember { mutableStateOf(initialDate) }
    var selectedSlot by remember { mutableStateOf(initialStart to initialEnd) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MoallemTheme.colors.surfaceContainerLowest,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "اختر التاريخ",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    dateOptions.forEach { date ->
                        val selected = date == selectedDate
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MoallemTheme.colors.surfaceContainerLow,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedDate = date },
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = CalendarCalculator.arabicDayName(date.dayOfWeek),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${date.day} ${CalendarCalculator.arabicMonthName(date.month)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "اختر التوقيت",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TIME_SLOT_PRESETS.forEach { slot ->
                        val selected = slot == selectedSlot
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MoallemTheme.colors.surfaceContainerLow,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedSlot = slot },
                        ) {
                            Text(
                                text = "${slot.first} - ${slot.second}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                if (includeNoteField) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("ملاحظة اختيارية") },
                        placeholder = { Text("مثال: تعويض حصة الإجازة الرسمية") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedDate, selectedSlot.first, selectedSlot.second, note) }) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
    )
}

@Composable
private fun CancelClassDialog(
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit,
) {
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MoallemTheme.colors.surfaceContainerLowest,
        title = {
            Text("إلغاء الحصة", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "سيتم تحويل الحصة إلى حالة «ملغاة» ويمكنك إنشاء حصة تعويضية لها مباشرة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("سبب الإلغاء") },
                    placeholder = { Text("مثال: ظرف طارئ أو إجازة رسمية") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text("تأكيد الإلغاء")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("تراجع")
            }
        },
    )
}

@Composable
fun attendanceStatusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> MoallemTheme.colors.gradeTwo
    AttendanceStatus.LATE -> MoallemTheme.colors.gradeThree
    AttendanceStatus.ABSENT -> MaterialTheme.colorScheme.error
}
