package com.moalim.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.moalim.app.data.repository.LanguageRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.navigation.AuthRoute
import com.moalim.app.navigation.MainShellRoute
import com.moalim.app.navigation.OnboardingRoute
import com.moalim.app.navigation.SplashRoute
import com.moalim.app.navigation.TopLevelDestination
import com.moalim.app.ui.auth.AuthScreen
import com.moalim.app.ui.onboarding.OnboardingScreen
import com.moalim.app.ui.onboarding.SplashScreen
import com.moalim.app.ui.shell.MoallemShell
import com.moalim.app.ui.theme.MoallemTheme
import com.moalim.app.ui.theme.ProvideAppLocale
import com.moalim.app.ui.theme.ThemeViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private enum class RootStage {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN_SHELL,
    ;

    fun toRoute(): Any = when (this) {
        SPLASH -> SplashRoute
        ONBOARDING -> OnboardingRoute
        AUTH -> AuthRoute
        MAIN_SHELL -> MainShellRoute
    }
}

@Composable
fun App(
    onThemeChanged: (isDarkTheme: Boolean) -> Unit = {},
    themeViewModel: ThemeViewModel = koinViewModel(),
    sessionRepository: SessionRepository = koinInject(),
    languageRepository: LanguageRepository = koinInject(),
) {
    val themeUiState by themeViewModel.uiState.collectAsStateWithLifecycle()
    val sessionState by sessionRepository.sessionState.collectAsStateWithLifecycle()
    val appLanguage by languageRepository.language.collectAsStateWithLifecycle()

    LaunchedEffect(themeUiState.isDarkTheme) {
        onThemeChanged(themeUiState.isDarkTheme)
    }

    // Track lightweight route state above ProvideAppLocale so switching language recreates fresh
    // NavControllers cleanly (avoiding ViewModelStore-after-setGraph crashes) while staying on the active screen.
    var currentRootStage by rememberSaveable {
        mutableStateOf(
            if (sessionRepository.sessionState.value.isAuthenticated) {
                RootStage.MAIN_SHELL
            } else {
                RootStage.SPLASH
            },
        )
    }
    var currentShellDestination by rememberSaveable {
        mutableStateOf(TopLevelDestination.SCHEDULE)
    }

    ProvideAppLocale(language = appLanguage) {
        MoallemTheme(
            darkTheme = themeUiState.isDarkTheme,
            layoutDirection = appLanguage.layoutDirection,
        ) {
            val rootNavController = rememberNavController()

            NavHost(
                navController = rootNavController,
                startDestination = currentRootStage.toRoute(),
            ) {
                composable<SplashRoute> {
                    SplashScreen(
                        isDarkTheme = themeUiState.isDarkTheme,
                        onToggleTheme = themeViewModel::toggleTheme,
                        onContinue = {
                            val current = sessionRepository.sessionState.value
                            val nextStage = when {
                                current.isAuthenticated -> RootStage.MAIN_SHELL
                                current.hasCompletedOnboarding -> RootStage.AUTH
                                else -> RootStage.ONBOARDING
                            }
                            currentRootStage = nextStage
                            rootNavController.navigate(nextStage.toRoute()) {
                                popUpTo<SplashRoute> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable<OnboardingRoute> {
                    OnboardingScreen(
                        isDarkTheme = themeUiState.isDarkTheme,
                        onToggleTheme = themeViewModel::toggleTheme,
                        onCompleted = {
                            currentRootStage = RootStage.AUTH
                            rootNavController.navigate(AuthRoute) {
                                popUpTo<OnboardingRoute> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable<AuthRoute> {
                    AuthScreen(
                        isDarkTheme = themeUiState.isDarkTheme,
                        onToggleTheme = themeViewModel::toggleTheme,
                        onAuthenticated = {
                            currentRootStage = RootStage.MAIN_SHELL
                            currentShellDestination = TopLevelDestination.SCHEDULE
                            rootNavController.navigate(MainShellRoute) {
                                popUpTo<AuthRoute> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable<MainShellRoute> {
                    MoallemShell(
                        isDarkTheme = themeUiState.isDarkTheme,
                        onToggleTheme = themeViewModel::toggleTheme,
                        teacherBadgeText = sessionState.teacherProfile?.badgeLabel,
                        initialDestination = currentShellDestination,
                        onDestinationChanged = { dest -> currentShellDestination = dest },
                        onSignOut = {
                            sessionRepository.signOut()
                            currentRootStage = RootStage.AUTH
                            currentShellDestination = TopLevelDestination.SCHEDULE
                            rootNavController.navigate(AuthRoute) {
                                popUpTo<MainShellRoute> { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }
            }
        }
    }
}
