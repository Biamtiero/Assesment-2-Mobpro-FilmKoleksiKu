package com.biamtiero0060.filmkoleksiku.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.biamtiero0060.filmkoleksiku.database.MovieDao
import com.biamtiero0060.filmkoleksiku.database.GenreDao
import com.biamtiero0060.filmkoleksiku.database.DeletedMovieDao
import com.biamtiero0060.filmkoleksiku.model.Movie
import com.biamtiero0060.filmkoleksiku.model.DeletedMovie
import com.biamtiero0060.filmkoleksiku.model.Genre
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailViewModel(
    private val movieDao: MovieDao,
    private val genreDao: GenreDao,
    private val deletedMovieDao: DeletedMovieDao
) : ViewModel() {

    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    private val _movie = MutableStateFlow<Movie?>(null)
    val movie: StateFlow<Movie?> = _movie

    private val _genres = MutableStateFlow<List<Genre>>(emptyList())
    val genres: StateFlow<List<Genre>> = _genres

    init {
        loadGenres()
        checkAndAddDefaultGenres()
    }

    private fun loadGenres() {
        viewModelScope.launch(Dispatchers.IO) {
            genreDao.getAllGenres().collect { genreList ->
                _genres.value = genreList
            }
        }
    }

    private fun checkAndAddDefaultGenres() {
        viewModelScope.launch(Dispatchers.IO) {
            val existingGenres = genreDao.getAllGenres().collect { list ->
                if (list.isEmpty()) {
                    val defaultGenres = listOf(
                        Genre(name = "Action"),
                        Genre(name = "Comedy"),
                        Genre(name = "Drama"),
                        Genre(name = "Horror"),
                        Genre(name = "Sci-Fi"),
                        Genre(name = "Romance"),
                        Genre(name = "Thriller"),
                        Genre(name = "Animation")
                    )
                    defaultGenres.forEach { genre ->
                        genreDao.insert(genre)
                    }
                }
            }
        }
    }

    fun insert(title: String, genreId: Long, year: Int, rating: Float) {
        val movie = Movie(
            title = title,
            genreId = genreId,
            year = year,
            rating = rating,
            isWatched = false
        )
        viewModelScope.launch(Dispatchers.IO) {
            movieDao.insert(movie)
        }
    }

    fun update(id: Long, title: String, genreId: Long, year: Int, rating: Float) {
        val movie = Movie(
            id = id,
            title = title,
            genreId = genreId,
            year = year,
            rating = rating,
            isWatched = false
        )
        viewModelScope.launch(Dispatchers.IO) {
            movieDao.update(movie)
        }
    }

    fun deleteWithBackup(movie: Movie, genreName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val deletedMovie = DeletedMovie(
                originalId = movie.id,
                title = movie.title,
                genreId = movie.genreId,
                genreName = genreName,
                year = movie.year,
                rating = movie.rating,
                isWatched = movie.isWatched,
                deletedAt = formatter.format(Date())
            )
            deletedMovieDao.insert(deletedMovie)
            movieDao.delete(movie)
        }
    }

    fun getMovieById(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = movieDao.getMovieById(id)
            _movie.value = result
        }
    }
}