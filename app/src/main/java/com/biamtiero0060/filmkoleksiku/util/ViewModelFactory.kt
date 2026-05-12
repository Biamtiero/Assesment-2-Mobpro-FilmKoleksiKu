package com.biamtiero0060.filmkoleksiku.util

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.biamtiero0060.filmkoleksiku.database.MovieDatabase
import com.biamtiero0060.filmkoleksiku.screen.DetailViewModel
import com.biamtiero0060.filmkoleksiku.screen.MainViewModel
import com.biamtiero0060.filmkoleksiku.screen.RecycleBinViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val database = MovieDatabase.getInstance(context)
        val movieDao = database.movieDao()
        val genreDao = database.genreDao()
        val deletedMovieDao = database.deletedMovieDao()

        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(movieDao, genreDao) as T
        }

        if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
            return DetailViewModel(movieDao, genreDao, deletedMovieDao) as T
        }

        if (modelClass.isAssignableFrom(RecycleBinViewModel::class.java)) {
            return RecycleBinViewModel(deletedMovieDao, movieDao) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}