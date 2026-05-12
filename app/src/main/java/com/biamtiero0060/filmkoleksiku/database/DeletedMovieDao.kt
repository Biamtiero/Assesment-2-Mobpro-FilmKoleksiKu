package com.biamtiero0060.filmkoleksiku.database

import androidx.room.*
import com.biamtiero0060.filmkoleksiku.model.DeletedMovie
import kotlinx.coroutines.flow.Flow

@Dao
interface DeletedMovieDao {
    @Insert
    suspend fun insert(deletedMovie: DeletedMovie)

    @Delete
    suspend fun delete(deletedMovie: DeletedMovie)

    @Query("SELECT * FROM deleted_movies ORDER BY deletedAt DESC")
    fun getAllDeletedMovies(): Flow<List<DeletedMovie>>

    @Query("DELETE FROM deleted_movies")
    suspend fun clearAll()
}