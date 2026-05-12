package com.biamtiero0060.filmkoleksiku.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "deleted_movies")
data class DeletedMovie(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val originalId: Long,
    val title: String,
    val genreId: Long,
    val genreName: String,
    val year: Int,
    val rating: Float,
    val isWatched: Boolean,
    val deletedAt: String
)