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
import androidx.compose.runtime.getValue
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
import androidx.compose.runtime.collectAsState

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
    var genre by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(3) }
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
            rating = movie.rating.toInt()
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
                            onClick = { rating = option },
                            colors = androidx.compose.material3.RadioButtonDefaults.colors(
                                selectedColor = Color(0xFF1E88E5)
                            )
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
                    if (title.isBlank() || genre.isBlank() || year.isBlank()) {
                        Toast.makeText(context, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val yearInt = year.toIntOrNull()

                    if (yearInt == null || yearInt < 1900 || yearInt > 2026) {
                        Toast.makeText(context, "Tahun harus antara 1900-2026", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (isEditMode && movieId != null) {
                        viewModel.update(movieId, title, genre, yearInt, rating.toFloat())
                        Toast.makeText(context, "Film berhasil diupdate", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.insert(title, genre, yearInt, rating.toFloat())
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