package com.biamtiero0060.filmkoleksiku.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class Movie(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val genreId: Long,
    val year: Int,
    val rating: Float,
    val isWatched: Boolean = false
)