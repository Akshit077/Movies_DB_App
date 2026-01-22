package com.example.demo.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.demo.adapter.MovieAdapter
import com.example.demo.databinding.FragmentBookmarksBinding
import com.example.demo.vm.BookmarksViewModel

class BookmarksFragment : Fragment() {

    private var _binding: FragmentBookmarksBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookmarksViewModel by viewModels()
    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookmarksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadBookmarks()
    }

    private fun setupAdapter() {
        adapter = MovieAdapter(
            onMovieClick = { movie -> openMovieDetail(movie.id) },
            onBookmarkClick = { movie -> viewModel.removeBookmark(movie) }
        )
        binding.rvBookmarks.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.bookmarks.observe(viewLifecycleOwner) { bookmarks ->
            if (bookmarks.isEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.rvBookmarks.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.rvBookmarks.visibility = View.VISIBLE
                adapter.setMovies(bookmarks)
            }
        }
    }

    private fun openMovieDetail(movieId: Int) {
        val intent = Intent(requireContext(), MovieDetailActivity::class.java)
        intent.putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movieId)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

