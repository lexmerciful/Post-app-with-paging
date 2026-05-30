package com.lexmerciful.myapplicationinterview.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val completed: Boolean,
    val liked: Boolean = false,
    val imageUrl: String? = null
)

@Entity(tableName = "remote_keys")
data class RemoteKeys(
    @PrimaryKey val postId: Int,
    val prevKey: Int?,
    val nextKey: Int?
)
