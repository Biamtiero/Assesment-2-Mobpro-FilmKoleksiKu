package com.biamtiero0060.filmkoleksiku.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biamtiero0060.filmkoleksiku.util.ViewModelFactory
import androidx.compose.runtime.collectAsState
import com.biamtiero0060.filmkoleksiku.R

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
    var genre by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(movieId) {
        if (movieId != null) {
            viewModel.getMovieById(movieId)
        }
    }

    LaunchedEffect(viewModel.movie.collectAsState().value) {
        val movie = viewModel.movie.value
        if (movie != null) {
            title = movie.title
            genre = movie.genre
            year = movie.year.toString()
            rating = movie.rating.toString()
        }
    }

    val isEditMode = movieId != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Film" else "Tambah Film") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_close_clear_cancel),
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    if (isEditMode) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                painter = painterResource(id = R.drawable.baseline_delete_24),
                                contentDescription = "Hapus"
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Film") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text("Genre") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = year,
                onValueChange = { year = it },
                label = { Text("Tahun") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = rating,
                onValueChange = { rating = it },
                label = { Text("Rating (1-5)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    if (title.isBlank() || genre.isBlank() || year.isBlank() || rating.isBlank()) {
                        Toast.makeText(context, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val yearInt = year.toIntOrNull()
                    val ratingFloat = rating.toFloatOrNull()

                    if (yearInt == null || yearInt < 1900 || yearInt > 2026) {
                        Toast.makeText(context, "Tahun harus antara 1900-2026", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (ratingFloat == null || ratingFloat < 1.0 || ratingFloat > 5.0) {
                        Toast.makeText(context, "Rating harus antara 1.0 - 5.0", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (isEditMode && movieId != null) {
                        viewModel.update(movieId, title, genre, yearInt, ratingFloat)
                        Toast.makeText(context, "Film berhasil diupdate", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.insert(title, genre, yearInt, ratingFloat)
                        Toast.makeText(context, "Film berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    }
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditMode) "Update" else "Simpan")
            }
        }
    }

    // Dialog konfirmasi hapus
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Film") },
            text = { Text("Apakah Anda yakin ingin menghapus film ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.movie.value?.let { movie ->
                            viewModel.delete(movie)
                            Toast.makeText(context, "Film berhasil dihapus", Toast.LENGTH_SHORT).show()
                        }
                        showDeleteDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}