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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.action_next
import moalim.composeapp.generated.resources.action_previous
import moalim.composeapp.generated.resources.action_skip
import moalim.composeapp.generated.resources.action_start_now
import moalim.composeapp.generated.resources.app_name
import moalim.composeapp.generated.resources.toggle_theme_dark
import moalim.composeapp.generated.resources.toggle_theme_light
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private data class OnboardingSlide(
    val title: String,
    val subtitle: String,
    val highlights: List<String>,
    val icon: ImageVector,
    val badge: String,
)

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

    val slides = listOf(
        OnboardingSlide(
            title = "إدارة الجدول والحصص",
            subtitle = "نظّم جدولك الأسبوعي من السبت إلى الجمعة مع تصفية فورية حسب الصف الدراسي وحالة الحصة.",
            highlights = listOf(
                "تقويم أسبوعي RTL من السبت إلى الجمعة",
                "تمييز بصري واضح للصفوف الثلاثة",
                "متابعة الحصص القادمة والمكتملة والاستثنائية",
            ),
            icon = Icons.Outlined.CalendarMonth,
            badge = "الخطوة 1 من 3",
        ),
        OnboardingSlide(
            title = "تسجيل الحضور بـ QR",
            subtitle = "سجّل حضور طلابك خلال ثوانٍ عبر مسح رمز QR أو التبديل اليدوي السريع مع عداد فوري.",
            highlights = listOf(
                "بطاقة QR مخصصة لكل طالب ومجموعة",
                "تحديث لحظي لعدادات الحاضر والغائب والمتأخر",
                "إنشاء حصص تعويضية مباشرة من الحصص الفائتة",
            ),
            icon = Icons.Outlined.QrCodeScanner,
            badge = "الخطوة 2 من 3",
        ),
        OnboardingSlide(
            title = "متابعة المالية والاشتراكات",
            subtitle = "راقب التحصيل الشهري، المتأخرات، وحالة اشتراك كل طالب بلمسة واحدة من أي جهاز.",
            highlights = listOf(
                "ملخص فوري للمبالغ المحصّلة والمعلقة والمتأخرة",
                "تسجيل الدفع بنقرة واحدة مع توثيق فوري",
                "إحصائيات واضحة لنسب الحضور والإيرادات",
            ),
            icon = Icons.Outlined.AccountBalanceWallet,
            badge = "الخطوة 3 من 3",
        ),
    )

    val slideAccents = listOf(
        MoallemTheme.colors.gradeOne,
        MoallemTheme.colors.gradeTwo,
        MoallemTheme.colors.gradeThree,
    )

    val activeSlide = slides[uiState.currentStep.coerceIn(0, slides.lastIndex)]
    val activeAccent = slideAccents[uiState.currentStep.coerceIn(0, slideAccents.lastIndex)]

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val isDesktop = maxWidth >= 840.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isDesktop) 40.dp else 20.dp, vertical = 16.dp),
        ) {
            // Top bar with brand mark, theme toggle, and skip action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(Res.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = stringResource(
                                if (isDarkTheme) Res.string.toggle_theme_light else Res.string.toggle_theme_dark,
                            ),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!uiState.isLastStep) {
                        TextButton(onClick = viewModel::skip) {
                            Text(
                                text = stringResource(Res.string.action_skip),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isDesktop) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MoallemTheme.colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .widthIn(max = 980.dp)
                            .fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(32.dp),
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OnboardingVisualCard(
                                slide = activeSlide,
                                accent = activeAccent,
                                modifier = Modifier.weight(1f),
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                            ) {
                                OnboardingCopySection(
                                    slide = activeSlide,
                                    accent = activeAccent,
                                )
                                OnboardingStepDots(
                                    currentStep = uiState.currentStep,
                                    totalSteps = uiState.totalSteps,
                                    accent = activeAccent,
                                    onSelectStep = viewModel::goToStep,
                                )
                                OnboardingActionsRow(
                                    uiState = uiState,
                                    onPrevious = viewModel::previousStep,
                                    onNext = viewModel::nextStep,
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    OnboardingVisualCard(
                        slide = activeSlide,
                        accent = activeAccent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OnboardingCopySection(
                        slide = activeSlide,
                        accent = activeAccent,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OnboardingStepDots(
                        currentStep = uiState.currentStep,
                        totalSteps = uiState.totalSteps,
                        accent = activeAccent,
                        onSelectStep = viewModel::goToStep,
                    )
                    OnboardingActionsRow(
                        uiState = uiState,
                        onPrevious = viewModel::previousStep,
                        onNext = viewModel::nextStep,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingVisualCard(
    slide: OnboardingSlide,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MoallemTheme.colors.surfaceContainerLow,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = slide.icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(34.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                slide.highlights.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingCopySection(
    slide: OnboardingSlide,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.14f),
        ) {
            Text(
                text = slide.badge,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
        Text(
            text = slide.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = slide.subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnboardingStepDots(
    currentStep: Int,
    totalSteps: Int,
    accent: Color,
    onSelectStep: (Int) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(totalSteps) { index ->
            val isActive = index == currentStep
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(if (isActive) 28.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    )
                    .clickable { onSelectStep(index) },
            )
        }
    }
}

@Composable
private fun OnboardingActionsRow(
    uiState: OnboardingUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!uiState.isFirstStep) {
            OutlinedButton(
                onClick = onPrevious,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(Res.string.action_previous),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        Button(
            onClick = onNext,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(if (uiState.isFirstStep) 1f else 1.5f),
        ) {
            Text(
                text = stringResource(
                    if (uiState.isLastStep) Res.string.action_start_now else Res.string.action_next,
                ),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
