package com.moalim.app.ui.onboarding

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.containerColors
import com.moalim.app.ui.components.localizedLabel
import com.moalim.app.ui.components.localizedShortLabel
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_next
import moalim.composeapp.generated.resources.action_previous
import moalim.composeapp.generated.resources.action_skip
import moalim.composeapp.generated.resources.app_name
import moalim.composeapp.generated.resources.ic_moallem_logo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val STEP_LABELS = listOf(
    "الاسم والهوية",
    "المادة الدراسية",
    "المراحل الدراسية",
    "إنشاء مجموعة",
)

/**
 * 4-Step Interactive Workspace Setup Wizard matched 1:1 to Stitch
 * (`node_9212315435598553663` Desktop & `node_8027804090149025241` Mobile):
 * - Top bar with brand tile, step caption, Theme pill toggle, and Skip action
 * - 4-column clickable progress pills bar (1..4)
 * - Interactive form steps (Identity, Subject, Grades, First Group) persisted into SessionRepository.
 */
@Composable
fun OnboardingScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onCompleted: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onCompleted()
        }
    }

    val stitchFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
        unfocusedContainerColor = MoallemTheme.colors.surfaceContainerLow,
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize()
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Stitch Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_moallem_logo),
                            contentDescription = stringResource(Res.string.app_name),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "${stringResource(Res.string.app_name)} — إعداد مساحة العمل",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "الخطوة ${uiState.currentStep + 1} من ${uiState.totalSteps} • ${STEP_LABELS[uiState.currentStep]}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isDesktop) {
                        StitchThemePillButton(
                            isDarkTheme = isDarkTheme,
                            onClick = onToggleTheme,
                        )
                    }
                    TextButton(onClick = viewModel::skip) {
                        Text(
                            text = stringResource(Res.string.action_skip),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Centerpiece 4-Step Progress Bar + Interactive Card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Stitch 4-Step Progress Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    STEP_LABELS.forEachIndexed { index, stepTitle ->
                        val isCurrent = index == uiState.currentStep
                        val isCompletedStep = index < uiState.currentStep
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MoallemTheme.colors.surfaceContainerLowest,
                            border = BorderStroke(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    isCompletedStep -> MoallemTheme.colors.success
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.goToStep(index) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = if (isDesktop) 10.dp else 6.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, if (isDesktop) Alignment.Start else Alignment.CenterHorizontally),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(if (isCurrent) RoundedCornerShape(8.dp) else CircleShape)
                                        .background(
                                            when {
                                                isCurrent -> MaterialTheme.colorScheme.primaryContainer
                                                isCompletedStep -> MoallemTheme.colors.successContainer
                                                else -> MoallemTheme.colors.surfaceContainer
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isCompletedStep) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = MoallemTheme.colors.onSuccessContainer,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    } else {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                                if (isDesktop) {
                                    Text(
                                        text = stepTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                // Stitch Step Content Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(if (isDesktop) 28.dp else 18.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        when (uiState.currentStep) {
                            0 -> StepOneIdentity(
                                uiState = uiState,
                                isDesktop = isDesktop,
                                fieldColors = stitchFieldColors,
                                viewModel = viewModel,
                            )

                            1 -> StepTwoSubject(
                                uiState = uiState,
                                fieldColors = stitchFieldColors,
                                viewModel = viewModel,
                            )

                            2 -> StepThreeGrades(
                                uiState = uiState,
                                viewModel = viewModel,
                            )

                            else -> StepFourFirstGroup(
                                uiState = uiState,
                                fieldColors = stitchFieldColors,
                                viewModel = viewModel,
                            )
                        }
                    }
                }
            }

            // Stitch Footer Navigation Bar
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!uiState.isFirstStep) {
                        OutlinedButton(
                            onClick = viewModel::previousStep,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(stringResource(Res.string.action_previous), style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Spacer(modifier = Modifier.size(1.dp))
                    }

                    Button(
                        onClick = viewModel::nextStep,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = if (uiState.isLastStep) "إنهاء الإعداد وبدء العمل" else stringResource(Res.string.action_next),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = if (uiState.isLastStep) Icons.Outlined.Check else Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepOneIdentity(
    uiState: OnboardingUiState,
    isDesktop: Boolean,
    fieldColors: androidx.compose.material3.TextFieldColors,
    viewModel: OnboardingViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "عرّفنا بنفسك وهويتك التدريسية",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "سيظهر اسمك ولقبك في رأس الجدول وتقارير الطلاب وأولياء الأمور.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (isDesktop) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.weight(0.35f)) {
                MoallemDropdown(
                    label = "اللقب",
                    options = OnboardingUiState.PREFIX_OPTIONS,
                    selectedOption = uiState.prefix,
                    optionLabel = { it },
                    onOptionSelected = viewModel::onPrefixChange,
                )
            }
            Column(modifier = Modifier.weight(0.65f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("الاسم الكامل", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = uiState.fullName,
                    onValueChange = viewModel::onFullNameChange,
                    placeholder = { Text("اكتب اسمك الكامل") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("المدينة / المنطقة", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = uiState.city,
                    onValueChange = viewModel::onCityChange,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("اسم السنتر أو الأكاديمية (اختياري)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = uiState.centerName,
                    onValueChange = viewModel::onCenterNameChange,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    } else {
        MoallemDropdown(
            label = "اللقب",
            options = OnboardingUiState.PREFIX_OPTIONS,
            selectedOption = uiState.prefix,
            optionLabel = { it },
            onOptionSelected = viewModel::onPrefixChange,
        )
        OutlinedTextField(
            value = uiState.fullName,
            onValueChange = viewModel::onFullNameChange,
            label = { Text("الاسم الكامل") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.city,
            onValueChange = viewModel::onCityChange,
            label = { Text("المدينة / المنطقة") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = uiState.centerName,
            onValueChange = viewModel::onCenterNameChange,
            label = { Text("اسم السنتر أو الأكاديمية (اختياري)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StepTwoSubject(
    uiState: OnboardingUiState,
    fieldColors: androidx.compose.material3.TextFieldColors,
    viewModel: OnboardingViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "اختر المادة الدراسية الأساسية",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "تساعدنا المادة في تهيئة عناوين الحصص والاختبارات تلقائيًا.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    OnboardingUiState.SUBJECT_PRESETS.chunked(3).forEach { rowSubjects ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            rowSubjects.forEach { preset ->
                val selected = uiState.subject == preset
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainerLow,
                    border = BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.onSubjectChange(preset) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Icon(
                            imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    OutlinedTextField(
        value = uiState.subject,
        onValueChange = viewModel::onSubjectChange,
        label = { Text("أو اكتب مادة أخرى") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun StepThreeGrades(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "حدّد المراحل الدراسية التي تدرّسها",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "لكل مرحلة لون مميز يسهل تمييزها في الجدول الأسبوعي والشهري.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    SecondaryGrade.entries.forEach { grade ->
        val selected = grade in uiState.selectedGrades
        val (bg, fg, dot) = grade.containerColors()
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (selected) bg else MoallemTheme.colors.surfaceContainerLow,
            border = BorderStroke(
                if (selected) 2.dp else 1.dp,
                if (selected) dot else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { viewModel.toggleGrade(grade) },
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(dot),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = grade.localizedLabel(),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) fg else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "تمييز لوني تلقائي في الجدول والحصص",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) dot else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun StepFourFirstGroup(
    uiState: OnboardingUiState,
    fieldColors: androidx.compose.material3.TextFieldColors,
    viewModel: OnboardingViewModel,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "تهيئة أول مجموعة لك (اختياري)",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "يمكنك تعديل أو إضافة المزيد من المجموعات لاحقًا من شاشة المجموعات.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    OutlinedTextField(
        value = uiState.firstGroupName,
        onValueChange = viewModel::onFirstGroupNameChange,
        label = { Text("اسم المجموعة (اختياري)") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth(),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SecondaryGrade.entries.forEach { grade ->
            val selected = uiState.firstGroupGrade == grade
            val (bg, fg, dot) = grade.containerColors()
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) bg else MoallemTheme.colors.surfaceContainerLow,
                border = BorderStroke(
                    if (selected) 1.5.dp else 1.dp,
                    if (selected) dot else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { viewModel.onFirstGroupGradeChange(grade) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dot))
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

    OutlinedTextField(
        value = uiState.firstGroupFee,
        onValueChange = viewModel::onFirstGroupFeeChange,
        label = { Text("الاشتراك الشهري (ج.م)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth(),
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MoallemTheme.colors.successContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MoallemTheme.colors.onSuccessContainer,
            )
            Text(
                text = "مساحة عملك جاهزة: ${uiState.displayTeacherName} • ${uiState.subject}",
                style = MaterialTheme.typography.labelLarge,
                color = MoallemTheme.colors.onSuccessContainer,
            )
        }
    }
}
