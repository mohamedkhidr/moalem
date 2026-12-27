package com.moalim.app.ui.groups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.theme.MoallemTheme
import kotlinx.datetime.DayOfWeek

private val ORDERED_DAYS_SAT_TO_FRI = listOf(
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
)

private val START_TIME_OPTIONS = listOf("10:00 ص", "02:00 م", "03:30 م", "04:00 م", "05:00 م", "06:00 م", "07:30 م")
private val DURATION_OPTIONS = listOf(60, 90, 120)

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
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = if (isDesktop) 780.dp else 640.dp)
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
                    text = if (uiState.isEditMode) "تعديل المجموعة" else "إضافة مجموعة جديدة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Optional Group Name
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = viewModel::onNameChange,
                        label = { Text("اسم المجموعة (اختياري)") },
                        placeholder = { Text("اتركه فارغًا للتسمية التلقائية حسب الصف والمواعيد") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Grade selector
                    MoallemDropdown(
                        label = "الصف الدراسي",
                        options = SecondaryGrade.entries,
                        selectedOption = uiState.grade,
                        optionLabel = { it.arabicLabel },
                        onOptionSelected = viewModel::onGradeChange,
                    )

                    // Days of the week (Saturday through Friday — Friday MUST be included)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "أيام الحصص (السبت – الجمعة)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ORDERED_DAYS_SAT_TO_FRI.forEach { day ->
                                val selected = day in uiState.selectedDays
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MoallemTheme.colors.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.toggleDay(day) },
                                ) {
                                    Text(
                                        text = CalendarCalculator.arabicDayName(day),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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

                    // Time & Duration
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MoallemDropdown(
                            label = "توقيت الحصة",
                            options = START_TIME_OPTIONS,
                            selectedOption = uiState.startTimeLabel,
                            optionLabel = { it },
                            onOptionSelected = viewModel::onStartTimeChange,
                            modifier = Modifier.weight(1f),
                        )
                        MoallemDropdown(
                            label = "مدة الحصة",
                            options = DURATION_OPTIONS,
                            selectedOption = uiState.durationMinutes,
                            optionLabel = { "$it دقيقة" },
                            onOptionSelected = viewModel::onDurationChange,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Monthly Fee (Explicitly NO Room/Hall and NO Max Capacity)
                    OutlinedTextField(
                        value = uiState.monthlyFeeInput,
                        onValueChange = viewModel::onMonthlyFeeChange,
                        label = { Text("الاشتراك الشهري (ج.م)") },
                        placeholder = { Text("مثال: 400") },
                        isError = uiState.feeError != null,
                        supportingText = uiState.feeError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { viewModel.submit() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text(
                            text = if (uiState.isEditMode) "حفظ التعديلات" else "حفظ المجموعة",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
