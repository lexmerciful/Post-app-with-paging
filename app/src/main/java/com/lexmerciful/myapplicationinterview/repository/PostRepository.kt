package com.lexmerciful.myapplicationinterview.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.lexmerciful.myapplicationinterview.data.local.AppDatabase
import com.lexmerciful.myapplicationinterview.data.local.PostEntity
import com.lexmerciful.myapplicationinterview.data.paging.PostRemoteMediator
import com.lexmerciful.myapplicationinterview.data.remote.ApiInterface
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface PostRepository {
    fun getPosts(): Flow<PagingData<PostEntity>>
    suspend fun updateLikeStatus(postId: Int, liked: Boolean)
}

class PostRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val apiInterface: ApiInterface
) : PostRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun getPosts(): Flow<PagingData<PostEntity>> = Pager(
        config = PagingConfig(
            pageSize = 10,
            prefetchDistance = 3,
            enablePlaceholders = false
        ),
        remoteMediator = PostRemoteMediator(database, apiInterface)
    ) {
        database.postDao.getAllPostsPagingSource()
    }.flow

    override suspend fun updateLikeStatus(postId: Int, liked: Boolean) {
        database.postDao.updatePostLikedStatus(postId, liked)
    }
}