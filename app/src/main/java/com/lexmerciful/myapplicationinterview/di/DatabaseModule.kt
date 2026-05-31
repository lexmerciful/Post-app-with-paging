package com.lexmerciful.myapplicationinterview.di

import android.content.Context
import androidx.room.Room
import com.lexmerciful.myapplicationinterview.data.local.AppDatabase
import com.lexmerciful.myapplicationinterview.data.local.PostDao
import com.lexmerciful.myapplicationinterview.data.local.RemoteKeysDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "app_database")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePostDao(database: AppDatabase): PostDao = database.postDao

    @Provides
    fun provideRemoteKeysDao(database: AppDatabase): RemoteKeysDao = database.remoteKeysDao
}
