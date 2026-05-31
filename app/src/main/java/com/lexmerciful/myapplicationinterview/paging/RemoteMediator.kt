package com.lexmerciful.myapplicationinterview.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.lexmerciful.myapplicationinterview.data.PostEntity
import com.lexmerciful.myapplicationinterview.data.RemoteKeys
import com.lexmerciful.myapplicationinterview.data.remote.ApiInterface
import com.lexmerciful.myapplicationinterview.data.room.AppDatabase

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
            LoadType.PREPEND -> return MediatorResult.Success(true)
            LoadType.APPEND -> {
                val remoteKeys = getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey ?: return MediatorResult.Success(remoteKeys != null)
                nextKey
            }
        }

        try {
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
                val keys = apiResponse.map {
                    RemoteKeys(postId = it.id, prevKey = pKey, nextKey = nKey)
                }

                val postEntities = apiResponse.map { postDto ->
                    PostEntity(
                        id = postDto.id,
                        title = postDto.name,
                        imageUrl = postDto.avatar,
                        liked = postDto.id in likedIds,
                        completed = false
                    )
                }

                database.remoteKeysDao.insertAll(keys)
                database.postDao.insertAll(postEntities)
            }
            return MediatorResult.Success(endOfPaginationReached = apiResponse.isEmpty())
            } catch (ex: Exception) {
                return MediatorResult.Error(ex)
            }
        }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, PostEntity>): RemoteKeys? {
        return state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull() ?.let { postEntity ->
            database.remoteKeysDao.remoteKeysPostId(postEntity.id)
        }
    }

    private suspend fun getKeyClosestToCurrentPos(state: PagingState<Int, PostEntity>): RemoteKeys? {
     return state.anchorPosition?.let { position ->
         state.closestItemToPosition(position)?.id?.let { id ->
             database.remoteKeysDao.remoteKeysPostId(id)
         }
     }
    }
}