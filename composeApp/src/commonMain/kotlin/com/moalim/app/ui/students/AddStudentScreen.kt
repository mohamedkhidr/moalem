package com.moalim.app.ui.students

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.shortArabicLabel
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

/**
 * Add Student Screen matched 1:1 to Stitch (`node_15848773585855082264` & `node_1013731453468748591`):
 * - Modal-card header with auto-generated QR code badge
 * - 3-button colored Grade selector cascading directly into `groupsByGrade`
 * - Live Student QR Card preview updating in real time.
 */
@Composable
fun AddStudentScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddStudentViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedStudent) {
        if (uiState.savedStudent != null) {
            onSaved()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isDesktop = maxWidth >= 900.dp

        Column(
            modifier = Modifier
                .widthIn(max = if (isDesktop) 1100.dp else 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    AddStudentFormCard(
                        uiState = uiState,
                        isDesktop = true,
                        onBack = onBack,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1.35f),
                    )
                    StudentQrCard(
                        studentName = uiState.fullName,
                        grade = uiState.selectedGrade,
                        groupName = uiState.selectedGroup?.displayName ?: "لم يتم اختيار مجموعة",
                        scheduleSummary = uiState.selectedGroup?.scheduleSummary,
                        monthlyFeeEgp = uiState.autoCalculatedFeeEgp,
                        qrCode = uiState.previewQrCode,
                        modifier = Modifier.weight(0.85f),
                    )
                }
            } else {
                AddStudentFormCard(
                    uiState = uiState,
                    isDesktop = false,
                    onBack = onBack,
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxWidth(),
                )
                StudentQrCard(
                    studentName = uiState.fullName,
                    grade = uiState.selectedGrade,
                    groupName = uiState.selectedGroup?.displayName ?: "لم يتم اختيار مجموعة",
                    scheduleSummary = uiState.selectedGroup?.scheduleSummary,
                    monthlyFeeEgp = uiState.autoCalculatedFeeEgp,
                    qrCode = uiState.previewQrCode,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun AddStudentFormCard(
    uiState: AddStudentUiState,
    isDesktop: Boolean,
    onBack: () -> Unit,
    viewModel: AddStudentViewModel,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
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
                            text = "إضافة طالب جديد",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        StitchNumericBadge(
                            text = uiState.previewQrCode,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Text(
                        text = "تسجيل بيانات الطالب وربطه بالمجموعة وإصدار كود الحضور",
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
                            contentDescription = "إغلاق",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedTextField(
                value = uiState.fullName,
                onValueChange = viewModel::onFullNameChange,
                label = { Text("اسم الطالب بالكامل") },
                placeholder = { Text("مثال: عمر طارق محمود") },
                isError = uiState.fullNameError != null,
                supportingText = uiState.fullNameError?.let { err -> { Text(err) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.phone,
                        onValueChange = viewModel::onPhoneChange,
                        label = { Text("رقم هاتف الطالب") },
                        placeholder = { Text("010xxxxxxxx") },
                        isError = uiState.phoneError != null,
                        supportingText = uiState.phoneError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = uiState.parentPhone,
                        onValueChange = viewModel::onParentPhoneChange,
                        label = { Text("رقم هاتف ولي الأمر") },
                        placeholder = { Text("010xxxxxxxx") },
                        isError = uiState.parentPhoneError != null,
                        supportingText = uiState.parentPhoneError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                OutlinedTextField(
                    value = uiState.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = { Text("رقم هاتف الطالب") },
                    placeholder = { Text("010xxxxxxxx") },
                    isError = uiState.phoneError != null,
                    supportingText = uiState.phoneError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.parentPhone,
                    onValueChange = viewModel::onParentPhoneChange,
                    label = { Text("رقم هاتف ولي الأمر") },
                    placeholder = { Text("010xxxxxxxx") },
                    isError = uiState.parentPhoneError != null,
                    supportingText = uiState.parentPhoneError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Stitch 3-Button Grade Selector (cascades into groupsByGrade)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "المرحلة الدراسية",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SecondaryGrade.entries.forEach { grade ->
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
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.onGradeChange(grade) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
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
                                    text = grade.shortArabicLabel(),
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MoallemDropdown(
                        label = "تحديد المجموعة والمواعيد",
                        options = uiState.availableGroups,
                        selectedOption = selectedGroup,
                        optionLabel = { group ->
                            "${group.displayName} • ${group.scheduleSummary} (${group.monthlyFeeEgp} ج.م)"
                        },
                        onOptionSelected = viewModel::onGroupSelected,
                    )
                    Text(
                        text = "الموعد: ${selectedGroup.scheduleSummary} • الاشتراك: ${selectedGroup.monthlyFeeEgp} ج.م",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = uiState.groupError ?: "لا توجد مجموعات متاحة لهذا الصف حاليًا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Button(
                onClick = { viewModel.submit() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("حفظ وإصدار كود الطالب", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
