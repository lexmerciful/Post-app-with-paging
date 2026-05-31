package com.lexmerciful.myapplicationinterview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.lexmerciful.myapplicationinterview.data.PostEntity
import com.lexmerciful.myapplicationinterview.repo.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PostViewModel(private val postRepository: PostRepository) : ViewModel() {

    val posts: Flow<PagingData<PostEntity>> = postRepository
        .getPosts()
        .cachedIn(viewModelScope)

    fun toggleLike(postId: Int, liked: Boolean) {
        viewModelScope.launch {
            postRepository.updateLikeStatus(postId, liked)
        }
    }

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