package com.biamtiero0060.filmkoleksiku.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.biamtiero0060.filmkoleksiku.util.ViewModelFactory

val detailBlueGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF1565C0),
        Color(0xFF42A5F5),
        Color(0xFF1E88E5)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    movieId: Long? = null,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val factory = ViewModelFactory(context)
    val viewModel: DetailViewModel = viewModel(factory = factory)

    var title by remember { mutableStateOf("") }
    var selectedGenreId by remember { mutableLongStateOf(0L) }
    var year by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(3) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val genres by viewModel.genres.collectAsState()
    val movie by viewModel.movie.collectAsState()

    LaunchedEffect(movieId) {
        if (movieId != null) {
            viewModel.getMovieById(movieId)
        }
    }

    LaunchedEffect(movie) {
        val currentMovie = movie
        if (currentMovie != null && movieId != null) {
            title = currentMovie.title
            selectedGenreId = currentMovie.genreId
            year = currentMovie.year.toString()
            rating = currentMovie.rating.toInt()
        }
    }

    val isEditMode = movieId != null
    val ratingOptions = listOf(1, 2, 3, 4, 5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Film" else "Tambah Film",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier
                    .background(brush = detailBlueGradient)
                    .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)),
                actions = {
                    if (isEditMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                painter = painterResource(id = R.drawable.baseline_delete_24),
                                contentDescription = "Hapus",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Film") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = genres.find { it.id == selectedGenreId }?.name ?: "",
                onValueChange = {},
                label = { Text("Genre (Pilih dari preset)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                singleLine = true
            )

            Text(
                text = "Pilih Genre:",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                genres.forEach { genre ->
                    Button(
                        onClick = { selectedGenreId = genre.id },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedGenreId == genre.id) Color(0xFF1E88E5) else Color.Gray
                        ),
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(genre.name, fontSize = 10.sp)
                    }
                }
            }

            OutlinedTextField(
                value = year,
                onValueChange = { year = it },
                label = { Text("Tahun") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                text = "Rating",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ratingOptions.forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = rating == option,
                            onClick = { rating = option }
                        )
                        Text(
                            text = option.toString(),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isBlank() || selectedGenreId == 0L || year.isBlank()) {
                        Toast.makeText(context, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val yearInt = year.toIntOrNull()

                    if (yearInt == null || yearInt < 1900 || yearInt > 2026) {
                        Toast.makeText(context, "Tahun harus antara 1900-2026", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (isEditMode && movieId != null) {
                        viewModel.update(movieId, title, selectedGenreId, yearInt, rating.toFloat())
                        Toast.makeText(context, "Film berhasil diupdate", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.insert(title, selectedGenreId, yearInt, rating.toFloat())
                        Toast.makeText(context, "Film berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    }
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E88E5)
                )
            ) {
                Text(if (isEditMode) "Update" else "Simpan", color = Color.White)
            }
        }
    }

    if (showDeleteDialog) {
        val currentMovie = movie
        if (currentMovie != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus Film") },
                text = { Text("Apakah Anda yakin ingin menghapus film ini?\nFilm akan dipindahkan ke Recycle Bin.") },
                confirmButton = {
                    Button(
                        onClick = {
                            val genreName = genres.find { it.id == currentMovie.genreId }?.name ?: ""
                            viewModel.deleteWithBackup(currentMovie, genreName)
                            Toast.makeText(context, "Film dipindahkan ke Recycle Bin", Toast.LENGTH_SHORT).show()
                            showDeleteDialog = false
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1565C0)
                        )
                    ) {
                        Text("Hapus", color = Color.White)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showDeleteDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Gray
                        )
                    ) {
                        Text("Batal", color = Color.White)
                    }
                }
            )
        }
    }
}