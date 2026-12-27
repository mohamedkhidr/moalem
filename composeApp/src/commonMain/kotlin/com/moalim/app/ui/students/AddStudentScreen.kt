package com.moalim.app.ui.students

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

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
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = if (isDesktop) 1080.dp else 640.dp)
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
                    text = "إضافة طالب جديد",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    AddStudentFormCard(
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1.25f),
                    )
                    StudentQrCard(
                        studentName = uiState.fullName,
                        grade = uiState.selectedGrade,
                        groupName = uiState.selectedGroup?.displayName ?: "لم يتم اختيار مجموعة",
                        scheduleSummary = uiState.selectedGroup?.scheduleSummary,
                        monthlyFeeEgp = uiState.autoCalculatedFeeEgp,
                        qrCode = uiState.previewQrCode,
                        modifier = Modifier.weight(0.9f),
                    )
                }
            } else {
                AddStudentFormCard(
                    uiState = uiState,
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
    viewModel: AddStudentViewModel,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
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

            MoallemDropdown(
                label = "الصف الدراسي",
                options = SecondaryGrade.entries,
                selectedOption = uiState.selectedGrade,
                optionLabel = { it.arabicLabel },
                onOptionSelected = viewModel::onGradeChange,
            )

            val selectedGroup = uiState.selectedGroup
            if (uiState.availableGroups.isNotEmpty() && selectedGroup != null) {
                MoallemDropdown(
                    label = "تحديد المجموعة",
                    options = uiState.availableGroups,
                    selectedOption = selectedGroup,
                    optionLabel = { group ->
                        "${group.displayName} • ${group.scheduleSummary} (${group.monthlyFeeEgp} ج.م)"
                    },
                    onOptionSelected = viewModel::onGroupSelected,
                )
            } else {
                Text(
                    text = uiState.groupError ?: "لا توجد مجموعات متاحة لهذا الصف حاليًا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { viewModel.submit() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("حفظ الطالب وإصدار بطاقة QR", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
