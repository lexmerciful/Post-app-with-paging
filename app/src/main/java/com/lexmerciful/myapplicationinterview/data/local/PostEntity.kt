package com.lexmerciful.myapplicationinterview.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val completed: Boolean,
    val liked: Boolean = false,
    val imageUrl: String? = null
)
