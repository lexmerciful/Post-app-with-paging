package com.lexmerciful.myapplicationinterview.data.remote

import com.lexmerciful.myapplicationinterview.data.PostEntity
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {
    @GET("/tasks")
    suspend fun getPosts(
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): List<PostEntity>
}