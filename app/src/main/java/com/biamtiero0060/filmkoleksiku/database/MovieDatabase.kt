package com.biamtiero0060.filmkoleksiku.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.biamtiero0060.filmkoleksiku.model.DeletedMovie
import com.biamtiero0060.filmkoleksiku.model.Genre
import com.biamtiero0060.filmkoleksiku.model.Movie

@Database(
    entities = [Movie::class, Genre::class, DeletedMovie::class],
    version = 2,
    exportSchema = false
)
abstract class MovieDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao
    abstract fun genreDao(): GenreDao
    abstract fun deletedMovieDao(): DeletedMovieDao

    companion object {
        @Volatile
        private var INSTANCE: MovieDatabase? = null

        fun getInstance(context: Context): MovieDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MovieDatabase::class.java,
                    "movie_database"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}