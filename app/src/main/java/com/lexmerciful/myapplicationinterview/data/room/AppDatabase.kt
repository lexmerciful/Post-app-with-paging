package com.lexmerciful.myapplicationinterview.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lexmerciful.myapplicationinterview.data.PostEntity
import com.lexmerciful.myapplicationinterview.data.RemoteKeys

@Database(entities = [PostEntity::class, RemoteKeys::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract val postDao: PostDao
    abstract val remoteKeysDao: RemoteKeysDao
}