package com.biamtiero0060.filmkoleksiku.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biamtiero0060.filmkoleksiku.database.MovieDao
import com.biamtiero0060.filmkoleksiku.database.GenreDao
import com.biamtiero0060.filmkoleksiku.model.Movie
import com.biamtiero0060.filmkoleksiku.model.Genre
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MainViewModel(
    private val movieDao: MovieDao,
    private val genreDao: GenreDao
) : ViewModel() {

    val movies: StateFlow<List<Movie>> = movieDao.getAllMovies()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val genres: StateFlow<List<Genre>> = genreDao.getAllGenres()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getGenreName(genreId: Long): String? {
        return genres.value.find { it.id == genreId }?.name
    }
}