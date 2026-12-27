package com.moalim.app.ui.classdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.AttendanceSummary
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.StudentAttendanceEntry
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.localizedLabel
import com.moalim.app.ui.components.shortArabicLabel
import com.moalim.app.ui.schedule.statusBadgeColors
import com.moalim.app.ui.schedule.typeBadgeColors
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.LocalDate
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.schedule_drawer_session_detail
import org.jetbrains.compose.resources.stringResource

private val TIME_SLOT_PRESETS = listOf(
    "10:00 ص" to "11:30 ص",
    "02:00 م" to "03:30 م",
    "04:00 م" to "05:30 م",
    "06:00 م" to "07:30 م",
    "08:00 م" to "09:30 م",
)

/**
 * Class Details Modal Popup (Desktop centered dialog / Mobile bottom sheet) hosting the full
 * Upcoming, Completed, and Missed/Cancelled Stitch workspaces without leaving the current screen.
 */
@Composable
fun ClassDetailModal(
    viewModel: ClassDetailViewModel,
    onDismiss: () -> Unit,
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

    StitchAdaptiveModal(
        title = session?.groupName ?: stringResource(Res.string.schedule_drawer_session_detail),
        subtitle = session?.let { "${CalendarCalculator.formatFullArabicDate(it.date)} • ${it.timeRangeLabel}" },
        onDismiss = onDismiss,
        maxDesktopWidth = 980.dp,
        headerBadge = session?.let { s ->
            {
                val (bg, fg) = statusBadgeColors(s.status, isDark = MoallemTheme.colors.isDark)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StitchGradePill(grade = s.grade)
                    StitchStatusPill(
                        label = s.status.localizedLabel(),
                        containerColor = bg,
                        contentColor = fg,
                        dotColor = if (s.status == ClassSessionStatus.LIVE) MoallemTheme.colors.success else null,
                    )
                }
            }
        },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 720.dp
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ClassDetailWorkspaceBody(
                    uiState = uiState,
                    session = session,
                    isDesktop = isWide,
                    showHeader = false,
                    viewModel = viewModel,
                    onOpenAttendance = { id ->
                        onDismiss()
                        onOpenAttendance(id)
                    },
                    onOpenClass = onOpenClass,
                )
            }
        }
    }

    ClassDetailActionDialogs(
        uiState = uiState,
        session = session,
        viewModel = viewModel,
    )
}

/**
 * Class Detail Screen matched to Stitch:
 * - Upcoming (`node_7408447374093927122`), Completed (`node_201501862571614938`), Missed (`node_798244203024905655`).
 */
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
            // Stitch Breadcrumb Back Link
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
                    contentDescription = "العودة إلى الجدول",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "العودة إلى الجدول",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            ClassDetailWorkspaceBody(
                uiState = uiState,
                session = session,
                isDesktop = isDesktop,
                showHeader = true,
                viewModel = viewModel,
                onOpenAttendance = onOpenAttendance,
                onOpenClass = onOpenClass,
            )
        }
    }

    ClassDetailActionDialogs(
        uiState = uiState,
        session = session,
        viewModel = viewModel,
    )
}

@Composable
private fun ClassDetailWorkspaceBody(
    uiState: ClassDetailUiState,
    session: ClassSession?,
    isDesktop: Boolean,
    showHeader: Boolean,
    viewModel: ClassDetailViewModel,
    onOpenAttendance: (classId: String) -> Unit,
    onOpenClass: (classId: String) -> Unit,
) {
    uiState.feedbackMessage?.let { feedback ->
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MoallemTheme.colors.successContainer,
            border = BorderStroke(1.dp, MoallemTheme.colors.success.copy(alpha = 0.4f)),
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
                        tint = MoallemTheme.colors.onSuccessContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoallemTheme.colors.onSuccessContainer,
                    )
                }
                TextButton(onClick = viewModel::clearFeedback) {
                    Text("إغلاق", color = MoallemTheme.colors.onSuccessContainer)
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
        if (showHeader) {
            ClassStitchHeader(session = session)
        }

        when (session.status) {
            ClassSessionStatus.UPCOMING,
            ClassSessionStatus.LIVE,
            -> UpcomingOrLiveWorkspace(
                session = session,
                roster = uiState.roster,
                summary = uiState.summary,
                isDesktop = isDesktop,
                onStartAttendance = {
                    if (viewModel.startAttendance()) {
                        onOpenAttendance(session.id)
                    }
                },
                onReschedule = { viewModel.openDialog(ClassDetailDialog.RESCHEDULE) },
                onCancel = { viewModel.openDialog(ClassDetailDialog.CANCEL) },
            )

            ClassSessionStatus.COMPLETED -> CompletedWorkspace(
                uiState = uiState,
                isDesktop = isDesktop,
                onLessonNotesChange = viewModel::onLessonNotesChange,
                onSaveNotes = viewModel::saveLessonNotes,
                onToggleRosterLock = viewModel::toggleRosterEditLock,
                onUpdateRosterStatus = viewModel::updateRosterStatus,
            )

            ClassSessionStatus.MISSED,
            ClassSessionStatus.CANCELLED,
            -> MissedOrCancelledWorkspace(
                session = session,
                createdMakeupSession = uiState.createdMakeupSession,
                onCreateMakeup = { viewModel.openDialog(ClassDetailDialog.CREATE_MAKEUP) },
                onOpenMakeup = { makeup -> onOpenClass(makeup.id) },
            )
        }
    }
}

@Composable
private fun ClassDetailActionDialogs(
    uiState: ClassDetailUiState,
    session: ClassSession?,
    viewModel: ClassDetailViewModel,
) {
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
                onConfirm = { date, start, end, _ -> viewModel.confirmReschedule(date, start, end) },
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
                onConfirm = { date, start, end, note -> viewModel.confirmCreateMakeup(date, start, end, note) },
            )

            null -> Unit
        }
    }
}

@Composable
private fun ClassStitchHeader(session: ClassSession) {
    val statusColors = statusBadgeColors(session.status, isDark = MoallemTheme.colors.isDark)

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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = session.groupName,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StitchGradePill(grade = session.grade)
                StitchStatusPill(
                    label = session.status.arabicLabel,
                    containerColor = statusColors.first,
                    contentColor = statusColors.second,
                    dotColor = if (session.status == ClassSessionStatus.LIVE) MoallemTheme.colors.success else null,
                )
                session.type.arabicLabel?.let { typeLabel ->
                    val typeColors = typeBadgeColors(session.type, isDark = MoallemTheme.colors.isDark)
                    StitchStatusPill(
                        label = typeLabel,
                        containerColor = typeColors.first,
                        contentColor = typeColors.second,
                    )
                }
            }

            Text(
                text = "${CalendarCalculator.formatFullArabicDate(session.date)} • ${session.timeRangeLabel} • ${session.studentCount} طالب",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun UpcomingOrLiveWorkspace(
    session: ClassSession,
    roster: List<StudentAttendanceEntry>,
    summary: AttendanceSummary,
    isDesktop: Boolean,
    onStartAttendance: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit,
) {
    val isLive = session.status == ClassSessionStatus.LIVE

    val controlsCard: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = mod,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = if (isLive) "الحصة جارية الآن" else "تجهيز وبدء الحصة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Metadata Grid (Stitch 3-column metadata cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetadataBox("المرحلة", session.grade.shortArabicLabel(), Modifier.weight(1f))
                    MetadataBox("الموعد", session.startTimeLabel, Modifier.weight(1f))
                    MetadataBox("الطلاب", "${session.studentCount} طالب", Modifier.weight(1f))
                }

                if (isLive) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MoallemTheme.colors.successContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "تم تحضير ${summary.attendedCount} من ${summary.total} طلاب حتى الآن.",
                            style = MaterialTheme.typography.labelLarge,
                            color = MoallemTheme.colors.onSuccessContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                if (!session.topicNote.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "موضوع الحصة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = session.topicNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Button(
                    onClick = onStartAttendance,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isLive) "متابعة تسجيل الحضور" else "بدء الحصة وتسجيل الحضور",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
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

    val rosterPreviewCard: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = mod,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "الطلاب المسجلون (${roster.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    StitchNumericBadge(text = session.grade.shortArabicLabel())
                }
                Text(
                    text = "بمجرد الضغط على «بدء الحصة» يمكنك تسجيل الحضور مباشرة بـ QR أو يدويًا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                roster.take(6).forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = entry.studentName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = entry.qrCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (isDesktop) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            controlsCard(Modifier.weight(7f))
            rosterPreviewCard(Modifier.weight(5f))
        }
    } else {
        controlsCard(Modifier.fillMaxWidth())
        rosterPreviewCard(Modifier.fillMaxWidth())
    }
}

@Composable
private fun MetadataBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun CompletedWorkspace(
    uiState: ClassDetailUiState,
    isDesktop: Boolean,
    onLessonNotesChange: (String) -> Unit,
    onSaveNotes: () -> Unit,
    onToggleRosterLock: () -> Unit,
    onUpdateRosterStatus: (String, AttendanceStatus) -> Unit,
) {
    val summary = uiState.summary

    // Stitch KPI Summary Row + Donut Chart Card
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AttendanceMetricTile(
            label = "الحضور المسجل",
            value = "${summary.attendedCount} / ${summary.total}",
            accent = MoallemTheme.colors.success,
            modifier = Modifier.weight(1f),
        )
        AttendanceMetricTile(
            label = "نسبة الحضور",
            value = "${summary.attendancePercent}%",
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        AttendanceMetricTile(
            label = "متأخر",
            value = summary.lateCount.toString(),
            accent = MoallemTheme.colors.gradeThree,
            modifier = Modifier.weight(1f),
        )
        AttendanceMetricTile(
            label = "الغياب",
            value = summary.absentCount.toString(),
            accent = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
    }

    // Stitch Attendance Donut Card
    AttendanceDonutSummaryCard(summary = summary)

    val rosterCard: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = mod,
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
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (uiState.isRosterUnlockedForEditing) {
                                "وضع التعديل مفتوح — يمكنك تعديل حالة أي طالب"
                            } else {
                                "الحضور مقفل بعد إتمام الحصة"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleRosterLock,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(
                            imageVector = if (uiState.isRosterUnlockedForEditing) Icons.Outlined.Lock else Icons.Outlined.Edit,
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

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

    val notesCard: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MoallemTheme.colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = mod,
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "تفاصيل الدرس وملاحظات الحصة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = uiState.lessonNotesDraft,
                    onValueChange = onLessonNotesChange,
                    placeholder = { Text("أضف ملخص ما تم شرحه أو الواجب المنزلي...") },
                    minLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = onSaveNotes,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("حفظ التعديلات", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (isDesktop) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            rosterCard(Modifier.weight(7f))
            notesCard(Modifier.weight(5f))
        }
    } else {
        notesCard(Modifier.fillMaxWidth())
        rosterCard(Modifier.fillMaxWidth())
    }
}

@Composable
private fun AttendanceDonutSummaryCard(summary: AttendanceSummary) {
    val successColor = MoallemTheme.colors.success
    val errorColor = MaterialTheme.colorScheme.error

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center,
            ) {
                val sweep = (summary.attendancePercent.coerceIn(0, 100) / 100f) * 360f
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = errorColor.copy(alpha = 0.25f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = successColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${summary.attendancePercent}%",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "حضور",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "نسبة الحضور والغياب",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                DonutLegendRow(
                    label = "حضر (حاضر + متأخر)",
                    value = "${summary.attendedCount} (${summary.attendancePercent}%)",
                    color = successColor,
                )
                DonutLegendRow(
                    label = "غاب",
                    value = "${summary.absentCount} (${100 - summary.attendancePercent}%)",
                    color = errorColor,
                )
            }
        }
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    value: String,
    color: Color,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = color,
            )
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
                StitchStatusPill(
                    label = entry.status.arabicLabel,
                    containerColor = badgeColor.copy(alpha = 0.18f),
                    contentColor = badgeColor,
                )
            }
        }
    }
}

@Composable
private fun MissedOrCancelledWorkspace(
    session: ClassSession,
    createdMakeupSession: ClassSession?,
    onCreateMakeup: () -> Unit,
    onOpenMakeup: (ClassSession) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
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
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (session.status == ClassSessionStatus.MISSED) "سبب فوات الحصة" else "سبب إلغاء الحصة",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Text(
                            text = session.cancellationReason ?: "لم يتم تسجيل سبب محدد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MoallemTheme.colors.warningContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EventRepeat,
                        contentDescription = null,
                        tint = MoallemTheme.colors.onWarningContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = "إنشاء حصة تعويضية",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "الحصص التعويضية تُنشأ حصريًا من الحصص الفائتة أو الملغاة.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (createdMakeupSession != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.successContainer,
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
                                color = MoallemTheme.colors.onSuccessContainer,
                            )
                            Text(
                                text = "${CalendarCalculator.formatFullArabicDate(createdMakeupSession.date)} • ${createdMakeupSession.timeRangeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoallemTheme.colors.onSuccessContainer,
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
                style = MaterialTheme.typography.labelSmall,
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
    AttendanceStatus.PRESENT -> MoallemTheme.colors.success
    AttendanceStatus.LATE -> MoallemTheme.colors.gradeThree
    AttendanceStatus.ABSENT -> MaterialTheme.colorScheme.error
}
