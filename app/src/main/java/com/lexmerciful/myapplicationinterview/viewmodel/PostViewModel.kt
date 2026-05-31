package com.lexmerciful.myapplicationinterview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.lexmerciful.myapplicationinterview.data.local.PostEntity
import com.lexmerciful.myapplicationinterview.repository.PostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostViewModel @Inject constructor(
    private val postRepository: PostRepository
) : ViewModel() {

    val posts: Flow<PagingData<PostEntity>> = postRepository
        .getPosts()
        .cachedIn(viewModelScope)

    fun toggleLike(postId: Int, liked: Boolean) {
        viewModelScope.launch {
            postRepository.updateLikeStatus(postId, liked)
        }
    }
}