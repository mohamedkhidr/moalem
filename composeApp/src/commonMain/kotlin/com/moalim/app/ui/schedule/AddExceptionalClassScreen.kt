package com.moalim.app.ui.schedule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.ClassContentType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedLabel
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_cancel
import moalim.composeapp.generated.resources.action_close
import moalim.composeapp.generated.resources.modal_add_exceptional_subtitle
import moalim.composeapp.generated.resources.modal_add_exceptional_title
import moalim.composeapp.generated.resources.modal_exceptional_only_badge
import moalim.composeapp.generated.resources.schedule_filter_content
import moalim.composeapp.generated.resources.schedule_filter_grade
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stitch Adaptive Modal (`node_14088473669578674327` Desktop popup & `node_4284095791524555163` Mobile bottom sheet)
 * for creating Exceptional Classes ONLY (`استثنائية فقط`).
 */
@Composable
fun AddExceptionalClassModal(
    onDismiss: () -> Unit,
    onCreated: () -> Unit,
    viewModel: AddExceptionalClassViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.createdSession) {
        if (uiState.createdSession != null) {
            onCreated()
        }
    }

    StitchAdaptiveModal(
        title = stringResource(Res.string.modal_add_exceptional_title),
        subtitle = stringResource(Res.string.modal_add_exceptional_subtitle),
        onDismiss = onDismiss,
        maxDesktopWidth = 720.dp,
        headerBadge = {
            StitchStatusPill(
                label = stringResource(Res.string.modal_exceptional_only_badge),
                containerColor = MoallemTheme.colors.warningContainer,
                contentColor = MoallemTheme.colors.onWarningContainer,
                dotColor = MoallemTheme.colors.warning,
            )
        },
    ) {
        AddExceptionalClassFormFields(
            uiState = uiState,
            viewModel = viewModel,
            onCancel = onDismiss,
        )
    }
}

/**
 * Full-screen route fallback reusing the exact same Stitch Exceptional Class form fields.
 */
@Composable
fun AddExceptionalClassScreen(
    onBack: () -> Unit,
    onCreated: () -> Unit,
    viewModel: AddExceptionalClassViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.createdSession) {
        if (uiState.createdSession != null) {
            onCreated()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .widthIn(max = if (isDesktop) 780.dp else 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(if (isDesktop) 24.dp else 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.modal_add_exceptional_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                StitchStatusPill(
                                    label = stringResource(Res.string.modal_exceptional_only_badge),
                                    containerColor = MoallemTheme.colors.warningContainer,
                                    contentColor = MoallemTheme.colors.onWarningContainer,
                                    dotColor = MoallemTheme.colors.warning,
                                )
                            }
                            Text(
                                text = stringResource(Res.string.modal_add_exceptional_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MoallemTheme.colors.surfaceContainerLow,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onBack),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(Res.string.action_close),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    AddExceptionalClassFormFields(
                        uiState = uiState,
                        viewModel = viewModel,
                        onCancel = onBack,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExceptionalClassFormFields(
    uiState: AddExceptionalClassUiState,
    viewModel: AddExceptionalClassViewModel,
    onCancel: () -> Unit,
) {
    // Class Content Selector (شرح / امتحان / مراجعة)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.schedule_filter_content),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClassContentType.entries.forEach { contentType ->
                val selected = uiState.selectedContentType == contentType
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.onContentTypeSelected(contentType) },
                ) {
                    Text(
                        text = contentType.localizedLabel(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                }
            }
        }
    }

    // 3-Button Colored Grade Selector
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(Res.string.schedule_filter_grade),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            uiState.availableGrades.forEach { grade ->
                val selected = uiState.selectedGrade == grade
                val (bg, fg, dot) = grade.containerColors()
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) bg else MoallemTheme.colors.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) dot else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.onGradeSelected(grade) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dot),
                        )
                        Text(
                            text = grade.localizedShortLabel(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) fg else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    val selectedGroup = uiState.selectedGroup
    if (uiState.availableGroups.isNotEmpty() && selectedGroup != null) {
        MoallemDropdown(
            label = "المجموعة (حسب المرحلة)",
            options = uiState.availableGroups,
            selectedOption = selectedGroup,
            optionLabel = { "${it.displayName} • ${it.scheduleSummary}" },
            onOptionSelected = viewModel::onGroupSelected,
        )
    } else {
        Text(
            text = uiState.groupError ?: "لا توجد مجموعات متاحة لهذا الصف.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }

    // Date & Time Grouped Container
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "تاريخ الحصة الاستثنائية",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.dateOptions.forEach { date ->
                    val selected = date == uiState.selectedDate
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MoallemTheme.colors.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.onDateSelected(date) },
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = CalendarCalculator.arabicDayName(date.dayOfWeek),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                            Text(
                                text = "${date.day} ${CalendarCalculator.arabicMonthName(date.month)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }

            MoallemDropdown(
                label = "وقت ومدة الحصة",
                options = uiState.timeOptions,
                selectedOption = uiState.selectedTimeOption,
                optionLabel = { it.displayLabel },
                onOptionSelected = viewModel::onTimeOptionSelected,
            )
        }
    }

    OutlinedTextField(
        value = uiState.topicNote,
        onValueChange = viewModel::onTopicNoteChange,
        label = { Text("عنوان الدرس أو ملاحظات (اختياري)") },
        placeholder = { Text("مثال: مراجعة الوحدة الأولى وحل نماذج") },
        minLines = 2,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    )

    // Live Schedule Summary Preview Banner
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.EventAvailable,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "${uiState.selectedContentType.localizedLabel()} • ${uiState.selectedGrade.localizedShortLabel()} • ${selectedGroup?.displayName ?: "اختر مجموعة"} • ${CalendarCalculator.formatFullArabicDate(uiState.selectedDate)} (${uiState.selectedTimeOption.startLabel} – ${uiState.selectedTimeOption.endLabel})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCancel,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(0.38f)
                .height(48.dp),
        ) {
            Text(stringResource(Res.string.action_cancel), style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = { viewModel.submit() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(0.62f)
                .height(48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text("إضافة الحصة للجدول", style = MaterialTheme.typography.labelLarge)
        }
    }
}
