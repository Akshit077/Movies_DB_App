package com.example.demo.vm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.data.HomeData
import com.example.demo.data.MovieItem
import com.example.demo.data.UiState
import com.example.demo.repository.BookmarkRepository
import com.example.demo.repository.MovieRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val movieRepository by lazy { MovieRepository() }
    private val bookmarkRepository by lazy { BookmarkRepository() }

    private val _uiState = MutableLiveData<UiState<HomeData>>()
    val uiState: LiveData<UiState<HomeData>> = _uiState

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = movieRepository.getHomeData()
        }
    }

    fun toggleBookmark(movie: MovieItem) {
        viewModelScope.launch {
            bookmarkRepository.toggleBookmark(movie)
            // Refresh data
            loadHomeData()
        }
    }
}

