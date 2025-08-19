package mfa.ai.trend_hairstyles.ui.navigation

import androidx.navigation.NavHostController
import mfa.ai.trend_hairstyles.ui.navigation.ClothesScreens.RESULT
import mfa.ai.trend_hairstyles.ui.navigation.DestinationsArgs.ID

object ClothesScreens {
    const val ON_BOARD = "onboard"
    const val AI_GENERATE = "ai_generate"
    const val HISTORY = "history"
    const val RESULT = "result"
    const val SETTING = "setting"
    const val BOTTOM_BAR = "bottom_bar"
}

object DestinationsArgs {
    const val ID = "id"
}

object ClothesDestinations {
    const val RESULT_HISTORY_ROUTE = "$RESULT?$ID={$ID}"
}

class ClothesNavigation(private val navController: NavHostController) {

    fun navigateAiGenerate() {
        navController.navigate(ClothesScreens.AI_GENERATE){
            launchSingleTop = true
            popUpTo(ClothesScreens.ON_BOARD){
                inclusive = true
            }
        }
    }

    fun navigateToHistory() {
        navController.navigate(ClothesScreens.HISTORY){
            launchSingleTop = true
        }
    }

    fun navigateToResult() {
        navController.navigate(ClothesScreens.RESULT){
            launchSingleTop = true
        }
    }

    fun navigateToShare() {
        navController.navigate(ClothesScreens.SETTING){
            launchSingleTop = true
        }
    }

    fun navigateToBottomBar() {
        navController.navigate(ClothesScreens.BOTTOM_BAR){
            launchSingleTop = true
        }
    }

    fun navigateToBackStack() {
        navController.popBackStack(
            route = navController.currentBackStackEntry?.destination?.route ?: "",
            inclusive = true
        )
    }

    fun navigateToResult(id: Int) {
        navController.navigate("$RESULT?$ID=$id"){
            launchSingleTop = true
        }
    }
}