package com.lexmerciful.myapplicationinterview.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.lexmerciful.myapplicationinterview.data.local.AppDatabase
import com.lexmerciful.myapplicationinterview.data.local.PostEntity
import com.lexmerciful.myapplicationinterview.data.local.RemoteKeys
import com.lexmerciful.myapplicationinterview.data.remote.ApiInterface

@OptIn(ExperimentalPagingApi::class)
class PostRemoteMediator(
    private val database: AppDatabase,
    private val apiInterface: ApiInterface
) : RemoteMediator<Int, PostEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, PostEntity>
    ): MediatorResult {
        val page = when (loadType) {
            LoadType.REFRESH -> {
                val remoteKeys = getKeyClosestToCurrentPos(state)
                remoteKeys?.nextKey?.minus(1) ?: 1
            }
            LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> {
                val remoteKeys = getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey
                    ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                nextKey
            }
        }

        return try {
            val apiResponse = apiInterface.getPosts(page, state.config.pageSize)

            database.withTransaction {
                val likedIds = if (loadType == LoadType.REFRESH) {
                    database.postDao.getLikedPostIds().toHashSet().also {
                        database.remoteKeysDao.clearAll()
                        database.postDao.clearAll()
                    }
                } else {
                    emptySet()
                }

                val pKey = if (page == 1) null else page - 1
                val nKey = if (apiResponse.isEmpty()) null else page + 1

                database.remoteKeysDao.insertAll(apiResponse.map {
                    RemoteKeys(postId = it.id, prevKey = pKey, nextKey = nKey)
                })
                database.postDao.insertAll(apiResponse.map { dto ->
                    PostEntity(
                        id = dto.id,
                        title = dto.name,
                        imageUrl = dto.avatar,
                        liked = dto.id in likedIds,
                        completed = false
                    )
                })
            }

            MediatorResult.Success(endOfPaginationReached = apiResponse.isEmpty())
        } catch (ex: Exception) {
            MediatorResult.Error(ex)
        }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, PostEntity>): RemoteKeys? =
        state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull()?.let {
            database.remoteKeysDao.remoteKeysPostId(it.id)
        }

    private suspend fun getKeyClosestToCurrentPos(state: PagingState<Int, PostEntity>): RemoteKeys? =
        state.anchorPosition?.let { position ->
            state.closestItemToPosition(position)?.id?.let {
                database.remoteKeysDao.remoteKeysPostId(it)
            }
        }
}
