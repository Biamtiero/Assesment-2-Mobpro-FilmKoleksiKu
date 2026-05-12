package com.biamtiero0060.filmkoleksiku.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biamtiero0060.filmkoleksiku.database.DeletedMovieDao
import com.biamtiero0060.filmkoleksiku.database.MovieDao
import com.biamtiero0060.filmkoleksiku.model.DeletedMovie
import com.biamtiero0060.filmkoleksiku.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecycleBinViewModel(
    private val deletedMovieDao: DeletedMovieDao,
    private val movieDao: MovieDao
) : ViewModel() {

    private val _deletedMovies = MutableStateFlow<List<DeletedMovie>>(emptyList())
    val deletedMovies: StateFlow<List<DeletedMovie>> = _deletedMovies.asStateFlow()

    init {
        loadDeletedMovies()
    }

    private fun loadDeletedMovies() {
        viewModelScope.launch(Dispatchers.IO) {
            deletedMovieDao.getAllDeletedMovies().collect { movies ->
                _deletedMovies.value = movies
            }
        }
    }

    fun restoreMovie(deletedMovie: DeletedMovie) {
        viewModelScope.launch(Dispatchers.IO) {
            val originalMovie = Movie(
                id = deletedMovie.originalId,
                title = deletedMovie.title,
                genreId = deletedMovie.genreId,
                year = deletedMovie.year,
                rating = deletedMovie.rating,
                isWatched = deletedMovie.isWatched
            )
            movieDao.insert(originalMovie)
            deletedMovieDao.delete(deletedMovie)
            loadDeletedMovies()
        }
    }

    fun clearAll() {
        viewModelScope.launch(Dispatchers.IO) {
            deletedMovieDao.clearAll()
            loadDeletedMovies()
        }
    }
}