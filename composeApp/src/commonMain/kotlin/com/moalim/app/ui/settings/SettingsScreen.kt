package com.moalim.app.ui.settings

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.data.preferences.AppLanguage
import com.moalim.app.ui.components.MoallemDropdown
import com.moalim.app.ui.components.StitchStatusPill
import com.moalim.app.ui.components.SupportedGradesPicker
import com.moalim.app.ui.theme.MoallemPalette
import com.moalim.app.ui.theme.MoallemTheme
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.auth_sign_out
import moalim.composeapp.generated.resources.settings_appearance_title
import moalim.composeapp.generated.resources.settings_currency
import moalim.composeapp.generated.resources.settings_currency_aed
import moalim.composeapp.generated.resources.settings_currency_egp
import moalim.composeapp.generated.resources.settings_currency_sar
import moalim.composeapp.generated.resources.settings_default_duration
import moalim.composeapp.generated.resources.settings_defaults_title
import moalim.composeapp.generated.resources.settings_duration_120
import moalim.composeapp.generated.resources.settings_duration_60
import moalim.composeapp.generated.resources.settings_duration_90
import moalim.composeapp.generated.resources.settings_heading
import moalim.composeapp.generated.resources.settings_language_ar_desc
import moalim.composeapp.generated.resources.settings_language_ar_title
import moalim.composeapp.generated.resources.settings_language_en_desc
import moalim.composeapp.generated.resources.settings_language_en_title
import moalim.composeapp.generated.resources.settings_language_title
import moalim.composeapp.generated.resources.settings_notifications_title
import moalim.composeapp.generated.resources.settings_overdue_desc
import moalim.composeapp.generated.resources.settings_overdue_title
import moalim.composeapp.generated.resources.settings_profile_name
import moalim.composeapp.generated.resources.settings_profile_phone
import moalim.composeapp.generated.resources.settings_profile_subject
import moalim.composeapp.generated.resources.settings_profile_title
import moalim.composeapp.generated.resources.settings_qr_audio_desc
import moalim.composeapp.generated.resources.settings_qr_audio_title
import moalim.composeapp.generated.resources.settings_reminder_15_desc
import moalim.composeapp.generated.resources.settings_reminder_15_title
import moalim.composeapp.generated.resources.settings_save_changes
import moalim.composeapp.generated.resources.settings_saved_banner
import moalim.composeapp.generated.resources.settings_subtitle
import moalim.composeapp.generated.resources.settings_theme_dark_desc
import moalim.composeapp.generated.resources.settings_theme_light_desc
import moalim.composeapp.generated.resources.theme_dark_short
import moalim.composeapp.generated.resources.theme_light_short
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Settings Screen matched 1:1 to Stitch (`node_3779769781692359544` Desktop & `node_7047684218581894992` Mobile):
 * - Header with Save Changes CTA (`حفظ التغييرات`) & green saved confirmation banner
 * - Section 1: 2-Card Interactive Appearance Selector (الوضع النهاري vs الوضع الليلي) synced to `moallem_theme`
 * - Section 2: Editable Teacher Profile & Identity (3-col grid on Desktop: Name, Primary Subject, Phone)
 * - Section 3: 2-Column Desktop split (`تفضيلات الحصص` duration/currency dropdowns + `التنبيهات` toggles & Sign Out).
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onSignOut: (() -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeSource by viewModel.themeSource.collectAsStateWithLifecycle()

    LaunchedEffect(themeSource) {
        viewModel.refresh()
    }

    val durationLabels = mapOf(
        60 to stringResource(Res.string.settings_duration_60),
        90 to stringResource(Res.string.settings_duration_90),
        120 to stringResource(Res.string.settings_duration_120),
    )
    val currencyLabels = mapOf(
        "ج.م" to stringResource(Res.string.settings_currency_egp),
        "ر.س" to stringResource(Res.string.settings_currency_sar),
        "د.إ" to stringResource(Res.string.settings_currency_aed),
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isDesktop = maxWidth >= 900.dp

        Column(
            modifier = Modifier
                .widthIn(max = 1024.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isDesktop) 24.dp else 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Stitch Header + Primary Save Changes CTA
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.settings_heading),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.settings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = viewModel::saveChanges,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(Res.string.settings_save_changes),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(Res.string.settings_heading),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(Res.string.settings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = viewModel::saveChanges,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(Res.string.settings_save_changes),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Stitch Green Saved Banner (`#settings-saved-banner`)
            if (uiState.showSavedBanner) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MoallemTheme.colors.successContainer,
                    border = BorderStroke(1.dp, MoallemTheme.colors.success.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MoallemTheme.colors.onSuccessContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(Res.string.settings_saved_banner),
                            style = MaterialTheme.typography.labelMedium,
                            color = MoallemTheme.colors.onSuccessContainer,
                        )
                    }
                }
            }

            // Section 1: Stitch 2-Card Appearance Picker
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = stringResource(Res.string.settings_appearance_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        StitchStatusPill(
                            label = stringResource(
                                if (uiState.isDarkTheme) Res.string.theme_dark_short else Res.string.theme_light_short,
                            ),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (isDesktop) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ThemeModeCard(
                                title = stringResource(Res.string.theme_dark_short),
                                subtitle = stringResource(Res.string.settings_theme_dark_desc),
                                icon = Icons.Outlined.DarkMode,
                                previewBg = MoallemPalette.DarkBackground,
                                previewIconTint = MoallemPalette.DarkPrimary,
                                selected = uiState.isDarkTheme,
                                onClick = { viewModel.setDarkTheme(true) },
                                modifier = Modifier.weight(1f),
                            )
                            ThemeModeCard(
                                title = stringResource(Res.string.theme_light_short),
                                subtitle = stringResource(Res.string.settings_theme_light_desc),
                                icon = Icons.Outlined.LightMode,
                                previewBg = MoallemPalette.LightSurfaceContainerLowest,
                                previewIconTint = MoallemPalette.LightPrimary,
                                selected = !uiState.isDarkTheme,
                                onClick = { viewModel.setDarkTheme(false) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        ThemeModeCard(
                            title = stringResource(Res.string.theme_dark_short),
                            subtitle = stringResource(Res.string.settings_theme_dark_desc),
                            icon = Icons.Outlined.DarkMode,
                            previewBg = MoallemPalette.DarkBackground,
                            previewIconTint = MoallemPalette.DarkPrimary,
                            selected = uiState.isDarkTheme,
                            onClick = { viewModel.setDarkTheme(true) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ThemeModeCard(
                            title = stringResource(Res.string.theme_light_short),
                            subtitle = stringResource(Res.string.settings_theme_light_desc),
                            icon = Icons.Outlined.LightMode,
                            previewBg = MoallemPalette.LightSurfaceContainerLowest,
                            previewIconTint = MoallemPalette.LightPrimary,
                            selected = !uiState.isDarkTheme,
                            onClick = { viewModel.setDarkTheme(false) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Section 1B: Language & Layout Direction Picker (العربية RTL vs English LTR)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = stringResource(Res.string.settings_language_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        StitchStatusPill(
                            label = uiState.language.nativeLabel,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (isDesktop) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ThemeModeCard(
                                title = stringResource(Res.string.settings_language_ar_title),
                                subtitle = stringResource(Res.string.settings_language_ar_desc),
                                icon = Icons.Outlined.Language,
                                previewBg = MaterialTheme.colorScheme.primaryContainer,
                                previewIconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                                selected = uiState.language == AppLanguage.ARABIC,
                                onClick = { viewModel.setLanguage(AppLanguage.ARABIC) },
                                modifier = Modifier.weight(1f),
                            )
                            ThemeModeCard(
                                title = stringResource(Res.string.settings_language_en_title),
                                subtitle = stringResource(Res.string.settings_language_en_desc),
                                icon = Icons.Outlined.Language,
                                previewBg = MoallemTheme.colors.surfaceContainerLow,
                                previewIconTint = MaterialTheme.colorScheme.primary,
                                selected = uiState.language == AppLanguage.ENGLISH,
                                onClick = { viewModel.setLanguage(AppLanguage.ENGLISH) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        ThemeModeCard(
                            title = stringResource(Res.string.settings_language_ar_title),
                            subtitle = stringResource(Res.string.settings_language_ar_desc),
                            icon = Icons.Outlined.Language,
                            previewBg = MaterialTheme.colorScheme.primaryContainer,
                            previewIconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            selected = uiState.language == AppLanguage.ARABIC,
                            onClick = { viewModel.setLanguage(AppLanguage.ARABIC) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ThemeModeCard(
                            title = stringResource(Res.string.settings_language_en_title),
                            subtitle = stringResource(Res.string.settings_language_en_desc),
                            icon = Icons.Outlined.Language,
                            previewBg = MoallemTheme.colors.surfaceContainerLow,
                            previewIconTint = MaterialTheme.colorScheme.primary,
                            selected = uiState.language == AppLanguage.ENGLISH,
                            onClick = { viewModel.setLanguage(AppLanguage.ENGLISH) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Section 2: Editable Supported Education Stages & Grades
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = "المراحل والصفوف الدراسية المدعومة",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        StitchStatusPill(
                            label = "${uiState.supportedGrades.size} صفوف",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "يمكنك اختيار وتعديل المراحل الدراسية (ابتدائي، إعدادي، ثانوي) في أي وقت، وستظهر تلقائيًا في المجموعات والطلاب والجدول.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    SupportedGradesPicker(
                        selectedGrades = uiState.supportedGrades,
                        onToggleGrade = viewModel::toggleSupportedGrade,
                        onToggleStage = viewModel::toggleSupportedStage,
                    )
                }
            }

            // Section 3: Editable Teacher Profile & Identity (3-Col Desktop Grid)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MoallemTheme.colors.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(Res.string.settings_profile_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (isDesktop) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = uiState.teacherName,
                                onValueChange = viewModel::onTeacherNameChange,
                                label = { Text(stringResource(Res.string.settings_profile_name)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = uiState.teacherSubject,
                                onValueChange = viewModel::onTeacherSubjectChange,
                                label = { Text(stringResource(Res.string.settings_profile_subject)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = uiState.teacherIdentifier,
                                onValueChange = viewModel::onTeacherIdentifierChange,
                                label = { Text(stringResource(Res.string.settings_profile_phone)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        OutlinedTextField(
                            value = uiState.teacherName,
                            onValueChange = viewModel::onTeacherNameChange,
                            label = { Text(stringResource(Res.string.settings_profile_name)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = uiState.teacherSubject,
                            onValueChange = viewModel::onTeacherSubjectChange,
                            label = { Text(stringResource(Res.string.settings_profile_subject)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = uiState.teacherIdentifier,
                            onValueChange = viewModel::onTeacherIdentifierChange,
                            label = { Text(stringResource(Res.string.settings_profile_phone)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Section 3: Stitch 2-Column Split (Session Defaults + Notifications & Sign Out)
            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    SessionDefaultsCard(
                        uiState = uiState,
                        durationLabels = durationLabels,
                        currencyLabels = currencyLabels,
                        onSelectDuration = viewModel::onDefaultDurationSelected,
                        onSelectCurrency = viewModel::onCurrencySelected,
                        modifier = Modifier.weight(1f),
                    )
                    NotificationsAndAccountCard(
                        uiState = uiState,
                        onClassRemindersChange = viewModel::setClassRemindersEnabled,
                        onOverdueAlertsChange = viewModel::setOverdueAlertsEnabled,
                        onQrAudioChange = viewModel::setQrAudioFeedbackEnabled,
                        onSignOut = onSignOut,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                SessionDefaultsCard(
                    uiState = uiState,
                    durationLabels = durationLabels,
                    currencyLabels = currencyLabels,
                    onSelectDuration = viewModel::onDefaultDurationSelected,
                    onSelectCurrency = viewModel::onCurrencySelected,
                    modifier = Modifier.fillMaxWidth(),
                )
                NotificationsAndAccountCard(
                    uiState = uiState,
                    onClassRemindersChange = viewModel::setClassRemindersEnabled,
                    onOverdueAlertsChange = viewModel::setOverdueAlertsEnabled,
                    onQrAudioChange = viewModel::setQrAudioFeedbackEnabled,
                    onSignOut = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SessionDefaultsCard(
    uiState: SettingsUiState,
    durationLabels: Map<Int, String>,
    currencyLabels: Map<String, String>,
    onSelectDuration: (Int) -> Unit,
    onSelectCurrency: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(Res.string.settings_defaults_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            MoallemDropdown(
                label = stringResource(Res.string.settings_default_duration),
                options = SettingsUiState.DURATION_OPTIONS,
                selectedOption = uiState.defaultDurationMinutes,
                optionLabel = { durationLabels[it] ?: "$it" },
                onOptionSelected = onSelectDuration,
            )

            MoallemDropdown(
                label = stringResource(Res.string.settings_currency),
                options = SettingsUiState.CURRENCY_OPTIONS,
                selectedOption = uiState.currencyCode,
                optionLabel = { currencyLabels[it] ?: it },
                onOptionSelected = onSelectCurrency,
            )
        }
    }
}

@Composable
private fun NotificationsAndAccountCard(
    uiState: SettingsUiState,
    onClassRemindersChange: (Boolean) -> Unit,
    onOverdueAlertsChange: (Boolean) -> Unit,
    onQrAudioChange: (Boolean) -> Unit,
    onSignOut: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MoallemTheme.colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = stringResource(Res.string.settings_notifications_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SettingsToggleRow(
                icon = Icons.Outlined.NotificationsActive,
                title = stringResource(Res.string.settings_reminder_15_title),
                subtitle = stringResource(Res.string.settings_reminder_15_desc),
                checked = uiState.classRemindersEnabled,
                onCheckedChange = onClassRemindersChange,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            SettingsToggleRow(
                icon = Icons.Outlined.Payments,
                title = stringResource(Res.string.settings_overdue_title),
                subtitle = stringResource(Res.string.settings_overdue_desc),
                checked = uiState.overdueAlertsEnabled,
                onCheckedChange = onOverdueAlertsChange,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            SettingsToggleRow(
                icon = Icons.Outlined.QrCodeScanner,
                title = stringResource(Res.string.settings_qr_audio_title),
                subtitle = stringResource(Res.string.settings_qr_audio_desc),
                checked = uiState.qrAudioFeedbackEnabled,
                onCheckedChange = onQrAudioChange,
            )

            if (onSignOut != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSignOut)
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(Res.string.auth_sign_out),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    previewBg: Color,
    previewIconTint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MoallemTheme.colors.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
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
                    color = previewBg,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = previewIconTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Icon(
                imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
