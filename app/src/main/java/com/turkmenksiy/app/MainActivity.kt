package com.turkmenksiy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.turkmenksiy.app.data.CatalogPainting
import com.turkmenksiy.app.navigation.Routes
import com.turkmenksiy.app.ui.screens.*
import com.turkmenksiy.app.ui.theme.TurkmenksiyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TurkmenksiyTheme {
                Surface(Modifier.fillMaxSize()) { AppNavigation() }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    var currentPainting by remember { mutableStateOf<CatalogPainting?>(null) }

    NavHost(nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenCategories = { nav.navigate("categories") },
                onOpenCollection = { nav.navigate(Routes.COLLECTION) },
                onOpenDaily = { nav.navigate(Routes.DAILY) },
                onOpenSettings = { nav.navigate(Routes.SETTINGS) }
            )
        }
        composable("categories") {
            CategoriesScreen(
                onBack = { nav.popBackStack() },
                onOpenCategory = { cat -> nav.navigate("category/$cat") }
            )
        }
        composable("category/{id}") { back ->
            val id = back.arguments?.getString("id") ?: ""
            CategoryDetailScreen(
                categoryId = id,
                onBack = { nav.popBackStack() },
                onOpenPainting = { p ->
                    currentPainting = p
                    nav.navigate("preview")
                }
            )
        }
        composable("preview") {
            val p = currentPainting
            if (p != null) {
                PaintingPreviewScreen(
                    painting = p,
                    onBack = { nav.popBackStack() },
                    onStart = { nav.navigate("game") }
                )
            }
        }
        composable("game") {
            val p = currentPainting
            if (p != null) {
                GameScreen(painting = p, onBack = { nav.popBackStack() })
            }
        }
        composable(Routes.COLLECTION) { PlaceholderScreen("Моя коллекция") }
        composable(Routes.DAILY) { PlaceholderScreen("Ежедневное задание") }
        composable(Routes.SETTINGS) { PlaceholderScreen("Настройки") }
    }
}
