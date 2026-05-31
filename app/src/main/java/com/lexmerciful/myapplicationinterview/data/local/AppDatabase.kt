package com.lexmerciful.myapplicationinterview.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PostEntity::class, RemoteKeys::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract val postDao: PostDao
    abstract val remoteKeysDao: RemoteKeysDao
}
