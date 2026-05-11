package com.biamtiero0060.filmkoleksiku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.biamtiero0060.filmkoleksiku.screen.DetailScreen
import com.biamtiero0060.filmkoleksiku.screen.ListScreen
import com.biamtiero0060.filmkoleksiku.ui.theme.FilmKoleksiKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FilmKoleksiKuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FilmKoleksiApp()
                }
            }
        }
    }
}

@Composable
fun FilmKoleksiApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {
        composable("list") {
            ListScreen(
                onNavigateToAdd = {
                    navController.navigate("add")
                }
            )
        }

        composable("add") {
            DetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    FilmKoleksiKuTheme {
        FilmKoleksiApp()
    }
}