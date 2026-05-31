package com.lexmerciful.myapplicationinterview.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PostDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<PostEntity>)

    @Query("SELECT * FROM posts")
    fun getAllPostsPagingSource(): PagingSource<Int, PostEntity>

    @Query("UPDATE posts SET liked = :liked WHERE id = :postId")
    suspend fun updatePostLikedStatus(postId: Int, liked: Boolean)

    @Query("SELECT id FROM posts WHERE liked = 1")
    suspend fun getLikedPostIds(): List<Int>

    @Query("DELETE FROM posts")
    suspend fun clearAll()
}
