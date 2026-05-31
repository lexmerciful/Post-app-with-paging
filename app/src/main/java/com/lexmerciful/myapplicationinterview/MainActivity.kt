package com.lexmerciful.myapplicationinterview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lexmerciful.myapplicationinterview.ui.screens.PostScreen
import com.lexmerciful.myapplicationinterview.ui.theme.MyApplicationInterviewTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationInterviewTheme {
                PostScreen()
            }
        }
    }
}