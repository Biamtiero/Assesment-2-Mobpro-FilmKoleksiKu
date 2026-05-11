package com.biamtiero0060.filmkoleksiku.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biamtiero0060.filmkoleksiku.database.MovieDao
import com.biamtiero0060.filmkoleksiku.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class DetailViewModel(private val dao: MovieDao) : ViewModel() {
    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    private val _movie = MutableStateFlow<Movie?>(null)
    val movie: StateFlow<Movie?> = _movie

    fun insert(title: String, genre: String, year: Int, rating: Float) {
        val movie = Movie(
            title = title,
            genre = genre,
            year = year,
            rating = rating,
            isWatched = false
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.insert(movie)
        }
    }

    fun update(id: Long, title: String, genre: String, year: Int, rating: Float) {
        val movie = Movie(
            id = id,
            title = title,
            genre = genre,
            year = year,
            rating = rating,
            isWatched = false
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.update(movie)
        }
    }

    fun delete(movie: Movie) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.delete(movie)
        }
    }

    fun getMovieById(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = dao.getMovieById(id)
            _movie.value = result
        }
    }
}