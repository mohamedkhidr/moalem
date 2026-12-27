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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.CalendarDayCell
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.LocalDate
import org.koin.compose.viewmodel.koinViewModel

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
        val isDesktop = maxWidth >= 840.dp

        if (isDesktop) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Main Calendar & Filters Pane
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ScheduleCalendarCard(
                        uiState = uiState,
                        onSelectMode = viewModel::setCalendarMode,
                        onPreviousPeriod = viewModel::navigatePreviousPeriod,
                        onNextPeriod = viewModel::navigateNextPeriod,
                        onJumpToToday = viewModel::jumpToToday,
                        onSelectDate = viewModel::selectDate,
                    )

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
                                text = "تصفية الحصص",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ScheduleFilterBar(
                                selectedGrade = uiState.selectedGrade,
                                onSelectGrade = viewModel::selectGradeFilter,
                                selectedStatus = uiState.selectedStatusFilter,
                                onSelectStatus = viewModel::selectStatusFilter,
                            )
                        }
                    }
                }

                // Side Class List Pane (Desktop)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    SelectedDayClassListSection(
                        uiState = uiState,
                        onClassClick = onClassClick,
                        onClearFilters = viewModel::clearFilters,
                        onAddExceptionalClass = onAddExceptionalClass,
                        scrollable = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                    )
                }
            }
        } else {
            // Mobile stacked layout: Calendar + Filters above, Class List below
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ScheduleCalendarCard(
                    uiState = uiState,
                    onSelectMode = viewModel::setCalendarMode,
                    onPreviousPeriod = viewModel::navigatePreviousPeriod,
                    onNextPeriod = viewModel::navigateNextPeriod,
                    onJumpToToday = viewModel::jumpToToday,
                    onSelectDate = viewModel::selectDate,
                )

                ScheduleFilterBar(
                    selectedGrade = uiState.selectedGrade,
                    onSelectGrade = viewModel::selectGradeFilter,
                    selectedStatus = uiState.selectedStatusFilter,
                    onSelectStatus = viewModel::selectStatusFilter,
                )

                SelectedDayClassListSection(
                    uiState = uiState,
                    onClassClick = onClassClick,
                    onClearFilters = viewModel::clearFilters,
                    onAddExceptionalClass = onAddExceptionalClass,
                    scrollable = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ScheduleCalendarCard(
    uiState: ScheduleUiState,
    onSelectMode: (CalendarViewMode) -> Unit,
    onPreviousPeriod: () -> Unit,
    onNextPeriod: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header controls: Period title + prev/next + Today + Weekly/Monthly toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = onPreviousPeriod) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "الفترة السابقة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = uiState.headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    IconButton(onClick = onNextPeriod) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "الفترة التالية",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(onClick = onJumpToToday) {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = "اليوم",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    CalendarModeToggle(
                        selectedMode = uiState.calendarMode,
                        onSelectMode = onSelectMode,
                    )
                }
            }

            // Weekday header row (Saturday -> Friday in RTL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CalendarCalculator.ARABIC_WEEKDAYS_SAT_TO_FRI.forEach { dayLabel ->
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Calendar rows (1 row for Weekly, 4-6 rows for Monthly)
            val rows = uiState.visibleDays.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { weekCells ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        weekCells.forEach { cell ->
                            CalendarDayItem(
                                cell = cell,
                                isSelected = cell.date == uiState.selectedDate,
                                isToday = cell.date == uiState.today,
                                indicators = uiState.indicatorsByDate[cell.date].orEmpty(),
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
private fun CalendarModeToggle(
    selectedMode: CalendarViewMode,
    onSelectMode: (CalendarViewMode) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            CalendarViewMode.entries.forEach { mode ->
                val selected = mode == selectedMode
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectMode(mode) },
                ) {
                    Text(
                        text = mode.arabicLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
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
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MoallemTheme.colors.surfaceContainerLow
        else -> Color.Transparent
    }
    val border = when {
        isSelected -> null
        isToday -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !cell.isInDisplayedMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = border,
        modifier = modifier
            .height(if (compact) 52.dp else 64.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 6.dp, horizontal = 4.dp),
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
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary else grade.accentColor(),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDayClassListSection(
    uiState: ScheduleUiState,
    onClassClick: (classId: String) -> Unit,
    onClearFilters: () -> Unit,
    onAddExceptionalClass: (() -> Unit)?,
    scrollable: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Selected Date Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "حصص اليوم المختار",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = uiState.selectedDateLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Surface(
                shape = CircleShape,
                color = MoallemTheme.colors.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Text(
                    text = "${uiState.selectedDaySessions.size} حصص",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }

        if (onAddExceptionalClass != null) {
            Button(
                onClick = onAddExceptionalClass,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("إضافة حصة استثنائية", style = MaterialTheme.typography.labelLarge)
            }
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
                .padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.EventBusy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp),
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
                    "اختر يومًا آخر من التقويم لعرض حصصه أو استمتع بيوم راحة."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (hasActiveFilters) {
                Spacer(modifier = Modifier.height(4.dp))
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
