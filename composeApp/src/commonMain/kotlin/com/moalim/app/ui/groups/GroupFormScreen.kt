package com.moalim.app.ui.groups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.components.MoallemTimePickerField
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.DayOfWeek
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_cancel
import moalim.composeapp.generated.resources.action_close
import moalim.composeapp.generated.resources.modal_add_group_subtitle
import moalim.composeapp.generated.resources.modal_add_group_title
import moalim.composeapp.generated.resources.modal_edit_group_title
import moalim.composeapp.generated.resources.schedule_filter_grade
import org.jetbrains.compose.resources.stringResource

private val ORDERED_DAYS_SAT_TO_FRI = listOf(
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
)

private val DURATION_CHIPS = listOf(60 to "ساعة", 90 to "1.5 س", 120 to "ساعتان")

/**
 * Stitch Adaptive Modal (`node_3857531562202417758` Desktop popup & `node_14289134548234369334` Mobile bottom sheet)
 * for Add / Edit Group:
 * - Optional Group Name, 3-button colored Grade selector, 7-day Sat–Fri picker (Friday included)
 * - Strictly NO Room/Hall and NO Max Capacity fields.
 */
@Composable
fun GroupFormModal(
    viewModel: GroupFormViewModel,
    onDismiss: () -> Unit,
    onSaved: (groupId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedGroupId) {
        uiState.savedGroupId?.let { onSaved(it) }
    }

    StitchAdaptiveModal(
        title = if (uiState.isEditMode) {
            stringResource(Res.string.modal_edit_group_title)
        } else {
            stringResource(Res.string.modal_add_group_title)
        },
        subtitle = stringResource(Res.string.modal_add_group_subtitle),
        onDismiss = onDismiss,
        maxDesktopWidth = 672.dp,
        headerBadge = {
            StitchStatusPill(
                label = if (uiState.isEditMode) "تعديل" else "جديد",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
    ) {
        GroupFormFields(
            uiState = uiState,
            viewModel = viewModel,
            onCancel = onDismiss,
        )
    }
}

/**
 * Full-screen route fallback reusing the exact same Stitch Group form fields.
 */
@Composable
fun GroupFormScreen(
    viewModel: GroupFormViewModel,
    onBack: () -> Unit,
    onSaved: (groupId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedGroupId) {
        uiState.savedGroupId?.let { onSaved(it) }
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
                .widthIn(max = if (isDesktop) 740.dp else 640.dp)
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
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = if (uiState.isEditMode) {
                                        stringResource(Res.string.modal_edit_group_title)
                                    } else {
                                        stringResource(Res.string.modal_add_group_title)
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                StitchStatusPill(
                                    label = if (uiState.isEditMode) "تعديل" else "جديد",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Text(
                                text = stringResource(Res.string.modal_add_group_subtitle),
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

                    GroupFormFields(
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
private fun GroupFormFields(
    uiState: GroupFormUiState,
    viewModel: GroupFormViewModel,
    onCancel: () -> Unit,
) {
    val stitchFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
        unfocusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
    )

    // Optional Group Name (Stitch label above filled input)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "اسم المجموعة (اختياري)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            placeholder = { Text("اختياري — مثال: مجموعة النخبة") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = stitchFieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    // Stitch Grade Selector (reflects teacher's supported grades across ابتدائي / إعدادي / ثانوي)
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
                val selected = uiState.grade == grade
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
                        .clickable { viewModel.onGradeChange(grade) },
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

    // 7-Day Grid (Saturday through Friday — Friday MUST be selectable)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "أيام الحصص الأسبوعية (السبت – الجمعة)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ORDERED_DAYS_SAT_TO_FRI.forEach { day ->
                val selected = day in uiState.selectedDays
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MoallemTheme.colors.surfaceContainerLow
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.toggleDay(day) },
                ) {
                    Text(
                        text = CalendarCalculator.arabicDayName(day),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                    )
                }
            }
        }
        uiState.daysError?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    // Stitch Time & Quick Duration Container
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "توقيت ومدة الحصة",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            MoallemTimePickerField(
                label = "من الساعة",
                timeLabel = uiState.startTimeLabel,
                durationMinutes = uiState.durationMinutes,
                onTimeSelected = viewModel::onStartTimeChange,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "المدة السريعة",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DURATION_CHIPS.forEach { (mins, label) ->
                        val selected = uiState.durationMinutes == mins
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
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.onDurationChange(mins) },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    // Monthly Fee (Explicitly NO Room/Hall and NO Max Capacity)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "الاشتراك الشهري (ج.م)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = uiState.monthlyFeeInput,
            onValueChange = viewModel::onMonthlyFeeChange,
            placeholder = { Text("مثال: 400") },
            isError = uiState.feeError != null,
            supportingText = uiState.feeError?.let { err -> { Text(err) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = stitchFieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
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
            Text(
                text = if (uiState.isEditMode) "حفظ التعديلات" else "حفظ المجموعة",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
