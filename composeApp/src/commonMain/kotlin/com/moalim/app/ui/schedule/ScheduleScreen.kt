package com.moalim.app.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.ClassSession
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.ClassStatusFilter
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.CalendarDayCell
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.StitchSegmentedTabs
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.shortArabicLabel
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.LocalDate
import org.koin.compose.viewmodel.koinViewModel

/**
 * Schedule Dashboard matched to Stitch (`node_11184677409735693312` Desktop & `node_17662694448777027267` Mobile):
 * - Desktop: Top action bar (view switcher + Create Class CTA), 3-zone workspace:
 *   Sidebar Filters (`تصفية الحصص`), Sat–Fri RTL Calendar Grid with session indicators, and Side Selected-Day Class List.
 * - Mobile: Top view switcher + compact grade legend (`1ث`, `2ث`, `3ث`), compact filter card, calendar grid, and class list.
 */
@Composable
fun ScheduleScreen(
    onClassClick: (classId: String) -> Unit,
    onAddExceptionalClass: (() -> Unit)? = null,
    viewModel: ScheduleViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionsSource by viewModel.sessionsSource.collectAsStateWithLifecycle()

    LaunchedEffect(sessionsSource) {
        viewModel.refresh()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isDesktop = maxWidth >= 900.dp

        if (isDesktop) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Stitch Desktop Header & Primary Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (uiState.calendarMode == CalendarViewMode.MONTHLY) {
                                "الجدول الشهري للحصص"
                            } else {
                                "الجدول الأسبوعي للحصص"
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
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StitchSegmentedTabs(
                            options = CalendarViewMode.entries,
                            selected = uiState.calendarMode,
                            label = { it.arabicLabel },
                            onSelect = viewModel::setCalendarMode,
                        )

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
                                Text("إنشاء حصة", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // 3-Column Stitch Desktop Workspace: Sidebar Filters + Calendar + Side Class List
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    DesktopFilterSidebar(
                        uiState = uiState,
                        onSelectGrade = viewModel::selectGradeFilter,
                        onSelectStatus = viewModel::selectStatusFilter,
                        onSelectType = viewModel::selectTypeFilter,
                        onReset = viewModel::clearFilters,
                        modifier = Modifier
                            .width(236.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                    )

                    Column(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ScheduleCalendarCard(
                            uiState = uiState,
                            isDesktop = true,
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
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                    ) {
                        SelectedDayClassListSection(
                            uiState = uiState,
                            onClassClick = onClassClick,
                            onClearFilters = viewModel::clearFilters,
                            scrollable = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                        )
                    }
                }
            }
        } else {
            // Stitch Mobile Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StitchSegmentedTabs(
                        options = CalendarViewMode.entries,
                        selected = uiState.calendarMode,
                        label = { it.arabicLabel },
                        onSelect = viewModel::setCalendarMode,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GradeLegendDot("1ث", MoallemTheme.colors.gradeOne)
                        GradeLegendDot("2ث", MoallemTheme.colors.gradeTwo)
                        GradeLegendDot("3ث", MoallemTheme.colors.gradeThree)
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
                        Text("إنشاء حصة استثنائية", style = MaterialTheme.typography.labelLarge)
                    }
                }

                ScheduleCalendarCard(
                    uiState = uiState,
                    isDesktop = false,
                    onPreviousPeriod = viewModel::navigatePreviousPeriod,
                    onNextPeriod = viewModel::navigateNextPeriod,
                    onJumpToToday = viewModel::jumpToToday,
                    onSelectDate = viewModel::selectDate,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "تصفية الحصص",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (uiState.hasActiveFilters) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = viewModel::clearFilters)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "إعادة ضبط",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        ScheduleFilterBar(
                            selectedGrade = uiState.selectedGrade,
                            onSelectGrade = viewModel::selectGradeFilter,
                            selectedStatus = uiState.selectedStatusFilter,
                            onSelectStatus = viewModel::selectStatusFilter,
                        )
                    }
                }

                SelectedDayClassListSection(
                    uiState = uiState,
                    onClassClick = onClassClick,
                    onClearFilters = viewModel::clearFilters,
                    scrollable = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun DesktopFilterSidebar(
    uiState: ScheduleUiState,
    onSelectGrade: (SecondaryGrade?) -> Unit,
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
            modifier = Modifier.padding(14.dp),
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
                        text = "تصفية الحصص",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (uiState.hasActiveFilters) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onReset)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "إعادة ضبط",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 1. Grade Filter (vertical list matching Stitch)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "المرحلة الدراسية",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SidebarFilterOption(
                    label = "كل المراحل",
                    selected = uiState.selectedGrade == null,
                    dotColor = null,
                    onClick = { onSelectGrade(null) },
                )
                SecondaryGrade.entries.forEach { grade ->
                    SidebarFilterOption(
                        label = grade.shortArabicLabel(),
                        selected = uiState.selectedGrade == grade,
                        dotColor = grade.accentColor(),
                        onClick = { onSelectGrade(grade) },
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 2. Status Filter
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "حالة الحصة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ClassStatusFilter.entries.forEach { status ->
                    SidebarFilterOption(
                        label = status.arabicLabel,
                        selected = uiState.selectedStatusFilter == status,
                        dotColor = null,
                        onClick = { onSelectStatus(status) },
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Type Filter (الكل / مجدولة / استثنائية)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "نوع الحصة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val options: List<Pair<String, ClassSessionType?>> = listOf(
                        "الكل" to null,
                        "مجدولة" to ClassSessionType.REGULAR,
                        "استثنائية" to ClassSessionType.EXCEPTIONAL,
                    )
                    options.forEach { (label, type) ->
                        val selected = uiState.selectedTypeFilter == type
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (selected) {
                                MoallemTheme.colors.surfaceContainer
                            } else {
                                MoallemTheme.colors.surfaceContainerLow
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onSelectType(type) },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarFilterOption(
    label: String,
    selected: Boolean,
    dotColor: Color?,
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
private fun ScheduleCalendarCard(
    uiState: ScheduleUiState,
    isDesktop: Boolean,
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
        Column(modifier = Modifier.fillMaxWidth()) {
            // Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                    ) {
                        IconButton(onClick = onPreviousPeriod, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "الفترة السابقة",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = uiState.headerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 6.dp),
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MoallemTheme.colors.surfaceContainerLow,
                    ) {
                        IconButton(onClick = onNextPeriod, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = "الفترة التالية",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onJumpToToday),
                ) {
                    Text(
                        text = "اليوم",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 7-Day Header (Sat -> Fri in RTL)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MoallemTheme.colors.surfaceContainerLow)
                    .padding(vertical = 8.dp),
            ) {
                CalendarCalculator.ARABIC_WEEKDAYS_SAT_TO_FRI.forEachIndexed { index, dayLabel ->
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (index == 6) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Calendar Grid Cells
            val rows = uiState.visibleDays.chunked(7)
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rows.forEach { weekCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        weekCells.forEach { cell ->
                            val daySessions = uiState.sessionsByDate[cell.date].orEmpty()
                            CalendarDayItem(
                                cell = cell,
                                isSelected = cell.date == uiState.selectedDate,
                                isToday = cell.date == uiState.today,
                                indicators = uiState.indicatorsByDate[cell.date].orEmpty(),
                                daySessions = daySessions,
                                showMiniPills = isDesktop && uiState.calendarMode == CalendarViewMode.WEEKLY,
                                compact = uiState.calendarMode == CalendarViewMode.MONTHLY,
                                onClick = { onSelectDate(cell.date) },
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
private fun CalendarDayItem(
    cell: CalendarDayCell,
    isSelected: Boolean,
    isToday: Boolean,
    indicators: List<SecondaryGrade>,
    daySessions: List<ClassSession>,
    showMiniPills: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        isToday -> MoallemTheme.colors.surfaceContainerLow
        else -> Color.Transparent
    }
    val border = when {
        isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        isToday -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        !cell.isInDisplayedMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val cellHeight = when {
        showMiniPills -> 108.dp
        compact -> 56.dp
        else -> 68.dp
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = border,
        modifier = modifier
            .height(cellHeight)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = cell.date.day.toString(),
                style = if (isSelected || isToday) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = textColor,
            )

            if (showMiniPills && daySessions.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    daySessions.take(2).forEach { session ->
                        val (bg, fg, _) = session.grade.containerColors()
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = bg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = session.startTimeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (daySessions.size > 2) {
                        Text(
                            text = "+${daySessions.size - 2}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(7.dp),
                ) {
                    indicators.take(3).forEach { grade ->
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(grade.accentColor()),
                        )
                    }
                }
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

@Composable
private fun SelectedDayClassListSection(
    uiState: ScheduleUiState,
    onClassClick: (classId: String) -> Unit,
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "حصص اليوم المختار",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = uiState.selectedDateLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            StitchNumericBadge(
                text = "${uiState.selectedDaySessions.size} حصص",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (uiState.selectedDaySessions.isEmpty()) {
            EmptyScheduleState(
                hasActiveFilters = uiState.hasActiveFilters,
                hiddenSessionsCount = uiState.totalSessionsOnSelectedDay,
                onClearFilters = onClearFilters,
            )
        } else {
            val listModifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            Column(
                modifier = listModifier,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                uiState.selectedDaySessions.forEach { session ->
                    ClassSessionCard(
                        session = session,
                        onClick = { onClassClick(session.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyScheduleState(
    hasActiveFilters: Boolean,
    hiddenSessionsCount: Int,
    onClearFilters: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.EventBusy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(38.dp),
            )
            Text(
                text = if (hasActiveFilters && hiddenSessionsCount > 0) {
                    "لا توجد حصص مطابقة لعوامل التصفية"
                } else {
                    "لا توجد حصص مجدولة في هذا اليوم"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (hasActiveFilters && hiddenSessionsCount > 0) {
                    "توجد $hiddenSessionsCount حصص في هذا اليوم ولكنها مخفية بسبب التصفية الحالية."
                } else {
                    "اختر يومًا آخر من التقويم لعرض حصصه أو أنشئ حصة استثنائية."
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
                        text = "إعادة ضبط التصفية",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
