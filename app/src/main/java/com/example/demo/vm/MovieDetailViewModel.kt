package com.example.demo.vm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.data.MovieDetailResponse
import com.example.demo.data.MovieItem
import com.example.demo.data.UiState
import com.example.demo.repository.BookmarkRepository
import com.example.demo.repository.MovieRepository
import kotlinx.coroutines.launch

class MovieDetailViewModel : ViewModel() {

    private val movieRepository by lazy { MovieRepository() }
    private val bookmarkRepository by lazy { BookmarkRepository() }

    private val _movieDetail = MutableLiveData<UiState<MovieDetailResponse>>()
    val movieDetail: LiveData<UiState<MovieDetailResponse>> = _movieDetail

    private val _isBookmarked = MutableLiveData<Boolean>()
    val isBookmarked: LiveData<Boolean> = _isBookmarked

    fun loadMovieDetail(movieId: Int) {
        viewModelScope.launch {
            _movieDetail.value = UiState.Loading
            _movieDetail.value = movieRepository.getMovieDetails(movieId)
            _isBookmarked.value = bookmarkRepository.isBookmarked(movieId)
        }
    }

    fun toggleBookmark(movie: MovieItem) {
        viewModelScope.launch {
            val isBookmarked = bookmarkRepository.toggleBookmark(movie)
            _isBookmarked.value = isBookmarked
        }
    }
}

