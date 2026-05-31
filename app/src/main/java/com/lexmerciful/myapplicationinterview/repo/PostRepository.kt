package com.lexmerciful.myapplicationinterview.repo

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.lexmerciful.myapplicationinterview.data.PostEntity
import com.lexmerciful.myapplicationinterview.data.remote.ApiInterface
import com.lexmerciful.myapplicationinterview.data.room.AppDatabase
import com.lexmerciful.myapplicationinterview.paging.PostRemoteMediator
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    fun getPosts(): Flow<PagingData<PostEntity>>

    suspend fun updateLikeStatus(postId: Int, liked: Boolean)
}

class PostRepositoryImpl(
    private val database: AppDatabase,
    private val apiInterface: ApiInterface) : PostRepository {
    @OptIn(ExperimentalPagingApi::class)
    override fun getPosts(): Flow<PagingData<PostEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                prefetchDistance = 3,
                enablePlaceholders = false
            ),
            remoteMediator = PostRemoteMediator(database, apiInterface)
        ) {
            database.postDao.getAllPostsPagingSource()
        }.flow
    }

    override suspend fun updateLikeStatus(postId: Int, liked: Boolean) {
        database.postDao.updatePostLikedStatus(postId, liked)
    }
}