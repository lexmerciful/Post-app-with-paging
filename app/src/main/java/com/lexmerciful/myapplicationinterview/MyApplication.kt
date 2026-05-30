package com.lexmerciful.myapplicationinterview

import android.app.Application
import com.lexmerciful.myapplicationinterview.data.AppContainer

class MyApplication : Application() {
    lateinit var appContainer: AppContainer

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}