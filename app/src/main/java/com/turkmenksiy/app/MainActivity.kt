package com.turkmenksiy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.turkmenksiy.app.navigation.Routes
import com.turkmenksiy.app.ui.screens.GameScreen
import com.turkmenksiy.app.ui.screens.HomeScreen
import com.turkmenksiy.app.ui.screens.PlaceholderScreen
import com.turkmenksiy.app.ui.theme.TurkmenksiyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TurkmenksiyTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenCategories = { navController.navigate("game") },
                onOpenCollection = { navController.navigate(Routes.COLLECTION) },
                onOpenDaily = { navController.navigate(Routes.DAILY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable("game") {
            GameScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CATEGORIES) { PlaceholderScreen("Категории") }
        composable(Routes.COLLECTION) { PlaceholderScreen("Моя коллекция") }
        composable(Routes.DAILY) { PlaceholderScreen("Ежедневное задание") }
        composable(Routes.SETTINGS) { PlaceholderScreen("Настройки") }
    }
}
