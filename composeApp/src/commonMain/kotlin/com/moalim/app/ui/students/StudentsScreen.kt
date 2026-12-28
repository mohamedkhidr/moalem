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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_all
import moalim.composeapp.generated.resources.ic_qr_badge
import moalim.composeapp.generated.resources.ic_whatsapp_alert
import moalim.composeapp.generated.resources.modal_absent_whatsapp_send
import moalim.composeapp.generated.resources.modal_absent_whatsapp_sent
import moalim.composeapp.generated.resources.modal_qr_title
import moalim.composeapp.generated.resources.students_add_button
import moalim.composeapp.generated.resources.students_empty
import moalim.composeapp.generated.resources.students_search_hint
import moalim.composeapp.generated.resources.students_subtitle
import moalim.composeapp.generated.resources.students_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Students Directory Screen matched 1:1 to Stitch (`node_9921519253485080896` Desktop & `node_14175966396517215216` Mobile):
 * - Search bar with Scan QR button + rounded-full Grade filter pills + Payment filter pills
 * - Featured 3-Column Student Search Result Detail Card (Student & Group Data, Attendance & Performance Bar, Exam Grades)
 * - Quick QR Export Modal (`#qr-modal`) & WhatsApp parent contact action
 * - Clickable student roster below to switch the active featured student profile.
 */
@Composable
fun StudentsScreen(
    onAddStudent: () -> Unit,
    viewModel: StudentsViewModel = koinViewModel(),
    scheduleRepository: ScheduleRepository = koinInject(),
    sessionRepository: SessionRepository = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val studentsSource by viewModel.studentsSource.collectAsStateWithLifecycle()
    val groupsSource by viewModel.groupsSource.collectAsStateWithLifecycle()
    val attendanceByClass by scheduleRepository.attendanceByClass.collectAsStateWithLifecycle()
    val sessionState by sessionRepository.sessionState.collectAsStateWithLifecycle()
    val activeGrades = (sessionState.supportedGrades + studentsSource.map { it.grade } + groupsSource.map { it.grade })
        .sortedBy { it.ordinal }

    LaunchedEffect(studentsSource, groupsSource) {
        viewModel.refresh()
    }

    var selectedStudentId by rememberSaveable { mutableStateOf<String?>(null) }
    var whatsappSentIds by rememberSaveable { mutableStateOf(emptyList<String>()) }

    val featuredStudent = uiState.students.firstOrNull { it.id == selectedStudentId }
        ?: uiState.students.firstOrNull()
    val groupNameById = groupsSource.associate { it.id to it.displayName }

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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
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

            // Stitch Search + Scan QR + Grade & Payment Filters
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
                        modifier = Modifier.weight(1f),
                    )

                    OutlinedButton(
                        onClick = {
                            featuredStudent?.let { viewModel.onSearchQueryChange(it.qrCode) }
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        if (isDesktop) {
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("مسح باركود / QR", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Rounded-Full Grade Pills + Payment Status Pills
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

                    activeGrades.forEach { grade ->
                        val selected = uiState.selectedGrade == grade
                        val (bg, fg, dot) = grade.containerColors()
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            border = if (selected) BorderStroke(1.5.dp, dot) else null,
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

                    Spacer(modifier = Modifier.size(4.dp))

                    PaymentStatus.entries.forEach { status ->
                        val selected = uiState.selectedPaymentStatus == status
                        FilterPill(
                            label = status.arabicLabel,
                            selected = selected,
                            onClick = {
                                viewModel.selectPaymentStatus(if (selected) null else status)
                            },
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
                        text = stringResource(Res.string.students_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            } else {
                // Stitch Featured Student Search Result Detail Card (3 Columns on Desktop)
                if (featuredStudent != null) {
                    val whatsappSent = featuredStudent.id in whatsappSentIds
                    val studentAttendanceEntries = attendanceByClass.values
                        .flatten()
                        .filter { it.studentId == featuredStudent.id || it.qrCode == featuredStudent.qrCode }
                    val totalSessions = studentAttendanceEntries.size
                    val attendedSessions = studentAttendanceEntries.count { it.status != AttendanceStatus.ABSENT }
                    StitchFeaturedStudentDetailCard(
                        student = featuredStudent,
                        groupName = groupNameById[featuredStudent.groupId] ?: "—",
                        attendedSessions = attendedSessions,
                        totalSessions = totalSessions,
                        isDesktop = isDesktop,
                        whatsappSent = whatsappSent,
                        onOpenQr = { viewModel.openQrDialog(featuredStudent) },
                        onSendWhatsApp = {
                            if (!whatsappSent) {
                                whatsappSentIds = whatsappSentIds + featuredStudent.id
                            }
                        },
                    )
                }

                // Directory Roster Grid below Featured Detail Card
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "قائمة الطلاب (${uiState.students.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "اضغط على أي طالب لعرض ملفه الكامل بالأعلى",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (isDesktop) {
                        uiState.students.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowItems.forEach { student ->
                                    StitchStudentListTile(
                                        student = student,
                                        groupName = groupNameById[student.groupId] ?: "—",
                                        selected = student.id == featuredStudent?.id,
                                        onSelect = { selectedStudentId = student.id },
                                        onOpenQr = { viewModel.openQrDialog(student) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        uiState.students.forEach { student ->
                            StitchStudentListTile(
                                student = student,
                                groupName = groupNameById[student.groupId] ?: "—",
                                selected = student.id == featuredStudent?.id,
                                onSelect = { selectedStudentId = student.id },
                                onOpenQr = { viewModel.openQrDialog(student) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    // Stitch QR Export Modal (`#qr-modal` / `#mob-qr-modal`)
    uiState.qrDialogStudent?.let { student ->
        StitchAdaptiveModal(
            title = stringResource(Res.string.modal_qr_title),
            subtitle = student.fullName,
            onDismiss = viewModel::dismissQrDialog,
            maxDesktopWidth = 480.dp,
        ) {
            StudentQrCard(
                studentName = student.fullName,
                grade = student.grade,
                groupName = groupNameById[student.groupId] ?: "—",
                scheduleSummary = null,
                monthlyFeeEgp = student.monthlyFeeEgp,
                qrCode = student.qrCode,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StitchFeaturedStudentDetailCard(
    student: StudentRecord,
    groupName: String,
    attendedSessions: Int,
    totalSessions: Int,
    isDesktop: Boolean,
    whatsappSent: Boolean,
    onOpenQr: () -> Unit,
    onSendWhatsApp: () -> Unit,
) {
    val (payBg, payFg) = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)
    val attendancePct = if (totalSessions > 0) (attendedSessions * 100) / totalSessions else 0
    val examScores = emptyList<Pair<String, String>>()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Stitch Result Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenQr),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_qr_badge),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp),
                            )
                        }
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            StitchNumericBadge(text = student.qrCode)
                            StitchGradePill(grade = student.grade)
                            StitchStatusPill(
                                label = student.paymentStatus.arabicLabel,
                                containerColor = payBg,
                                contentColor = payFg,
                            )
                        }
                        Text(
                            text = "$groupName • الاشتراك الشهري: ${student.monthlyFeeEgp} ج.م",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (isDesktop) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenQr,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Outlined.QrCode2, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(5.dp))
                            Text("تصدير QR", style = MaterialTheme.typography.labelMedium)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (whatsappSent) MoallemTheme.colors.surfaceContainer else MoallemTheme.colors.successContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !whatsappSent, onClick = onSendWhatsApp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_whatsapp_alert),
                                    contentDescription = null,
                                    tint = if (whatsappSent) MaterialTheme.colorScheme.onSurfaceVariant else MoallemTheme.colors.onSuccessContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(
                                        if (whatsappSent) Res.string.modal_absent_whatsapp_sent else Res.string.modal_absent_whatsapp_send,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (whatsappSent) MaterialTheme.colorScheme.onSurfaceVariant else MoallemTheme.colors.onSuccessContainer,
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Stitch Result Body: 3 Columns on Desktop / Stacked on Mobile
            val col1: @Composable (Modifier) -> Unit = { mod ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.surfaceContainerLow,
                    modifier = mod,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "بيانات الطالب والمجموعة",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        DetailKeyValueRow("هاتف الطالب", student.phone)
                        DetailKeyValueRow("هاتف ولي الأمر", student.parentPhone)
                        DetailKeyValueRow("المجموعة", groupName)
                        DetailKeyValueRow("كود الباركود", student.qrCode)
                    }
                }
            }

            val col2: @Composable (Modifier) -> Unit = { mod ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.surfaceContainerLow,
                    modifier = mod,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "إحصائيات الحضور",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "$attendancePct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MoallemTheme.colors.success,
                                )
                            }
                            Text(
                                text = if (totalSessions > 0) {
                                    "حضر $attendedSessions من $totalSessions حصة • غياب: ${totalSessions - attendedSessions} حصة"
                                } else {
                                    "لا توجد حصص مسجلة لهذا الطالب بعد"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "نسبة الالتزام بالحضور",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "$attendancePct%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(MoallemTheme.colors.surfaceContainer),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(attendancePct / 100f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                    }
                }
            }

            val col3: @Composable (Modifier) -> Unit = { mod ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.surfaceContainerLow,
                    modifier = mod,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "درجات الاختبارات",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (examScores.isEmpty()) {
                            Text(
                                text = "لا توجد اختبارات مسجلة لهذا الطالب بعد",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            examScores.forEach { (examName, score) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = examName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    StitchNumericBadge(
                                        text = score,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    col1(Modifier.weight(1f))
                    col2(Modifier.weight(1f))
                    col3(Modifier.weight(1f))
                }
            } else {
                col1(Modifier.fillMaxWidth())
                col2(Modifier.fillMaxWidth())
                col3(Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onOpenQr,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.QrCode2, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(5.dp))
                        Text("تصدير QR", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onSendWhatsApp,
                        enabled = !whatsappSent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = stringResource(
                                if (whatsappSent) Res.string.modal_absent_whatsapp_sent else Res.string.modal_absent_whatsapp_send,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailKeyValueRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StitchStudentListTile(
    student: StudentRecord,
    groupName: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onOpenQr: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (payBg, payFg) = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        } else {
            MoallemTheme.colors.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = groupName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenQr),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = "QR",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StitchGradePill(grade = student.grade)
                    StitchStatusPill(
                        label = student.paymentStatus.arabicLabel,
                        containerColor = payBg,
                        contentColor = payFg,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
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
