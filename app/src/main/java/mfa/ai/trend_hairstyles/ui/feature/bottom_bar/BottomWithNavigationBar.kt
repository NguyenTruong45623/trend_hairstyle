package mfa.ai.trend_hairstyles.ui.feature.bottom_bar

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import mfa.ai.trend_hairstyles.R
import mfa.ai.trend_hairstyles.ui.navigation.ClothesScreens

@Composable
fun ClotheTraditionalNavigationBar(
    navController: NavHostController,
    currentScreen: String
) {
    val items = listOf(NavigationItem.History, NavigationItem.AiGenerate, NavigationItem.Setting)


    NavigationBar(
        windowInsets = NavigationBarDefaults.windowInsets,
        modifier = Modifier
            .shadow(8.dp, shape = RoundedCornerShape(25.dp)),
        tonalElevation = 8.dp,
        containerColor = MaterialTheme.colorScheme.onError
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentScreen == item.route,
                onClick = {
                    if (currentScreen != item.route) {
                        navController.navigate(item.route) {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(ClothesScreens.AI_GENERATE) {
                                saveState = true
                            }
                        }
                    }

                },
                icon = {
                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = stringResource(id = item.title)
                    )
                },
                label = {
                    Text(text = stringResource(id = item.title))
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
fun BottomWithNavigationBar(
    navController: NavHostController,
    currentScreen: String,
    content: @Composable () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            ClotheTraditionalNavigationBar(
                navController = navController,
                currentScreen = currentScreen
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            content()
        }
    }
}

sealed class NavigationItem(
    var route: String,
    @DrawableRes var icon: Int,
    @StringRes var title: Int
) {
    object History :NavigationItem(ClothesScreens.HISTORY, R.drawable.outline_access_time_24, R.string.history)
    object AiGenerate : NavigationItem(ClothesScreens.AI_GENERATE, R.drawable.outline_auto_awesome_24, R.string.generate)
    object Setting : NavigationItem(ClothesScreens.SETTING, R.drawable.outline_settings_24, R.string.setting)
}