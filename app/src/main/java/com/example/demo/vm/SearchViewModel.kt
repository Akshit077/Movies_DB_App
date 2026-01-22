package com.example.demo.vm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.data.MovieItem
import com.example.demo.data.UiState
import com.example.demo.repository.BookmarkRepository
import com.example.demo.repository.MovieRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val movieRepository by lazy { MovieRepository() }
    private val bookmarkRepository by lazy { BookmarkRepository() }

    private val _searchState = MutableLiveData<UiState<List<MovieItem>>>()
    val searchState: LiveData<UiState<List<MovieItem>>> = _searchState

    private var searchJob: Job? = null

    fun searchWithDebounce(query: String) {
        // Cancel previous search if user is still typing
        searchJob?.cancel()

        if (query.trim().isEmpty()) {
            _searchState.value = UiState.Success(emptyList())
            return
        }

        searchJob = viewModelScope.launch {
            delay(500) // Wait 500ms before firing API call
            _searchState.value = UiState.Loading
            _searchState.value = movieRepository.searchMovies(query)
        }
    }

    fun toggleBookmark(movie: MovieItem) {
        viewModelScope.launch {
            val isBookmarked = bookmarkRepository.toggleBookmark(movie)
            val currentState = _searchState.value
            if (currentState is UiState.Success) {
                val updatedList = currentState.data.map {
                    if (it.id == movie.id) it.copy(isBookmarked = isBookmarked) else it
                }
                _searchState.value = UiState.Success(updatedList)
            }
        }
    }
}

