package com.moalim.app.ui.students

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchAdaptiveModal
import com.moalim.app.ui.components.StitchNumericBadge
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_cancel
import moalim.composeapp.generated.resources.action_close
import moalim.composeapp.generated.resources.ic_qr_badge
import moalim.composeapp.generated.resources.modal_add_student_subtitle
import moalim.composeapp.generated.resources.modal_add_student_title
import moalim.composeapp.generated.resources.schedule_filter_grade
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stitch Adaptive Modal (`node_15848773585855082264` Desktop popup & `node_1013731453468748591` Mobile bottom sheet)
 * for Adding a Student with cascading Grade → Group filtering & live QR card preview.
 */
@Composable
fun AddStudentModal(
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddStudentViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedStudent) {
        if (uiState.savedStudent != null) {
            onSaved()
        }
    }

    StitchAdaptiveModal(
        title = stringResource(Res.string.modal_add_student_title),
        subtitle = stringResource(Res.string.modal_add_student_subtitle),
        onDismiss = onDismiss,
        maxDesktopWidth = 672.dp,
        headerBadge = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_qr_badge),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                StitchNumericBadge(
                    text = uiState.previewQrCode,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 560.dp
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AddStudentFormFields(
                    uiState = uiState,
                    isWide = isWide,
                    viewModel = viewModel,
                    onCancel = onDismiss,
                    showCompactQrStrip = true,
                )
            }
        }
    }
}

/**
 * Full-screen route fallback reusing the exact same Stitch Add Student form fields.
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
                            text = stringResource(Res.string.modal_add_student_title),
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
                        text = stringResource(Res.string.modal_add_student_subtitle),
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

            AddStudentFormFields(
                uiState = uiState,
                isWide = isDesktop,
                viewModel = viewModel,
                onCancel = onBack,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddStudentFormFields(
    uiState: AddStudentUiState,
    isWide: Boolean,
    viewModel: AddStudentViewModel,
    onCancel: () -> Unit,
    showCompactQrStrip: Boolean = false,
) {
    val stitchFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
        unfocusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "اسم الطالب بالكامل",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = uiState.fullName,
            onValueChange = viewModel::onFullNameChange,
            placeholder = { Text("مثال: عمر طارق محمود") },
            isError = uiState.fullNameError != null,
            supportingText = uiState.fullNameError?.let { err -> { Text(err) } },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = stitchFieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "رقم هاتف الطالب",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = uiState.phone,
                    onValueChange = viewModel::onPhoneChange,
                    placeholder = { Text("010xxxxxxxx") },
                    isError = uiState.phoneError != null,
                    supportingText = uiState.phoneError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = stitchFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "رقم هاتف ولي الأمر",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = uiState.parentPhone,
                    onValueChange = viewModel::onParentPhoneChange,
                    placeholder = { Text("010xxxxxxxx") },
                    isError = uiState.parentPhoneError != null,
                    supportingText = uiState.parentPhoneError?.let { err -> { Text(err) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = stitchFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "رقم هاتف الطالب",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = uiState.phone,
                onValueChange = viewModel::onPhoneChange,
                placeholder = { Text("010xxxxxxxx") },
                isError = uiState.phoneError != null,
                supportingText = uiState.phoneError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                colors = stitchFieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "رقم هاتف ولي الأمر",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = uiState.parentPhone,
                onValueChange = viewModel::onParentPhoneChange,
                placeholder = { Text("010xxxxxxxx") },
                isError = uiState.parentPhoneError != null,
                supportingText = uiState.parentPhoneError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                colors = stitchFieldColors,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    // Stitch 3-Button Grade Selector (cascades into groupsByGrade)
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

    // Stitch Compact Live QR Preview Strip inside the modal
    if (showCompactQrStrip) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MoallemTheme.colors.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_qr_badge),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = uiState.fullName.ifBlank { "معاينة بطاقة QR للطالب" },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${uiState.selectedGrade.localizedShortLabel()} • ${selectedGroup?.displayName ?: "لم يتم اختيار مجموعة"} • ${uiState.autoCalculatedFeeEgp} ج.م",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                StitchNumericBadge(
                    text = uiState.previewQrCode,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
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
                .weight(0.35f)
                .height(48.dp),
        ) {
            Text(stringResource(Res.string.action_cancel), style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = { viewModel.submit() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(0.65f)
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
