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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.ui.theme.MoallemTheme
import org.koin.compose.viewmodel.koinViewModel

private data class OnboardingSlide(
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val highlights: List<String>,
    val icon: ImageVector,
)

/**
 * Onboarding Screen aligned with Stitch (`node_9212315435598553663` & `node_8027804090149025241`):
 * numbered top step pills, Stitch surface cards, grade-colored highlight tiles, and crisp footer nav.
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

    val slides = listOf(
        OnboardingSlide(
            shortTitle = "الجدول والحصص",
            title = "إدارة الجدول والحصص بوضوح تام",
            subtitle = "نظّم جدولك الشهري والأسبوعي واليومي من السبت إلى الجمعة مع تصفية فورية حسب المرحلة والمجموعة وحالة الحصة.",
            highlights = listOf(
                "تقويم شهري وأسبوعي ويومي RTL من السبت إلى الجمعة",
                "تمييز لوني واضح للصفوف الثلاثة (أولى، ثانية، ثالثة ثانوي)",
                "إدارة الحصص الأساسية والاستثنائية والتعويضية بمرونة",
            ),
            icon = Icons.Outlined.CalendarMonth,
        ),
        OnboardingSlide(
            shortTitle = "الحضور بـ QR",
            title = "تسجيل الحضور بـ QR خلال ثوانٍ",
            subtitle = "امسح بطاقة QR الخاصة بكل طالب أو سجّل الحضور والغياب والتأخير بنقرة واحدة مع عدادات لحظية.",
            highlights = listOf(
                "بطاقة QR تلقائية لكل طالب مرتبطة بمجموعته وصفه",
                "تحديث فوري لعدادات الحاضر والغائب والمتأخر",
                "إنشاء حصص تعويضية مباشرة من الحصص الفائتة أو الملغاة",
            ),
            icon = Icons.Outlined.QrCodeScanner,
        ),
        OnboardingSlide(
            shortTitle = "المالية والتقارير",
            title = "متابعة الاشتراكات والتقارير الشهرية",
            subtitle = "راقب المبالغ المحصّلة والمعلقة والمتأخرة وسجّل الدفعات بنقرة واحدة مع إحصائيات حية.",
            highlights = listOf(
                "لوحة مؤشرات مالية شهرية واضحة في الوضع الليلي والنهاري",
                "تسجيل الدفع بنقرة واحدة مع إيصال وتاريخ فوري",
                "تقارير حضور وإيرادات تفصيلية لكل صف ومجموعة",
            ),
            icon = Icons.Outlined.AccountBalanceWallet,
        ),
    )

    val slideAccents = listOf(
        Triple(MoallemTheme.colors.gradeOne, MoallemTheme.colors.gradeOneContainer, MoallemTheme.colors.onGradeOneContainer),
        Triple(MoallemTheme.colors.gradeTwo, MoallemTheme.colors.gradeTwoContainer, MoallemTheme.colors.onGradeTwoContainer),
        Triple(MoallemTheme.colors.gradeThree, MoallemTheme.colors.gradeThreeContainer, MoallemTheme.colors.onGradeThreeContainer),
    )

    val activeIndex = uiState.currentStep.coerceIn(0, slides.lastIndex)
    val activeSlide = slides[activeIndex]
    val (accent, accentContainer, onAccentContainer) = slideAccents[activeIndex]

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
                .padding(horizontal = if (isDesktop) 32.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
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
                    Column {
                        Text(
                            text = "مُعلّم — إعداد مساحة العمل",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "الخطوة ${activeIndex + 1} من ${slides.size} • ${activeSlide.shortTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StitchThemePillButton(
                        isDarkTheme = isDarkTheme,
                        onClick = onToggleTheme,
                    )
                    if (!uiState.isLastStep) {
                        TextButton(onClick = viewModel::skip) {
                            Text(
                                text = "تخطي الآن",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Center Stepper + Content Card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 920.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Stitch Numbered Step Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    slides.forEachIndexed { index, slide ->
                        val isCurrent = index == activeIndex
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MoallemTheme.colors.surfaceContainerLowest,
                            border = BorderStroke(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.goToStep(index) },
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(if (isCurrent) RoundedCornerShape(8.dp) else CircleShape)
                                        .background(
                                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MoallemTheme.colors.surfaceContainer,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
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
                                Text(
                                    text = slide.shortTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Main Content Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MoallemTheme.colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(if (isDesktop) 28.dp else 18.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accentContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = activeSlide.icon,
                                    contentDescription = null,
                                    tint = onAccentContainer,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = activeSlide.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = activeSlide.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activeSlide.highlights.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MoallemTheme.colors.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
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
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("السابق", style = MaterialTheme.typography.labelLarge)
                                }
                            } else {
                                Spacer(modifier = Modifier.height(1.dp))
                            }

                            Button(
                                onClick = viewModel::nextStep,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = if (uiState.isLastStep) "ابدأ الآن" else "التالي",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "يمكنك تعديل جميع هذه الإعدادات في أي وقت من صفحة الإعدادات",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
