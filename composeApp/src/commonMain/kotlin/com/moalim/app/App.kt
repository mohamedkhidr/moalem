package com.moalim.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.moalim.app.navigation.DetailsRoute
import com.moalim.app.navigation.HomeRoute
import com.moalim.app.ui.screens.DetailsScreen
import com.moalim.app.ui.screens.HomeScreen
import com.moalim.app.ui.theme.MoalimTheme

@Composable
fun App() {
    MoalimTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = HomeRoute,
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onOpenDetails = { title, platformName ->
                        navController.navigate(
                            DetailsRoute(
                                title = title,
                                platformName = platformName,
                            ),
                        )
                    },
                )
            }
            composable<DetailsRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<DetailsRoute>()
                DetailsScreen(
                    title = route.title,
                    platformName = route.platformName,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
