package com.biamtiero0060.filmkoleksiku.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "genres")
data class Genre(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String
)