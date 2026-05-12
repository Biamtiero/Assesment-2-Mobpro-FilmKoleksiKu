package com.biamtiero0060.filmkoleksiku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.biamtiero0060.filmkoleksiku.screen.DetailScreen
import com.biamtiero0060.filmkoleksiku.screen.ListScreen
import com.biamtiero0060.filmkoleksiku.screen.RecycleBinScreen
import com.biamtiero0060.filmkoleksiku.ui.theme.FilmKoleksiKuTheme
import com.biamtiero0060.filmkoleksiku.util.SettingsDataStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val settingsDataStore = remember { SettingsDataStore(context) }
            val isDarkTheme by settingsDataStore.getThemeMode.collectAsState(initial = false)

            FilmKoleksiKuTheme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    FilmKoleksiApp()
                }
            }
        }
    }
}

@Composable
fun FilmKoleksiApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            ListScreen(
                onNavigateToAdd = { navController.navigate("add") },
                onNavigateToEdit = { movieId -> navController.navigate("edit/$movieId") },
                onNavigateToRecycleBin = { navController.navigate("recyclebin") }
            )
        }

        composable("add") {
            DetailScreen(
                movieId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "edit/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.LongType })
        ) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getLong("movieId")
            DetailScreen(
                movieId = movieId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("recyclebin") {
            RecycleBinScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}