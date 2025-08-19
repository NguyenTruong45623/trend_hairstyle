package mfa.ai.trend_hairstyles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import mfa.ai.trend_hairstyles.ui.navigation.ClothesNavGraph
import mfa.ai.trend_hairstyles.ui.navigation.ClothesScreens

import mfa.ai.trend_hairstyles.ui.theme.TrendTraditionalClothesTheme

@Composable
fun AppWithBackHandler() {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    val mainScreens = listOf(
        ClothesScreens.AI_GENERATE,
        ClothesScreens.HISTORY,
        ClothesScreens.SETTING
    )

    val context = LocalContext.current
    BackHandler(enabled = (currentRoute in mainScreens)) {
        (context as ComponentActivity).finish()
    }
    ClothesNavGraph(navController = navController)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrendTraditionalClothesTheme {
                AppWithBackHandler()
            }
        }
    }
}

