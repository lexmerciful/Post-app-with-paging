package com.lexmerciful.myapplicationinterview.data

import android.content.Context
import androidx.room.Room
import com.lexmerciful.myapplicationinterview.data.remote.ApiInterface
import com.lexmerciful.myapplicationinterview.data.room.AppDatabase
import com.lexmerciful.myapplicationinterview.repo.PostRepository
import com.lexmerciful.myapplicationinterview.repo.PostRepositoryImpl
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(private val applicationContext: Context) {
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://6a1aba5cbc2f944754929ce3.mockapi.io/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiInterface: ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "app_database"
        ).fallbackToDestructiveMigration().build()
    }

    val postRepository: PostRepository by lazy {
        PostRepositoryImpl(database, apiInterface)
    }

}