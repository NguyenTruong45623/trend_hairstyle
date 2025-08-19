package mfa.ai.trend_hairstyles.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import mfa.ai.trend_hairstyles.ui.feature.ai_generate.AiGenerateImage
import mfa.ai.trend_hairstyles.ui.feature.ai_generate.result.ResultScreen
import mfa.ai.trend_hairstyles.ui.feature.bottom_bar.BottomWithNavigationBar
import mfa.ai.trend_hairstyles.ui.feature.history.HistoryScreen
import mfa.ai.trend_hairstyles.ui.feature.onboard.OnBoardScreen
import mfa.ai.trend_hairstyles.ui.feature.setting.SettingScreen
import mfa.ai.trend_hairstyles.ui.navigation.ClothesDestinations.RESULT_HISTORY_ROUTE
import mfa.ai.trend_hairstyles.ui.navigation.DestinationsArgs.ID


@Composable
fun ClothesNavGraph(
    modifier: Modifier = Modifier,
    startDestination: String = ClothesScreens.ON_BOARD,
    navController: NavHostController = rememberNavController(),
    navActions: ClothesNavigation = remember(navController) {
        ClothesNavigation(navController)
    }
) {
    val currentNavBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentNavBackStackEntry?.destination?.route ?: startDestination

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(ClothesScreens.ON_BOARD) {
            OnBoardScreen(
                navigateAiGenerate = { navActions.navigateAiGenerate() }
            )
        }

        composable(ClothesScreens.AI_GENERATE) {
            BottomWithNavigationBar(
                navController = navController,
                currentScreen = currentRoute,
            ) {
                AiGenerateImage(
                    navigateToResult = {navActions.navigateToResult(it) }
                )
            }
        }

        composable(ClothesScreens.SETTING) {
            BottomWithNavigationBar(
                navController = navController,
                currentScreen = currentRoute,
            ) {
                SettingScreen()
            }
        }

        composable(ClothesScreens.HISTORY) {
            BottomWithNavigationBar(
                navController = navController,
                currentScreen = currentRoute,
            ) {
                HistoryScreen(
                    navigateToResult = { navActions.navigateToResult(it) }
                )
            }
        }

        composable(
            RESULT_HISTORY_ROUTE,
            arguments = listOf(
                navArgument(ID) { type = NavType.IntType }
            )
        ) {
            val id = it.arguments?.getInt(ID)
            ResultScreen(
                id = id ?: -1,
                navigateToBack = { navActions.navigateToBackStack() }
            )
        }
    }
}