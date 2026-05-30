package com.lexmerciful.myapplicationinterview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.lexmerciful.myapplicationinterview.data.PostEntity
import com.lexmerciful.myapplicationinterview.repo.PostRepository
import kotlinx.coroutines.flow.Flow

class PostViewModel(private val postRepository: PostRepository) : ViewModel() {

    val posts: Flow<PagingData<PostEntity>> = postRepository
        .getPosts()
        .cachedIn(viewModelScope)


    companion object {
        fun provideFactory(postRepository: PostRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PostViewModel(postRepository) as T
                }
            }
    }
}