package com.moalim.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.moalim.app.ui.auth.AuthScreen
import com.moalim.app.ui.onboarding.OnboardingScreen
import com.moalim.app.ui.onboarding.SplashScreen
import com.moalim.app.ui.shell.MoallemShell
import com.moalim.app.ui.theme.MoallemTheme
import com.moalim.app.ui.theme.ProvideAppLocale
import com.moalim.app.ui.theme.ThemeViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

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

    // Keep NavControllers above ProvideAppLocale so switching language keeps the active screen intact.
    val rootNavController = rememberNavController()
    val shellNavController = rememberNavController()
    val startDestination: Any = remember {
        if (sessionRepository.sessionState.value.isAuthenticated) {
            MainShellRoute
        } else {
            SplashRoute
        }
    }

    ProvideAppLocale(language = appLanguage) {
        MoallemTheme(
            darkTheme = themeUiState.isDarkTheme,
            layoutDirection = appLanguage.layoutDirection,
        ) {
            NavHost(
                navController = rootNavController,
                startDestination = startDestination,
            ) {
                composable<SplashRoute> {
                    SplashScreen(
                        isDarkTheme = themeUiState.isDarkTheme,
                        onToggleTheme = themeViewModel::toggleTheme,
                        onContinue = {
                            val current = sessionRepository.sessionState.value
                            val nextDestination: Any = when {
                                current.isAuthenticated -> MainShellRoute
                                current.hasCompletedOnboarding -> AuthRoute
                                else -> OnboardingRoute
                            }
                            rootNavController.navigate(nextDestination) {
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
                        navController = shellNavController,
                        onSignOut = {
                            sessionRepository.signOut()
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
