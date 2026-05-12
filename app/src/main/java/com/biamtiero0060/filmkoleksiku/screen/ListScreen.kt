package com.biamtiero0060.filmkoleksiku.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biamtiero0060.filmkoleksiku.R
import com.biamtiero0060.filmkoleksiku.model.Movie
import com.biamtiero0060.filmkoleksiku.util.SettingsDataStore
import com.biamtiero0060.filmkoleksiku.util.ViewModelFactory
import kotlinx.coroutines.launch

val blueGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF1565C0),
        Color(0xFF42A5F5),
        Color(0xFF1E88E5)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateToRecycleBin: () -> Unit
) {
    val context = LocalContext.current
    val factory = ViewModelFactory(context)
    val viewModel: MainViewModel = viewModel(factory = factory)
    val movies by viewModel.movies.collectAsState()
    val genres by viewModel.genres.collectAsState()

    val settingsDataStore = remember { SettingsDataStore(context) }
    val isDarkTheme by settingsDataStore.getThemeMode.collectAsState(initial = false)
    val coroutineScope = rememberCoroutineScope()

    var isListView by remember { mutableStateOf(true) }

    fun getGenreName(genreId: Long): String {
        return genres.find { it.id == genreId }?.name ?: "Unknown"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Koleksi Film",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier
                    .background(brush = blueGradient)
                    .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
                actions = {
                    IconButton(onClick = onNavigateToRecycleBin) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_delete),
                            contentDescription = "Recycle Bin",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                settingsDataStore.saveThemeMode(!isDarkTheme)
                            }
                        }
                    ) {
                        Icon(
                            painter = if (isDarkTheme) {
                                painterResource(id = R.drawable.sharp_lightbulb_24)
                            } else {
                                painterResource(id = R.drawable.outline_light_off_24)
                            },
                            contentDescription = "Toggle Theme",
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = { isListView = !isListView }
                    ) {
                        Icon(
                            painter = if (isListView) {
                                painterResource(id = R.drawable.baseline_format_list_bulleted_24)
                            } else {
                                painterResource(id = R.drawable.baseline_grid_view_24)
                            },
                            contentDescription = "Toggle View",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAdd,
                containerColor = Color(0xFF1E88E5),
                contentColor = Color.White
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_input_add),
                    contentDescription = "Tambah Film"
                )
            }
        }
    ) { paddingValues ->
        if (movies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                        contentDescription = "Empty",
                        modifier = Modifier.size(80.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Belum ada film",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                    Text(
                        text = "Klik tombol + untuk menambah film",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        } else {
            if (isListView) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    items(movies) { movie ->
                        MovieListItem(
                            movie = movie,
                            genreName = getGenreName(movie.genreId),
                            onClick = { onNavigateToEdit(movie.id) }
                        )
                        Divider(
                            modifier = Modifier.padding(start = 16.dp),
                            color = Color.LightGray.copy(alpha = 0.3f)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(movies) { movie ->
                        MovieGridItem(
                            movie = movie,
                            genreName = getGenreName(movie.genreId),
                            onClick = { onNavigateToEdit(movie.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MovieListItem(
    movie: Movie,
    genreName: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = movie.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = genreName,
                fontSize = 14.sp,
                color = Color.Gray
            )
            Row {
                Text(
                    text = "${movie.year}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "★ ${movie.rating}",
                    fontSize = 12.sp,
                    color = Color(0xFFFFB300)
                )
            }
        }

        Icon(
            painter = painterResource(id = android.R.drawable.ic_menu_edit),
            contentDescription = "Edit",
            tint = Color(0xFF1565C0),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun MovieGridItem(
    movie: Movie,
    genreName: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = movie.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 2,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = genreName,
                fontSize = 12.sp,
                color = Color(0xFF666666)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row {
                Text(
                    text = "${movie.year}",
                    fontSize = 11.sp,
                    color = Color(0xFF888888)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "★ ${movie.rating}",
                    fontSize = 11.sp,
                    color = Color(0xFFFFB300)
                )
            }
        }
    }
}