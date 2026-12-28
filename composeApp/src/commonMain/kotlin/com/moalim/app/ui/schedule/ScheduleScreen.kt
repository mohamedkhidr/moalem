package com.moalim.app.ui.schedule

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ViewSidebar
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionStatus
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.CalendarDayCell
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchGradePill
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchSegmentedTabs
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedCompactCode
import com.moalim.app.ui.components.localizedLabel
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.LocalDate
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_all
import moalim.composeapp.generated.resources.action_clear_filters
import moalim.composeapp.generated.resources.action_close
import moalim.composeapp.generated.resources.action_reset
import moalim.composeapp.generated.resources.action_today
import moalim.composeapp.generated.resources.grade_all
import moalim.composeapp.generated.resources.ic_day_off
import moalim.composeapp.generated.resources.ic_empty_calendar
import moalim.composeapp.generated.resources.schedule_create_class
import moalim.composeapp.generated.resources.schedule_create_exceptional
import moalim.composeapp.generated.resources.schedule_day_off_badge
import moalim.composeapp.generated.resources.schedule_day_off_empty
import moalim.composeapp.generated.resources.schedule_day_off_set
import moalim.composeapp.generated.resources.schedule_day_off_unset
import moalim.composeapp.generated.resources.schedule_drawer_back_to_list
import moalim.composeapp.generated.resources.schedule_drawer_day_list
import moalim.composeapp.generated.resources.schedule_drawer_open_full
import moalim.composeapp.generated.resources.schedule_drawer_reopen
import moalim.composeapp.generated.resources.schedule_drawer_session_detail
import moalim.composeapp.generated.resources.schedule_drawer_start_attendance
import moalim.composeapp.generated.resources.schedule_empty_day
import moalim.composeapp.generated.resources.schedule_empty_filtered
import moalim.composeapp.generated.resources.schedule_filter_all_groups
import moalim.composeapp.generated.resources.schedule_filter_content
import moalim.composeapp.generated.resources.schedule_filter_grade
import moalim.composeapp.generated.resources.schedule_filter_group
import moalim.composeapp.generated.resources.schedule_filter_status
import moalim.composeapp.generated.resources.schedule_filter_type
import moalim.composeapp.generated.resources.schedule_filters_title
import moalim.composeapp.generated.resources.schedule_status_completed
import moalim.composeapp.generated.resources.schedule_status_live
import moalim.composeapp.generated.resources.schedule_status_missed
import moalim.composeapp.generated.resources.schedule_status_upcoming
import moalim.composeapp.generated.resources.schedule_title_daily
import moalim.composeapp.generated.resources.schedule_title_monthly
import moalim.composeapp.generated.resources.schedule_title_weekly
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/**
 * Main Schedule Dashboard matched 1:1 to Stitch (`node_11184677409735693312` Desktop &
 * `node_17662694448777027267` Mobile):
 * - 3-mode view switcher (`شهري` default / `أسبوعي` / `يومي`)
 * - 5-axis filter sidebar/panel (Grade, cascading Group, Content, Status, Type)
 * - Monthly Sat–Fri grid with Day-Off badge, Weekly multi-column cards grid, Daily strip
 * - Collapsible Desktop trailing drawer (Day Class List ↔ Inline Session Preview + Day-Off toggle)
 * - Mobile quick session detail Bottom Sheet (`#mobile-bottom-sheet`)
 */
@Composable
fun ScheduleScreen(
    onClassClick: (classId: String) -> Unit,
    onStartAttendance: ((classId: String) -> Unit)? = null,
    onAddExceptionalClass: (() -> Unit)? = null,
    viewModel: ScheduleViewModel = koinViewModel(),
    sessionRepository: SessionRepository = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionsSource by viewModel.sessionsSource.collectAsStateWithLifecycle()
    val dayOffSource by viewModel.dayOffSource.collectAsStateWithLifecycle()
    val groupsSource = viewModel.groupsSource?.collectAsStateWithLifecycle()?.value
    val sessionState by sessionRepository.sessionState.collectAsStateWithLifecycle()
    val activeGrades = remember(sessionState.supportedGrades, groupsSource) {
        (sessionState.supportedGrades + groupsSource.orEmpty().map { it.grade }).sortedBy { it.ordinal }
    }

    LaunchedEffect(sessionsSource, dayOffSource, groupsSource) {
        viewModel.refresh()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 900.dp
        var mobilePreviewSessionId by rememberSaveable { mutableStateOf<String?>(null) }

        if (isDesktop) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Main Workspace Column (Header + 5-Axis Filter Sidebar + Calendar)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Header & Primary Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = when (uiState.calendarMode) {
                                    CalendarViewMode.MONTHLY -> stringResource(Res.string.schedule_title_monthly)
                                    CalendarViewMode.WEEKLY -> stringResource(Res.string.schedule_title_weekly)
                                    CalendarViewMode.DAILY -> stringResource(Res.string.schedule_title_daily)
                                },
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = uiState.todaySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StitchSegmentedTabs(
                                options = CalendarViewMode.entries,
                                selected = uiState.calendarMode,
                                label = { it.localizedLabel() },
                                onSelect = viewModel::setCalendarMode,
                            )

                            if (!uiState.isDrawerOpen) {
                                OutlinedButton(
                                    onClick = { viewModel.setDrawerOpen(true) },
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ViewSidebar,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(Res.string.schedule_drawer_reopen),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }

                            if (onAddExceptionalClass != null) {
                                Button(
                                    onClick = onAddExceptionalClass,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = stringResource(Res.string.schedule_create_class),
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                        }
                    }

                    // 5-Axis Filter Sidebar + Calendar Centerpiece
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DesktopFiveAxisFilterSidebar(
                            uiState = uiState,
                            activeGrades = activeGrades,
                            onSelectGrade = viewModel::selectGradeFilter,
                            onSelectGroup = viewModel::selectGroupFilter,
                            onSelectContent = viewModel::selectContentFilter,
                            onSelectStatus = viewModel::selectStatusFilter,
                            onSelectType = viewModel::selectTypeFilter,
                            onReset = viewModel::clearFilters,
                            modifier = Modifier
                                .width(248.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            when (uiState.calendarMode) {
                                CalendarViewMode.MONTHLY -> MonthlyCalendarCard(
                                    uiState = uiState,
                                    isDesktop = true,
                                    onPreviousPeriod = viewModel::navigatePreviousPeriod,
                                    onNextPeriod = viewModel::navigateNextPeriod,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onSelectDate = viewModel::selectDate,
                                    onSessionClick = { date, sessionId ->
                                        viewModel.selectDate(date)
                                        viewModel.openSessionPreview(sessionId)
                                    },
                                )

                                CalendarViewMode.WEEKLY -> DesktopWeeklyColumnsCard(
                                    uiState = uiState,
                                    onPreviousPeriod = viewModel::navigatePreviousPeriod,
                                    onNextPeriod = viewModel::navigateNextPeriod,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onSelectDate = viewModel::selectDate,
                                    onPreviewSession = viewModel::openSessionPreview,
                                )

                                CalendarViewMode.DAILY -> DailyScheduleCenterpiece(
                                    uiState = uiState,
                                    onPreviousPeriod = viewModel::navigatePreviousPeriod,
                                    onNextPeriod = viewModel::navigateNextPeriod,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onSelectDate = viewModel::selectDate,
                                    onSessionClick = viewModel::openSessionPreview,
                                    onClearFilters = viewModel::clearFilters,
                                )
                            }
                        }
                    }
                }

                // Collapsible Trailing Detail Drawer (Stitch #detail-drawer, 328dp expanded / 48dp collapsed rail)
                if (uiState.isDrawerOpen) {
                    Surface(
                        color = MoallemTheme.colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(328.dp)
                            .fillMaxHeight(),
                    ) {
                        DesktopCollapsibleDetailDrawer(
                            uiState = uiState,
                            onCollapseDrawer = { viewModel.setDrawerOpen(false) },
                            onToggleDayOff = viewModel::toggleSelectedDayOff,
                            onPreviewSession = viewModel::openSessionPreview,
                            onBackToDayList = { viewModel.openSessionPreview(null) },
                            onOpenFullClass = onClassClick,
                            onStartAttendance = onStartAttendance ?: onClassClick,
                            onClearFilters = viewModel::clearFilters,
                        )
                    }
                } else {
                    Surface(
                        color = MoallemTheme.colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(52.dp)
                            .fillMaxHeight()
                            .clickable { viewModel.setDrawerOpen(true) },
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
                                        contentDescription = stringResource(Res.string.schedule_drawer_reopen),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            StitchNumericBadge(
                                text = "${uiState.selectedDaySessions.size}",
                                containerColor = MoallemTheme.colors.surfaceContainerLow,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        } else {
            // Stitch Mobile Layout (`node_17662694448777027267`)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // View Switcher (شهري / أسبوعي / يومي) + Grade Legend (1ث / 2ث / 3ث)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StitchSegmentedTabs(
                        options = CalendarViewMode.entries,
                        selected = uiState.calendarMode,
                        label = { it.localizedLabel() },
                        onSelect = viewModel::setCalendarMode,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        activeGrades.take(4).forEach { grade ->
                            GradeLegendDot(grade.localizedCompactCode(), grade.containerColors().third)
                        }
                    }
                }

                if (onAddExceptionalClass != null) {
                    Button(
                        onClick = onAddExceptionalClass,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(Res.string.schedule_create_exceptional),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                MobileFiveAxisFilterCard(
                    uiState = uiState,
                    activeGrades = activeGrades,
                    onSelectGrade = viewModel::selectGradeFilter,
                    onSelectGroup = viewModel::selectGroupFilter,
                    onSelectContent = viewModel::selectContentFilter,
                    onSelectStatus = viewModel::selectStatusFilter,
                    onSelectType = viewModel::selectTypeFilter,
                    onReset = viewModel::clearFilters,
                )

                when (uiState.calendarMode) {
                    CalendarViewMode.MONTHLY -> MonthlyCalendarCard(
                        uiState = uiState,
                        isDesktop = false,
                        onPreviousPeriod = viewModel::navigatePreviousPeriod,
                        onNextPeriod = viewModel::navigateNextPeriod,
                        onJumpToToday = viewModel::jumpToToday,
                        onSelectDate = viewModel::selectDate,
                        onSessionClick = { date, sessionId ->
                            viewModel.selectDate(date)
                            mobilePreviewSessionId = sessionId
                        },
                    )

                    CalendarViewMode.WEEKLY -> MobileWeeklyStripCard(
                        uiState = uiState,
                        onPreviousPeriod = viewModel::navigatePreviousPeriod,
                        onNextPeriod = viewModel::navigateNextPeriod,
                        onJumpToToday = viewModel::jumpToToday,
                        onSelectDate = viewModel::selectDate,
                    )

                    CalendarViewMode.DAILY -> MobileWeeklyStripCard(
                        uiState = uiState,
                        onPreviousPeriod = viewModel::navigatePreviousPeriod,
                        onNextPeriod = viewModel::navigateNextPeriod,
                        onJumpToToday = viewModel::jumpToToday,
                        onSelectDate = viewModel::selectDate,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SelectedDayClassListSection(
                        uiState = uiState,
                        onToggleDayOff = viewModel::toggleSelectedDayOff,
                        onClassClick = { sessionId -> mobilePreviewSessionId = sessionId },
                        onClearFilters = viewModel::clearFilters,
                        scrollable = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Stitch Mobile Quick Session Detail Bottom Sheet (`#mobile-bottom-sheet`)
            val previewSession = mobilePreviewSessionId?.let { id ->
                uiState.selectedDaySessions.firstOrNull { it.id == id }
                    ?: uiState.sessionsByDate.values.flatten().firstOrNull { it.id == id }
            }
            if (previewSession != null) {
                StitchAdaptiveModal(
                    title = stringResource(Res.string.schedule_drawer_session_detail),
                    subtitle = CalendarCalculator.formatFullArabicDate(previewSession.date),
                    onDismiss = { mobilePreviewSessionId = null },
                ) {
                    SessionQuickDetailBody(
                        session = previewSession,
                        onOpenFullClass = {
                            val id = previewSession.id
                            mobilePreviewSessionId = null
                            onClassClick(id)
                        },
                        onStartAttendance = {
                            val id = previewSession.id
                            mobilePreviewSessionId = null
                            (onStartAttendance ?: onClassClick)(id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopFiveAxisFilterSidebar(
    uiState: ScheduleUiState,
    activeGrades: List<SecondaryGrade>,
    onSelectGrade: (SecondaryGrade?) -> Unit,
    onSelectGroup: (String?) -> Unit,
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

                if (uiState.hasActiveFilters) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onReset)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(Res.string.action_reset),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 1. Grade Filter
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = stringResource(Res.string.schedule_filter_grade),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SidebarGradeOption(
                    label = stringResource(Res.string.grade_all),
                    dotColor = null,
                    selected = uiState.selectedGrade == null,
                    onClick = { onSelectGrade(null) },
                )
                activeGrades.forEach { grade ->
                    val (_, _, dot) = grade.containerColors()
                    SidebarGradeOption(
                        label = grade.localizedShortLabel(),
                        dotColor = dot,
                        selected = uiState.selectedGrade == grade,
                        onClick = { onSelectGrade(grade) },
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 2. Cascading Group Dropdown
            val allGroupsLabel = stringResource(Res.string.schedule_filter_all_groups)
            val groupOptions: List<ScheduleGroupFilterOption?> = listOf(null) + uiState.availableGroupsForFilter
            val selectedGroupOption = uiState.availableGroupsForFilter.firstOrNull { it.id == uiState.selectedGroupId }
            MoallemDropdown(
                label = stringResource(Res.string.schedule_filter_group),
                options = groupOptions,
                selectedOption = selectedGroupOption,
                optionLabel = { option -> option?.label ?: allGroupsLabel },
                onOptionSelected = { option -> onSelectGroup(option?.id) },
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Content Filter (2x2 Grid: الكل / شرح / امتحان / مراجعة)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.schedule_filter_content),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val allLabel = stringResource(Res.string.action_all)
                val contentPairs = listOf(
                    null to allLabel,
                    ClassContentType.EXPLANATION to ClassContentType.EXPLANATION.localizedLabel(),
                    ClassContentType.EXAM to ClassContentType.EXAM.localizedLabel(),
                    ClassContentType.REVIEW to ClassContentType.REVIEW.localizedLabel(),
                )
                contentPairs.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowItems.forEach { (contentType, label) ->
                            FilterMiniChip(
                                label = label,
                                selected = uiState.selectedContentFilter == contentType,
                                onClick = { onSelectContent(contentType) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 4. Status Dropdown
            val statusLabels = mapOf(
                ClassStatusFilter.ALL to ClassStatusFilter.ALL.localizedLabel(),
                ClassStatusFilter.UPCOMING to ClassStatusFilter.UPCOMING.localizedLabel(),
                ClassStatusFilter.COMPLETED to ClassStatusFilter.COMPLETED.localizedLabel(),
                ClassStatusFilter.MISSED_OR_CANCELLED to ClassStatusFilter.MISSED_OR_CANCELLED.localizedLabel(),
            )
            MoallemDropdown(
                label = stringResource(Res.string.schedule_filter_status),
                options = ClassStatusFilter.entries,
                selectedOption = uiState.selectedStatusFilter,
                optionLabel = { statusLabels[it] ?: it.arabicLabel },
                onOptionSelected = onSelectStatus,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 5. Type Filter (2x2 Grid: الكل / أساسية / استثنائية / تعويضية)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(Res.string.schedule_filter_type),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val allLabel = stringResource(Res.string.action_all)
                val typePairs = listOf(
                    null to allLabel,
                    ClassSessionType.REGULAR to ClassSessionType.REGULAR.localizedLabel(),
                    ClassSessionType.EXCEPTIONAL to ClassSessionType.EXCEPTIONAL.localizedLabel(),
                    ClassSessionType.MAKEUP to ClassSessionType.MAKEUP.localizedLabel(),
                )
                typePairs.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowItems.forEach { (sessionType, label) ->
                            FilterMiniChip(
                                label = label,
                                selected = uiState.selectedTypeFilter == sessionType,
                                onClick = { onSelectType(sessionType) },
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
private fun MobileFiveAxisFilterCard(
    uiState: ScheduleUiState,
    activeGrades: List<SecondaryGrade>,
    onSelectGrade: (SecondaryGrade?) -> Unit,
    onSelectGroup: (String?) -> Unit,
    onSelectContent: (ClassContentType?) -> Unit,
    onSelectStatus: (ClassStatusFilter) -> Unit,
    onSelectType: (ClassSessionType?) -> Unit,
    onReset: () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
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
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (uiState.hasActiveFilters) {
                        StitchNumericBadge(
                            text = "•",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                if (uiState.hasActiveFilters) {
                    Text(
                        text = stringResource(Res.string.action_reset),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onReset)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            // Always-visible quick grade pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterMiniChip(
                    label = stringResource(Res.string.grade_all),
                    selected = uiState.selectedGrade == null,
                    onClick = { onSelectGrade(null) },
                )
                activeGrades.forEach { grade ->
                    FilterMiniChip(
                        label = grade.localizedShortLabel(),
                        selected = uiState.selectedGrade == grade,
                        onClick = { onSelectGrade(grade) },
                    )
                }
            }

            if (expanded) {
                val allGroupsLabel = stringResource(Res.string.schedule_filter_all_groups)
                MoallemDropdown(
                    label = stringResource(Res.string.schedule_filter_group),
                    options = listOf<ScheduleGroupFilterOption?>(null) + uiState.availableGroupsForFilter,
                    selectedOption = uiState.availableGroupsForFilter.firstOrNull { it.id == uiState.selectedGroupId },
                    optionLabel = { it?.label ?: allGroupsLabel },
                    onOptionSelected = { onSelectGroup(it?.id) },
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterMiniChip(
                        label = stringResource(Res.string.action_all),
                        selected = uiState.selectedContentFilter == null,
                        onClick = { onSelectContent(null) },
                    )
                    ClassContentType.entries.forEach { content ->
                        FilterMiniChip(
                            label = content.localizedLabel(),
                            selected = uiState.selectedContentFilter == content,
                            onClick = { onSelectContent(content) },
                        )
                    }
                }

                val statusLabels = ClassStatusFilter.entries.associateWith { it.localizedLabel() }
                MoallemDropdown(
                    label = stringResource(Res.string.schedule_filter_status),
                    options = ClassStatusFilter.entries,
                    selectedOption = uiState.selectedStatusFilter,
                    optionLabel = { statusLabels[it] ?: it.arabicLabel },
                    onOptionSelected = onSelectStatus,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterMiniChip(
                        label = stringResource(Res.string.action_all),
                        selected = uiState.selectedTypeFilter == null,
                        onClick = { onSelectType(null) },
                    )
                    ClassSessionType.entries.forEach { sessionType ->
                        FilterMiniChip(
                            label = sessionType.localizedLabel(),
                            selected = uiState.selectedTypeFilter == sessionType,
                            onClick = { onSelectType(sessionType) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarGradeOption(
    label: String,
    dotColor: Color?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun FilterMiniChip(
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
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun PeriodNavigationBar(
    title: String,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onJumpToToday: () -> Unit,
    showStatusLegend: Boolean = false,
    showFormatHint: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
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
                        .clickable(onClick = onPreviousPeriod),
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
                    text = title,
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
                        .clickable(onClick = onNextPeriod),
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

            if (showFormatHint) {
                Text(
                    text = "تنسيق الحصة: المرحلة - الساعة • عنوان الدرس أسفلها",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (showStatusLegend) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GradeLegendDot(stringResource(Res.string.schedule_status_live), MoallemTheme.colors.success)
                GradeLegendDot(stringResource(Res.string.schedule_status_upcoming), MaterialTheme.colorScheme.primary)
                GradeLegendDot(stringResource(Res.string.schedule_status_completed), MaterialTheme.colorScheme.outline)
                GradeLegendDot(stringResource(Res.string.schedule_status_missed), MoallemTheme.colors.warning)
            }
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    uiState: ScheduleUiState,
    isDesktop: Boolean,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onSessionClick: (LocalDate, String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PeriodNavigationBar(
                title = uiState.headerTitle,
                onPreviousPeriod = onPreviousPeriod,
                onNextPeriod = onNextPeriod,
                onJumpToToday = onJumpToToday,
                showStatusLegend = true,
                showFormatHint = isDesktop,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MoallemTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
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

            uiState.visibleDays.chunked(7).forEach { weekRow ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    weekRow.forEach { cell ->
                        CalendarDayCellTile(
                            cell = cell,
                            isSelected = cell.date == uiState.selectedDate,
                            isToday = cell.date == uiState.today,
                            isDayOff = cell.date in uiState.dayOffDates,
                            isDesktop = isDesktop,
                            indicators = uiState.indicatorsByDate[cell.date].orEmpty(),
                            sessions = uiState.sessionsByDate[cell.date].orEmpty(),
                            onClick = { onSelectDate(cell.date) },
                            onSessionClick = { sessionId -> onSessionClick(cell.date, sessionId) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopWeeklyColumnsCard(
    uiState: ScheduleUiState,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onPreviewSession: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PeriodNavigationBar(
                title = uiState.headerTitle,
                onPreviousPeriod = onPreviousPeriod,
                onNextPeriod = onNextPeriod,
                onJumpToToday = onJumpToToday,
                showStatusLegend = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.visibleDays.forEachIndexed { idx, cell ->
                    val isToday = cell.date == uiState.today
                    val isSelected = cell.date == uiState.selectedDate
                    val isDayOff = cell.date in uiState.dayOffDates
                    val daySessions = uiState.sessionsByDate[cell.date].orEmpty()

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            isDayOff -> MoallemTheme.colors.warningContainer.copy(alpha = 0.2f)
                            else -> MoallemTheme.colors.surfaceContainerLow.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            width = if (isSelected || isToday) 1.5.dp else 1.dp,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDate(cell.date) },
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = CalendarCalculator.ARABIC_WEEKDAYS_SAT_TO_FRI.getOrElse(idx) { "" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
                                ) {
                                    Text(
                                        text = cell.date.day.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isToday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            if (isDayOff) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MoallemTheme.colors.warningContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.schedule_day_off_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MoallemTheme.colors.onWarningContainer,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    )
                                }
                            } else if (daySessions.isEmpty()) {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                )
                            } else {
                                daySessions.forEach { session ->
                                    val (container, content, dot) = session.grade.containerColors()
                                    val isLive = session.status == ClassSessionStatus.LIVE
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = container,
                                        border = if (isLive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onSelectDate(cell.date)
                                                onPreviewSession(session.id)
                                            },
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(7.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isLive) MoallemTheme.colors.success else dot),
                                                )
                                                Text(
                                                    text = session.startTimeLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = content,
                                                    maxLines = 1,
                                                )
                                            }
                                            Text(
                                                text = session.groupName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = content,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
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
}

@Composable
private fun DailyScheduleCenterpiece(
    uiState: ScheduleUiState,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onSessionClick: (String) -> Unit,
    onClearFilters: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PeriodNavigationBar(
                title = uiState.headerTitle,
                onPreviousPeriod = onPreviousPeriod,
                onNextPeriod = onNextPeriod,
                onJumpToToday = onJumpToToday,
            )

            // Horizontal Saturday–Friday Day Selector Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.visibleDays.forEachIndexed { idx, cell ->
                    val isSelected = cell.date == uiState.selectedDate
                    val isToday = cell.date == uiState.today
                    val count = uiState.sessionsByDate[cell.date].orEmpty().size
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MoallemTheme.colors.surfaceContainerLow,
                        border = if (isToday && !isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDate(cell.date) },
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = CalendarCalculator.ARABIC_WEEKDAYS_SAT_TO_FRI.getOrElse(idx) { "" },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            Text(
                                text = cell.date.day.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (uiState.isSelectedDayOff) {
                DayOffBanner()
            } else if (uiState.selectedDaySessions.isEmpty()) {
                EmptyScheduleState(
                    hasActiveFilters = uiState.hasActiveFilters,
                    onClearFilters = onClearFilters,
                )
            } else {
                uiState.selectedDaySessions.forEach { session ->
                    ClassSessionCard(
                        session = session,
                        onClick = { onSessionClick(session.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileWeeklyStripCard(
    uiState: ScheduleUiState,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PeriodNavigationBar(
                title = uiState.headerTitle,
                onPreviousPeriod = onPreviousPeriod,
                onNextPeriod = onNextPeriod,
                onJumpToToday = onJumpToToday,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.visibleDays.forEachIndexed { idx, cell ->
                    val isSelected = cell.date == uiState.selectedDate
                    val isToday = cell.date == uiState.today
                    val isDayOff = cell.date in uiState.dayOffDates
                    val indicators = uiState.indicatorsByDate[cell.date].orEmpty()

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MoallemTheme.colors.surfaceContainerLow,
                        border = if (isToday && !isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .width(66.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDate(cell.date) },
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = CalendarCalculator.ARABIC_WEEKDAYS_SAT_TO_FRI.getOrElse(idx) { "" },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            Text(
                                text = cell.date.day.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                            if (isDayOff) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_day_off),
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MoallemTheme.colors.warning,
                                    modifier = Modifier.size(12.dp),
                                )
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    indicators.take(3).forEach { grade ->
                                        val (_, _, dot) = grade.containerColors()
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else dot),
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
private fun CalendarDayCellTile(
    cell: CalendarDayCell,
    isSelected: Boolean,
    isToday: Boolean,
    isDayOff: Boolean,
    isDesktop: Boolean,
    indicators: List<SecondaryGrade>,
    sessions: List<ClassSession>,
    onClick: () -> Unit,
    onSessionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MoallemTheme.colors.isDark
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        isDayOff -> MoallemTheme.colors.surfaceContainer.copy(alpha = 0.6f)
        !cell.isInDisplayedMonth -> MoallemTheme.colors.surfaceContainerLow.copy(alpha = 0.6f)
        else -> MoallemTheme.colors.surfaceContainerLowest
    }
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        modifier = modifier
            .heightIn(min = if (isDesktop) 128.dp else 58.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isDesktop) 7.dp else 4.dp, vertical = if (isDesktop) 7.dp else 5.dp),
            verticalArrangement = Arrangement.spacedBy(if (isDesktop) 6.dp else 4.dp),
            horizontalAlignment = if (isDesktop) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isDesktop) Arrangement.SpaceBetween else Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isToday && isDesktop) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = cell.date.day.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Text(
                                text = stringResource(Res.string.action_today),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                } else {
                    Text(
                        text = cell.date.day.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isToday -> MaterialTheme.colorScheme.primary
                            cell.isInDisplayedMonth -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.outline
                        },
                    )
                }

                if (isDayOff && isDesktop) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MoallemTheme.colors.surfaceContainer,
                    ) {
                        Text(
                            text = "إجازة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            if (isDayOff) {
                if (!isDesktop) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_day_off),
                        contentDescription = stringResource(Res.string.schedule_day_off_badge),
                        tint = MoallemTheme.colors.warning,
                        modifier = Modifier.size(12.dp),
                    )
                }
            } else if (isDesktop && sessions.isNotEmpty()) {
                // Stitch Exact Nested Calendar Class Cards:
                // Status-tinted outer card -> Inner white chip (grade dot + "1ث - 02:00 م") + lesson title underneath
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    sessions.take(2).forEach { session ->
                        val (statusBg, statusFg) = statusBadgeColors(session.status, isDark = isDark)
                        val (_, _, gradeDot) = session.grade.containerColors()
                        val gradeChip = session.grade.localizedCompactCode()
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSessionClick(session.id) },
                        ) {
                            Column(
                                modifier = Modifier.padding(5.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = MoallemTheme.colors.surfaceContainerLowest.copy(alpha = 0.92f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(gradeDot),
                                        )
                                        Text(
                                            text = "$gradeChip - ${session.startTimeLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Text(
                                    text = session.topicNote ?: session.groupName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (sessions.size > 2) {
                        Text(
                            text = "+${sessions.size - 2}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    indicators.take(3).forEach { grade ->
                        val (_, _, dot) = grade.containerColors()
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(dot),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopCollapsibleDetailDrawer(
    uiState: ScheduleUiState,
    onCollapseDrawer: () -> Unit,
    onToggleDayOff: () -> Unit,
    onPreviewSession: (String) -> Unit,
    onBackToDayList: () -> Unit,
    onOpenFullClass: (String) -> Unit,
    onStartAttendance: (String) -> Unit,
    onClearFilters: () -> Unit,
) {
    val previewSession = uiState.previewSession

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Drawer Header with Expand/Collapse Toggle Icon (replaces Close X)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (previewSession != null) {
                    stringResource(Res.string.schedule_drawer_session_detail)
                } else {
                    stringResource(Res.string.schedule_drawer_day_list)
                },
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MoallemTheme.colors.surfaceContainerLow,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCollapseDrawer),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.NavigateNext,
                        contentDescription = stringResource(Res.string.action_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (previewSession != null) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedButton(
                    onClick = onBackToDayList,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(Res.string.schedule_drawer_back_to_list),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                SessionQuickDetailBody(
                    session = previewSession,
                    onOpenFullClass = { onOpenFullClass(previewSession.id) },
                    onStartAttendance = { onStartAttendance(previewSession.id) },
                )
            }
        } else {
            SelectedDayClassListSection(
                uiState = uiState,
                onToggleDayOff = onToggleDayOff,
                onClassClick = onPreviewSession,
                onClearFilters = onClearFilters,
                scrollable = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SessionQuickDetailBody(
    session: ClassSession,
    onOpenFullClass: () -> Unit,
    onStartAttendance: () -> Unit,
) {
    val statusColors = statusBadgeColors(session.status, isDark = MoallemTheme.colors.isDark)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StitchGradePill(grade = session.grade)
            StitchStatusPill(
                label = session.contentType.localizedLabel(),
                containerColor = MoallemTheme.colors.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StitchStatusPill(
                label = session.status.localizedLabel(),
                containerColor = statusColors.first,
                contentColor = statusColors.second,
                dotColor = if (session.status == ClassSessionStatus.LIVE) MoallemTheme.colors.success else null,
            )
        }

        Text(
            text = session.groupName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MoallemTheme.colors.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "${CalendarCalculator.formatFullArabicDate(session.date)} • ${session.timeRangeLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                val note = session.cancellationReason ?: session.topicNote
                if (!note.isNullOrBlank()) {
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (session.cancellationReason != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }

        if (session.status == ClassSessionStatus.UPCOMING || session.status == ClassSessionStatus.LIVE) {
            Button(
                onClick = onStartAttendance,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = stringResource(Res.string.schedule_drawer_start_attendance),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }

        OutlinedButton(
            onClick = onOpenFullClass,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = stringResource(Res.string.schedule_drawer_open_full),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun SelectedDayClassListSection(
    uiState: ScheduleUiState,
    onToggleDayOff: () -> Unit,
    onClassClick: (String) -> Unit,
    onClearFilters: () -> Unit,
    scrollable: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = uiState.selectedDateLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (uiState.isSelectedDayOff) {
                    StitchStatusPill(
                        label = stringResource(Res.string.schedule_day_off_badge),
                        containerColor = MoallemTheme.colors.warningContainer,
                        contentColor = MoallemTheme.colors.onWarningContainer,
                    )
                }
            }

            StitchNumericBadge(
                text = "${uiState.selectedDaySessions.size} حصص",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        // Toggle Day Off Button (Stitch #drawer-toggle-off-btn)
        OutlinedButton(
            onClick = onToggleDayOff,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_day_off),
                contentDescription = null,
                tint = if (uiState.isSelectedDayOff) MoallemTheme.colors.warning else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = if (uiState.isSelectedDayOff) {
                    stringResource(Res.string.schedule_day_off_unset)
                } else {
                    stringResource(Res.string.schedule_day_off_set)
                },
                style = MaterialTheme.typography.labelMedium,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        val listContent: @Composable () -> Unit = {
            if (uiState.isSelectedDayOff) {
                DayOffBanner()
            } else if (uiState.selectedDaySessions.isEmpty()) {
                EmptyScheduleState(
                    hasActiveFilters = uiState.hasActiveFilters,
                    onClearFilters = onClearFilters,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.selectedDaySessions.forEach { session ->
                        ClassSessionCard(
                            session = session,
                            onClick = { onClassClick(session.id) },
                        )
                    }
                }
            }
        }

        if (scrollable) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                listContent()
            }
        } else {
            listContent()
        }
    }
}

@Composable
private fun DayOffBanner() {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MoallemTheme.colors.warningContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MoallemTheme.colors.warning.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_day_off),
                contentDescription = null,
                tint = MoallemTheme.colors.onWarningContainer,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = stringResource(Res.string.schedule_day_off_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MoallemTheme.colors.onWarningContainer,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EmptyScheduleState(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_empty_calendar),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(44.dp),
        )
        Text(
            text = if (hasActiveFilters) {
                stringResource(Res.string.schedule_empty_filtered)
            } else {
                stringResource(Res.string.schedule_empty_day)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (hasActiveFilters) {
            OutlinedButton(
                onClick = onClearFilters,
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.action_clear_filters),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun GradeLegendDot(
    label: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
