package com.biamtiero0060.filmkoleksiku.database

import androidx.room.*
import com.biamtiero0060.filmkoleksiku.model.Genre
import kotlinx.coroutines.flow.Flow

@Dao
interface GenreDao {
    @Insert
    suspend fun insert(genre: Genre)

    @Query("SELECT * FROM genres ORDER BY name ASC")
    fun getAllGenres(): Flow<List<Genre>>

    @Query("SELECT * FROM genres WHERE id = :id")
    suspend fun getGenreById(id: Long): Genre?

    @Query("SELECT name FROM genres WHERE id = :id")
    suspend fun getGenreNameById(id: Long): String?
}