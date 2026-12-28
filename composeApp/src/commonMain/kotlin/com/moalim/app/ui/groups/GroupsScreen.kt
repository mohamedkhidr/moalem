package com.moalim.app.ui.groups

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.StudentsRepository
import com.moalim.app.domain.model.AttendanceStatus
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.domain.schedule.ScheduleFilterEngine
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedCompactCode
import com.moalim.app.ui.components.localizedLabel
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.schedule.ClassSessionCard
import com.moalim.app.ui.schedule.statusBadgeColors
import com.moalim.app.ui.students.paymentBadgeColors
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_all
import moalim.composeapp.generated.resources.action_reset
import moalim.composeapp.generated.resources.action_today
import moalim.composeapp.generated.resources.groups_add_button
import moalim.composeapp.generated.resources.groups_empty
import moalim.composeapp.generated.resources.schedule_drawer_session_detail
import moalim.composeapp.generated.resources.schedule_filter_content
import moalim.composeapp.generated.resources.schedule_filter_status
import moalim.composeapp.generated.resources.schedule_filter_type
import moalim.composeapp.generated.resources.schedule_filters_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Groups Screen matched 1:1 to Stitch `تفاصيل المجموعة` (`node_2237690974781302882` Desktop &
 * `node_2471626678803286545` Mobile):
 * - Header with Group Selector Dropdown + Grade filter chips + Grade Pill + Schedule subtitle
 *   + Primary `تسجيل الحضور` + `+ حصة استثنائية` + `+ مجموعة جديدة` + `تعديل` buttons
 * - 3 Stitch Group Summary KPI Cards (Students w/ Attendance %, Sessions This Month breakdown, Overdue Payments)
 * - 2-Column Main Workspace: Sidebar Filters (Content, Status, Type — 1:1 Home parity) +
 *   7-Column RTL Monthly Calendar showing ONLY the active group's sessions with Stitch nested cards
 * - Collapsible Trailing Session Detail Drawer (`تفاصيل الحصة`) with expand/collapse rail,
 *   Two-tab Names-Only Attendance (`حضر` / `غاب`), and Group Students Modal trigger.
 */
@Composable
fun GroupsScreen(
    onOpenGroup: (groupId: String) -> Unit,
    onAddGroup: (() -> Unit)? = null,
    onEditGroup: ((groupId: String) -> Unit)? = null,
    onOpenClass: ((classId: String) -> Unit)? = null,
    onStartAttendance: ((classId: String) -> Unit)? = null,
    onAddExceptionalClass: (() -> Unit)? = null,
    viewModel: GroupsViewModel = koinViewModel(),
    scheduleRepository: ScheduleRepository = koinInject(),
    studentsRepository: StudentsRepository = koinInject(),
    sessionRepository: SessionRepository = koinInject(),
    dateProvider: DateProvider = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val groupsSource by viewModel.groupsSource.collectAsStateWithLifecycle()
    val allSessions by scheduleRepository.sessions.collectAsStateWithLifecycle()
    val attendanceByClass by scheduleRepository.attendanceByClass.collectAsStateWithLifecycle()
    val allStudents by studentsRepository.students.collectAsStateWithLifecycle()
    val sessionState by sessionRepository.sessionState.collectAsStateWithLifecycle()
    val activeGrades = remember(sessionState.supportedGrades, groupsSource) {
        (sessionState.supportedGrades + groupsSource.map { it.grade }).sortedBy { it.ordinal }
    }

    LaunchedEffect(groupsSource) {
        viewModel.refresh()
    }

    val today = remember { dateProvider.today() }
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    val activeGroup: StudyGroup? = uiState.groups.firstOrNull { it.id == selectedGroupId }
        ?: uiState.groups.firstOrNull()

    var displayedMonthAnchor by remember { mutableStateOf(LocalDate(today.year, today.month, 1)) }
    var selectedDate by remember { mutableStateOf(today) }
    var selectedContentFilter by rememberSaveable { mutableStateOf<ClassContentType?>(null) }
    var selectedStatusFilter by rememberSaveable { mutableStateOf(ClassStatusFilter.ALL) }
    var selectedTypeFilter by rememberSaveable { mutableStateOf<ClassSessionType?>(null) }
    var isDrawerOpen by rememberSaveable { mutableStateOf(true) }
    var attendanceTabAttended by rememberSaveable { mutableStateOf(true) }
    var showGroupStudentsModal by rememberSaveable { mutableStateOf(false) }

    val hasActiveFilters = selectedContentFilter != null ||
        selectedStatusFilter != ClassStatusFilter.ALL ||
        selectedTypeFilter != null

    val monthCells = remember(displayedMonthAnchor) {
        CalendarCalculator.monthGridDays(displayedMonthAnchor.year, displayedMonthAnchor.month)
    }
    val monthHeaderLabel = remember(displayedMonthAnchor) {
        CalendarCalculator.formatArabicMonthYear(displayedMonthAnchor.year, displayedMonthAnchor.month)
    }

    val groupSessions = remember(allSessions, groupsSource, activeGroup?.id, monthCells) {
        if (activeGroup == null || monthCells.isEmpty()) {
            emptyList()
        } else {
            scheduleRepository.sessionsInRange(
                startDate = monthCells.first().date,
                endDate = monthCells.last().date,
            ).filter { it.groupId == activeGroup.id }
        }
    }
    val filteredGroupSessions = remember(
        groupSessions,
        selectedContentFilter,
        selectedStatusFilter,
        selectedTypeFilter,
    ) {
        ScheduleFilterEngine.filterSessions(
            sessions = groupSessions,
            gradeFilter = null,
            statusFilter = selectedStatusFilter,
            contentFilter = selectedContentFilter,
            typeFilter = selectedTypeFilter,
        )
    }
    val sessionsByDate = remember(filteredGroupSessions) {
        filteredGroupSessions.groupBy { it.date }
    }
    val selectedDaySessions = sessionsByDate[selectedDate].orEmpty()

    val groupStudents = remember(allStudents, activeGroup?.id) {
        if (activeGroup == null) emptyList() else allStudents.filter { it.groupId == activeGroup.id }
    }
    val overdueGroupStudents = groupStudents.filter { it.paymentStatus == PaymentStatus.OVERDUE }
    val overdueAmountEgp = overdueGroupStudents.sumOf { it.monthlyFeeEgp }

    val primarySessionForGroup = groupSessions.firstOrNull { it.status == ClassSessionStatus.LIVE }
        ?: groupSessions.firstOrNull { it.status == ClassSessionStatus.UPCOMING }
        ?: groupSessions.firstOrNull()

    val rosterSession = selectedDaySessions.firstOrNull() ?: primarySessionForGroup
    val rosterEntries = rosterSession?.let {
        attendanceByClass[it.id] ?: scheduleRepository.getAttendanceForClass(it.id)
    }.orEmpty()
    val attendedNames = rosterEntries.filter { it.status != AttendanceStatus.ABSENT }.map { it.studentName }
    val absentNames = rosterEntries.filter { it.status == AttendanceStatus.ABSENT }.map { it.studentName }
    val attendanceAvgPercent = if (rosterEntries.isNotEmpty()) {
        (attendedNames.size * 100) / rosterEntries.size
    } else {
        0
    }

    val completedCount = groupSessions.count { it.status == ClassSessionStatus.COMPLETED }
    val upcomingCount = groupSessions.count {
        it.status == ClassSessionStatus.UPCOMING || it.status == ClassSessionStatus.LIVE
    }
    val missedCount = groupSessions.count {
        it.status == ClassSessionStatus.MISSED || it.status == ClassSessionStatus.CANCELLED
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 960.dp

        if (activeGroup == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.groups_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (onAddGroup != null) {
                            Button(onClick = onAddGroup, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(stringResource(Res.string.groups_add_button))
                            }
                        }
                    }
                }
            }
        } else if (isDesktop) {
            // Stitch Desktop `تفاصيل المجموعة — سطح المكتب` (`node_2237690974781302882`)
            Row(modifier = Modifier.fillMaxSize()) {
                // Main Workspace Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Quick Grade Filter Strip + Group Selector Header + Action Buttons
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GradeQuickPill(
                                label = "${stringResource(Res.string.action_all)} (${uiState.totalGroupCount})",
                                selected = uiState.selectedGrade == null,
                                onClick = { viewModel.selectGrade(null) },
                            )
                            activeGrades.forEach { grade ->
                                GradeQuickPill(
                                    label = grade.localizedShortLabel(),
                                    selected = uiState.selectedGrade == grade,
                                    onClick = { viewModel.selectGrade(grade) },
                                )
                            }
                        }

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
                                    Box(modifier = Modifier.widthIn(min = 260.dp, max = 380.dp)) {
                                        MoallemDropdown(
                                            label = "",
                                            options = uiState.groups,
                                            selectedOption = activeGroup,
                                            optionLabel = { "${it.displayName} (${it.grade.arabicLabel})" },
                                            onOptionSelected = { selectedGroupId = it.id },
                                        )
                                    }
                                    StitchGradePill(grade = activeGroup.grade)
                                }
                                Text(
                                    text = "المواعيد الثابتة: ${activeGroup.scheduleSummary} • الاشتراك الشهري: ${activeGroup.monthlyFeeEgp} ج.م",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (onStartAttendance != null && primarySessionForGroup != null) {
                                    Button(
                                        onClick = { onStartAttendance(primarySessionForGroup.id) },
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Outlined.QrCodeScanner, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("تسجيل الحضور", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                                if (onAddExceptionalClass != null) {
                                    OutlinedButton(
                                        onClick = onAddExceptionalClass,
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("حصة استثنائية", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                if (onAddGroup != null) {
                                    OutlinedButton(
                                        onClick = onAddGroup,
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text(stringResource(Res.string.groups_add_button), style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                if (onEditGroup != null) {
                                    OutlinedButton(
                                        onClick = { onEditGroup(activeGroup.id) },
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text("تعديل", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }

                    // Stitch 3 Group Summary KPI Cards
                    val (gradeBg, gradeFg, _) = activeGroup.grade.containerColors()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        StitchGroupKpiCard(
                            title = "طلاب المجموعة",
                            value = "${maxOf(activeGroup.enrolledStudentCount, groupStudents.size)}",
                            pillText = "متوسط الحضور $attendanceAvgPercent%",
                            pillBg = MoallemTheme.colors.successContainer,
                            pillFg = MoallemTheme.colors.onSuccessContainer,
                            icon = Icons.Outlined.Groups,
                            iconBg = gradeBg,
                            iconFg = gradeFg,
                            isErrorStyle = false,
                            modifier = Modifier.weight(1f),
                        )
                        StitchGroupKpiCard(
                            title = "حصص هذا الشهر",
                            value = "${groupSessions.size}",
                            pillText = "$completedCount تمت • $upcomingCount قادمة • $missedCount فائتة",
                            pillBg = MoallemTheme.colors.surfaceContainerLow,
                            pillFg = MaterialTheme.colorScheme.onSurfaceVariant,
                            icon = Icons.Outlined.CalendarMonth,
                            iconBg = MaterialTheme.colorScheme.primaryContainer,
                            iconFg = MaterialTheme.colorScheme.onPrimaryContainer,
                            isErrorStyle = false,
                            modifier = Modifier.weight(1f),
                        )
                        StitchGroupKpiCard(
                            title = "متأخرين عن الدفع",
                            value = "${overdueGroupStudents.size}",
                            pillText = "$overdueAmountEgp ج.م مستحقة",
                            pillBg = MaterialTheme.colorScheme.errorContainer,
                            pillFg = MaterialTheme.colorScheme.onErrorContainer,
                            icon = Icons.Outlined.Payments,
                            iconBg = MoallemTheme.colors.warningContainer,
                            iconFg = MoallemTheme.colors.onWarningContainer,
                            isErrorStyle = overdueGroupStudents.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Group Calendar Section + Sidebar Filters (Matching Home Schedule 1:1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        StitchGroupSidebarFilters(
                            selectedContent = selectedContentFilter,
                            selectedStatus = selectedStatusFilter,
                            selectedType = selectedTypeFilter,
                            hasActiveFilters = hasActiveFilters,
                            onSelectContent = { selectedContentFilter = it },
                            onSelectStatus = { selectedStatusFilter = it },
                            onSelectType = { selectedTypeFilter = it },
                            onReset = {
                                selectedContentFilter = null
                                selectedStatusFilter = ClassStatusFilter.ALL
                                selectedTypeFilter = null
                            },
                            modifier = Modifier.width(236.dp),
                        )

                        GroupMonthlyCalendarGrid(
                            headerTitle = monthHeaderLabel,
                            cells = monthCells,
                            today = today,
                            selectedDate = selectedDate,
                            sessionsByDate = sessionsByDate,
                            isDesktop = true,
                            onPreviousMonth = {
                                displayedMonthAnchor = displayedMonthAnchor.minus(1, DateTimeUnit.MONTH)
                            },
                            onNextMonth = {
                                displayedMonthAnchor = displayedMonthAnchor.plus(1, DateTimeUnit.MONTH)
                            },
                            onJumpToToday = {
                                displayedMonthAnchor = LocalDate(today.year, today.month, 1)
                                selectedDate = today
                            },
                            onSelectDate = { date ->
                                selectedDate = date
                                isDrawerOpen = true
                            },
                            onSessionClick = { date, sessionId ->
                                selectedDate = date
                                if (onOpenClass != null) {
                                    onOpenClass(sessionId)
                                } else {
                                    isDrawerOpen = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Stitch Collapsible Left-Side Session Detail Drawer (`#group-detail-drawer`)
                if (isDrawerOpen) {
                    Surface(
                        color = MoallemTheme.colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(348.dp)
                            .fillMaxHeight(),
                    ) {
                        StitchGroupSessionDrawer(
                            group = activeGroup,
                            selectedDate = selectedDate,
                            today = today,
                            selectedDaySessions = selectedDaySessions,
                            allFilteredSessions = filteredGroupSessions,
                            attendedNames = attendedNames,
                            absentNames = absentNames,
                            attendanceTabAttended = attendanceTabAttended,
                            totalStudentsCount = maxOf(activeGroup.enrolledStudentCount, groupStudents.size),
                            onSelectAttendanceTab = { attendanceTabAttended = it },
                            onCollapse = { isDrawerOpen = false },
                            onOpenClass = { classId -> onOpenClass?.invoke(classId) },
                            onOpenStudentsList = { showGroupStudentsModal = true },
                            scrollable = true,
                        )
                    }
                } else {
                    Surface(
                        color = MoallemTheme.colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(52.dp)
                            .fillMaxHeight()
                            .clickable { isDrawerOpen = true },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.NavigateBefore,
                                        contentDescription = stringResource(Res.string.schedule_drawer_session_detail),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            StitchNumericBadge(text = "${selectedDaySessions.size}")
                        }
                    }
                }
            }
        } else {
            // Stitch Mobile `تفاصيل المجموعة — الجوال` (`node_2471626678803286545`)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GradeQuickPill(
                        label = "${stringResource(Res.string.action_all)} (${uiState.totalGroupCount})",
                        selected = uiState.selectedGrade == null,
                        onClick = { viewModel.selectGrade(null) },
                    )
                    activeGrades.forEach { grade ->
                        GradeQuickPill(
                            label = grade.localizedShortLabel(),
                            selected = uiState.selectedGrade == grade,
                            onClick = { viewModel.selectGrade(grade) },
                        )
                    }
                }

                MoallemDropdown(
                    label = "",
                    options = uiState.groups,
                    selectedOption = activeGroup,
                    optionLabel = { "${it.displayName} (${it.grade.arabicLabel})" },
                    onOptionSelected = { selectedGroupId = it.id },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (onStartAttendance != null && primarySessionForGroup != null) {
                        Button(
                            onClick = { onStartAttendance(primarySessionForGroup.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.QrCodeScanner, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("الحضور", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (onAddGroup != null) {
                        OutlinedButton(
                            onClick = onAddGroup,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(stringResource(Res.string.groups_add_button), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (onEditGroup != null) {
                        OutlinedButton(
                            onClick = { onEditGroup(activeGroup.id) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Compact Mobile KPIs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val (gradeBg, gradeFg, _) = activeGroup.grade.containerColors()
                    StitchGroupKpiCard(
                        title = "الطلاب",
                        value = "${maxOf(activeGroup.enrolledStudentCount, groupStudents.size)}",
                        pillText = "$attendanceAvgPercent%",
                        pillBg = MoallemTheme.colors.successContainer,
                        pillFg = MoallemTheme.colors.onSuccessContainer,
                        icon = Icons.Outlined.Groups,
                        iconBg = gradeBg,
                        iconFg = gradeFg,
                        isErrorStyle = false,
                        modifier = Modifier.weight(1f),
                    )
                    StitchGroupKpiCard(
                        title = "المتأخرين",
                        value = "${overdueGroupStudents.size}",
                        pillText = "$overdueAmountEgp ج.م",
                        pillBg = MaterialTheme.colorScheme.errorContainer,
                        pillFg = MaterialTheme.colorScheme.onErrorContainer,
                        icon = Icons.Outlined.Payments,
                        iconBg = MoallemTheme.colors.warningContainer,
                        iconFg = MoallemTheme.colors.onWarningContainer,
                        isErrorStyle = overdueGroupStudents.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                    )
                }

                StitchGroupSidebarFilters(
                    selectedContent = selectedContentFilter,
                    selectedStatus = selectedStatusFilter,
                    selectedType = selectedTypeFilter,
                    hasActiveFilters = hasActiveFilters,
                    onSelectContent = { selectedContentFilter = it },
                    onSelectStatus = { selectedStatusFilter = it },
                    onSelectType = { selectedTypeFilter = it },
                    onReset = {
                        selectedContentFilter = null
                        selectedStatusFilter = ClassStatusFilter.ALL
                        selectedTypeFilter = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                GroupMonthlyCalendarGrid(
                    headerTitle = monthHeaderLabel,
                    cells = monthCells,
                    today = today,
                    selectedDate = selectedDate,
                    sessionsByDate = sessionsByDate,
                    isDesktop = false,
                    onPreviousMonth = {
                        displayedMonthAnchor = displayedMonthAnchor.minus(1, DateTimeUnit.MONTH)
                    },
                    onNextMonth = {
                        displayedMonthAnchor = displayedMonthAnchor.plus(1, DateTimeUnit.MONTH)
                    },
                    onJumpToToday = {
                        displayedMonthAnchor = LocalDate(today.year, today.month, 1)
                        selectedDate = today
                    },
                    onSelectDate = { selectedDate = it },
                    onSessionClick = { date, sessionId ->
                        selectedDate = date
                        onOpenClass?.invoke(sessionId)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StitchGroupSessionDrawer(
                        group = activeGroup,
                        selectedDate = selectedDate,
                        today = today,
                        selectedDaySessions = selectedDaySessions,
                        allFilteredSessions = filteredGroupSessions,
                        attendedNames = attendedNames,
                        absentNames = absentNames,
                        attendanceTabAttended = attendanceTabAttended,
                        totalStudentsCount = maxOf(activeGroup.enrolledStudentCount, groupStudents.size),
                        onSelectAttendanceTab = { attendanceTabAttended = it },
                        onCollapse = null,
                        onOpenClass = { classId -> onOpenClass?.invoke(classId) },
                        onOpenStudentsList = { showGroupStudentsModal = true },
                    )
                }
            }
        }
    }

    // Group Students Modal (`قائمة طلاب المجموعة`)
    if (showGroupStudentsModal && activeGroup != null) {
        StitchAdaptiveModal(
            title = "طلاب ${activeGroup.displayName}",
            subtitle = "${activeGroup.grade.arabicLabel} • ${activeGroup.scheduleSummary}",
            onDismiss = { showGroupStudentsModal = false },
            maxDesktopWidth = 640.dp,
            headerBadge = {
                StitchNumericBadge(
                    text = "${groupStudents.size}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            },
        ) {
            if (groupStudents.isEmpty()) {
                Text(
                    text = "لا يوجد طلاب مسجلون في هذه المجموعة حاليًا.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                groupStudents.forEach { student ->
                    val (payBg, payFg) = paymentBadgeColors(student.paymentStatus, isDark = MoallemTheme.colors.isDark)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = student.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${student.phone} • ${student.qrCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            StitchStatusPill(
                                label = student.paymentStatus.arabicLabel,
                                containerColor = payBg,
                                contentColor = payFg,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StitchGroupKpiCard(
    title: String,
    value: String,
    pillText: String,
    pillBg: Color,
    pillFg: Color,
    icon: ImageVector,
    iconBg: Color,
    iconFg: Color,
    isErrorStyle: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (isErrorStyle) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isErrorStyle) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (isErrorStyle) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = pillBg,
                ) {
                    Text(
                        text = pillText,
                        style = MaterialTheme.typography.labelSmall,
                        color = pillFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StitchGroupSidebarFilters(
    selectedContent: ClassContentType?,
    selectedStatus: ClassStatusFilter,
    selectedType: ClassSessionType?,
    hasActiveFilters: Boolean,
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
                if (hasActiveFilters) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onReset)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Outlined.RestartAlt, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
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
                listOf(
                    null to allLabel,
                    ClassContentType.EXPLANATION to ClassContentType.EXPLANATION.localizedLabel(),
                    ClassContentType.EXAM to ClassContentType.EXAM.localizedLabel(),
                    ClassContentType.REVIEW to ClassContentType.REVIEW.localizedLabel(),
                ).chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pair.forEach { (value, label) ->
                            FilterChipTile(
                                label = label,
                                selected = selectedContent == value,
                                onClick = { onSelectContent(value) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val statusLabels = ClassStatusFilter.entries.associateWith { it.localizedLabel() }
            MoallemDropdown(
                label = stringResource(Res.string.schedule_filter_status),
                options = ClassStatusFilter.entries,
                selectedOption = selectedStatus,
                optionLabel = { statusLabels[it] ?: it.arabicLabel },
                onOptionSelected = onSelectStatus,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.schedule_filter_type),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val allLabel = stringResource(Res.string.action_all)
                listOf(
                    null to allLabel,
                    ClassSessionType.REGULAR to ClassSessionType.REGULAR.localizedLabel(),
                    ClassSessionType.EXCEPTIONAL to ClassSessionType.EXCEPTIONAL.localizedLabel(),
                    ClassSessionType.MAKEUP to ClassSessionType.MAKEUP.localizedLabel(),
                ).chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pair.forEach { (value, label) ->
                            FilterChipTile(
                                label = label,
                                selected = selectedType == value,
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
private fun GroupMonthlyCalendarGrid(
    headerTitle: String,
    cells: List<com.moalim.app.domain.schedule.CalendarDayCell>,
    today: LocalDate,
    selectedDate: LocalDate,
    sessionsByDate: Map<LocalDate, List<ClassSession>>,
    isDesktop: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onSessionClick: (LocalDate, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MoallemTheme.colors.isDark

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Stitch Month Navigation Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onPreviousMonth),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.NavigateBefore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onNextMonth),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.NavigateNext,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onJumpToToday),
                    ) {
                        Text(
                            text = stringResource(Res.string.action_today),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            // 7-Day Sat–Fri Header
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MoallemTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                ) {
                    CalendarCalculator.ARABIC_WEEKDAYS_SAT_TO_FRI.forEach { dayName ->
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Monthly Cells (Only This Group's Classes)
            cells.chunked(7).forEach { weekRow ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    weekRow.forEach { cell ->
                        val isSelected = cell.date == selectedDate
                        val isToday = cell.date == today
                        val daySessions = sessionsByDate[cell.date].orEmpty()

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                !cell.isInDisplayedMonth -> MoallemTheme.colors.surfaceContainerLow.copy(alpha = 0.6f)
                                else -> MoallemTheme.colors.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = if (isDesktop) 114.dp else 54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectDate(cell.date) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = if (isDesktop) 6.dp else 4.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalAlignment = if (isDesktop) Alignment.Start else Alignment.CenterHorizontally,
                            ) {
                                if (isToday && isDesktop) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                        Text(
                                            text = "${cell.date.day} ${stringResource(Res.string.action_today)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                } else {
                                    Text(
                                        text = cell.date.day.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isToday || isSelected -> MaterialTheme.colorScheme.primary
                                            cell.isInDisplayedMonth -> MaterialTheme.colorScheme.onSurface
                                            else -> MaterialTheme.colorScheme.outline
                                        },
                                    )
                                }

                                if (isDesktop && daySessions.isNotEmpty()) {
                                    daySessions.take(2).forEach { session ->
                                        val (stBg, stFg) = statusBadgeColors(session.status, isDark = isDark)
                                        val (_, _, gDot) = session.grade.containerColors()
                                        val gChip = session.grade.localizedCompactCode()
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = stBg,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSessionClick(cell.date, session.id) },
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(5.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(5.dp),
                                                    color = MoallemTheme.colors.surfaceContainerLowest.copy(alpha = 0.92f),
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(gDot))
                                                        Text(
                                                            text = "$gChip - ${session.startTimeLabel}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = session.topicNote ?: session.contentType.localizedLabel(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = stFg,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                } else if (daySessions.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        daySessions.take(3).forEach { session ->
                                            val (_, _, gDot) = session.grade.containerColors()
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(gDot))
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
}

@Composable
private fun StitchGroupSessionDrawer(
    group: StudyGroup,
    selectedDate: LocalDate,
    today: LocalDate,
    selectedDaySessions: List<ClassSession>,
    allFilteredSessions: List<ClassSession>,
    attendedNames: List<String>,
    absentNames: List<String>,
    attendanceTabAttended: Boolean,
    totalStudentsCount: Int,
    onSelectAttendanceTab: (Boolean) -> Unit,
    onCollapse: (() -> Unit)?,
    onOpenClass: (String) -> Unit,
    onOpenStudentsList: () -> Unit,
    scrollable: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.fillMaxHeight().verticalScroll(rememberScrollState()) else Modifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Drawer Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.schedule_drawer_session_detail),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StitchGradePill(grade = group.grade)
                if (onCollapse != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCollapse),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.NavigateNext,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = CalendarCalculator.formatFullArabicDate(selectedDate),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (selectedDate == today) "${group.displayName} • اليوم" else group.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Sessions for selected day (or group's upcoming/recent sessions if day empty)
        val shownSessions = selectedDaySessions.ifEmpty { allFilteredSessions.take(2) }
        if (shownSessions.isEmpty()) {
            Text(
                text = "لا توجد حصص مطابقة للتصفية الحالية لهذه المجموعة.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            if (selectedDaySessions.isEmpty()) {
                Text(
                    text = "لا توجد حصة في هذا اليوم — أقرب حصص المجموعة:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shownSessions.forEach { session ->
                    ClassSessionCard(
                        session = session,
                        onClick = { onOpenClass(session.id) },
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Stitch Two-Tab Names-Only Attendance (`حضر (X)` / `غاب (Y)`)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChipTile(
                    label = "حضر (${attendedNames.size})",
                    selected = attendanceTabAttended,
                    onClick = { onSelectAttendanceTab(true) },
                    modifier = Modifier.weight(1f),
                )
                FilterChipTile(
                    label = "غاب (${absentNames.size})",
                    selected = !attendanceTabAttended,
                    onClick = { onSelectAttendanceTab(false) },
                    modifier = Modifier.weight(1f),
                )
            }

            val namesToShow = if (attendanceTabAttended) attendedNames else absentNames
            if (namesToShow.isEmpty()) {
                Text(
                    text = if (attendanceTabAttended) "لم يتم تسجيل حضور بعد." else "لا يوجد غياب في هذه الحصة.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    namesToShow.take(6).forEach { name ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MoallemTheme.colors.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Footer CTA: قائمة طلاب المجموعة (N)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MoallemTheme.colors.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenStudentsList),
        ) {
            Text(
                text = "قائمة طلاب المجموعة ($totalStudentsCount)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 11.dp),
            )
        }
    }
}

@Composable
private fun GradeQuickPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun FilterChipTile(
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
