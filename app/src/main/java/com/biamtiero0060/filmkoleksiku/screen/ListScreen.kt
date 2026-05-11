package com.biamtiero0060.filmkoleksiku.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biamtiero0060.filmkoleksiku.R
import com.biamtiero0060.filmkoleksiku.model.Movie
import com.biamtiero0060.filmkoleksiku.util.SettingsDataStore
import com.biamtiero0060.filmkoleksiku.util.ViewModelFactory
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (Long) -> Unit
) {
    val context = LocalContext.current
    val factory = ViewModelFactory(context)
    val viewModel: MainViewModel = viewModel(factory = factory)
    val movies by viewModel.movies.collectAsState()

    val settingsDataStore = remember { SettingsDataStore(context) }
    val themeMode by settingsDataStore.getThemeMode.collectAsState(initial = false)
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Koleksi Film") },
                actions = {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                settingsDataStore.saveThemeMode(!themeMode)
                            }
                        }
                    ) {
                        Icon(
                            painter = if (themeMode) {
                                painterResource(id = R.drawable.sharp_lightbulb_24)
                            } else {
                                painterResource(id = R.drawable.outline_light_off_24)
                            },
                            contentDescription = if (themeMode) "Light Mode" else "Dark Mode"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_input_add),
                    contentDescription = "Tambah Film"
                )
            }
        }
    ) { paddingValues ->
        ScreenContent(
            movies = movies,
            modifier = Modifier.padding(paddingValues),
            onNavigateToEdit = onNavigateToEdit
        )
    }
}

@Composable
fun ScreenContent(
    movies: List<Movie>,
    modifier: Modifier = Modifier,
    onNavigateToEdit: (Long) -> Unit
) {
    if (movies.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Belum ada film",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    } else {
        LazyColumn(modifier = modifier) {
            items(movies) { movie ->
                MovieItem(
                    movie = movie,
                    onClick = { onNavigateToEdit(movie.id) }
                )
                Divider()
            }
        }
    }
}

@Composable
fun MovieItem(
    movie: Movie,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick() }
    ) {
        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "${movie.genre} | ${movie.year} | ★ ${movie.rating}",
            style = MaterialTheme.typography.bodySmall
        )
    }
}