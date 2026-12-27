package com.moalim.app.ui.schedule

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.ClassSessionType
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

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

    val exceptionalColors = typeBadgeColors(ClassSessionType.EXCEPTIONAL, isDark = MoallemTheme.colors.isDark)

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
                    text = "إضافة حصة استثنائية",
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
                    // Fixed Exceptional-only indicator (NO scheduled/makeup toggle)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = exceptionalColors.first,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "نوع الحصة: حصة استثنائية فقط",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = exceptionalColors.second,
                                )
                                Text(
                                    text = "الحصص الدورية تُنشأ من جدول المجموعة، والحصص التعويضية تُنشأ فقط من الحصص الفائتة أو الملغاة.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = exceptionalColors.second.copy(alpha = 0.9f),
                                )
                            }
                            SessionBadge(
                                label = "استثنائية",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = exceptionalColors.second,
                                showPulseDot = false,
                            )
                        }
                    }

                    MoallemDropdown(
                        label = "الصف الدراسي",
                        options = SecondaryGrade.entries,
                        selectedOption = uiState.selectedGrade,
                        optionLabel = { it.arabicLabel },
                        onOptionSelected = viewModel::onGradeSelected,
                    )

                    val selectedGroup = uiState.selectedGroup
                    if (uiState.availableGroups.isNotEmpty() && selectedGroup != null) {
                        MoallemDropdown(
                            label = "المجموعة",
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

                    // Date selector pills
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "تاريخ الحصة الاستثنائية",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MoallemTheme.colors.surfaceContainerLow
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
                    }

                    MoallemDropdown(
                        label = "وقت ومدة الحصة",
                        options = uiState.timeOptions,
                        selectedOption = uiState.selectedTimeOption,
                        optionLabel = { it.displayLabel },
                        onOptionSelected = viewModel::onTimeOptionSelected,
                    )

                    OutlinedTextField(
                        value = uiState.topicNote,
                        onValueChange = viewModel::onTopicNoteChange,
                        label = { Text("ملاحظة أو موضوع الحصة (اختياري)") },
                        placeholder = { Text("مثال: مراجعة ليلة الامتحان وحل نماذج استرشادية") },
                        minLines = 2,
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
                        Text("إضافة الحصة الاستثنائية للجدول", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
