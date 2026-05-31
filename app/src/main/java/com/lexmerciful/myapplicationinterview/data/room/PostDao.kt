package com.lexmerciful.myapplicationinterview.data.room

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lexmerciful.myapplicationinterview.data.PostEntity
import com.lexmerciful.myapplicationinterview.data.RemoteKeys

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

@Dao
interface RemoteKeysDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKeys: List<RemoteKeys>)

    @Query("SELECT * FROM remote_keys WHERE postId = :postId")
    suspend fun remoteKeysPostId(postId: Int): RemoteKeys?

    @Query("DELETE FROM remote_keys")
    suspend fun clearAll()
}