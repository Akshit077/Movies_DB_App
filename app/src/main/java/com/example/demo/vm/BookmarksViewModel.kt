package com.example.demo.vm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.demo.data.MovieItem
import com.example.demo.repository.BookmarkRepository
import kotlinx.coroutines.launch

class BookmarksViewModel : ViewModel() {

    private val repository by lazy { BookmarkRepository() }

    private val _bookmarks = MutableLiveData<List<MovieItem>>()
    val bookmarks: LiveData<List<MovieItem>> = _bookmarks

    fun loadBookmarks() {
        viewModelScope.launch {
            _bookmarks.value = repository.getBookmarks()
        }
    }

    fun removeBookmark(movie: MovieItem) {
        viewModelScope.launch {
            repository.removeBookmark(movie.id)
            loadBookmarks()
        }
    }
}

