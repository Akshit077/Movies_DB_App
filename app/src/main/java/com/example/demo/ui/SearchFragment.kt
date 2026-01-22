package com.example.demo.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.demo.adapter.MovieAdapter
import com.example.demo.data.UiState
import com.example.demo.databinding.FragmentSearchBinding
import com.example.demo.vm.SearchViewModel

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        setupSearch()
        observeViewModel()
    }

    private fun setupAdapter() {
        adapter = MovieAdapter(
            onMovieClick = { movie -> openMovieDetail(movie.id) },
            onBookmarkClick = { movie -> viewModel.toggleBookmark(movie) }
        )
        binding.rvSearchResults.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            viewModel.searchWithDebounce(text.toString())
        }
    }

    private fun observeViewModel() {
        viewModel.searchState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvSearchResults.visibility = View.GONE
                }
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    if (state.data.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        binding.rvSearchResults.visibility = View.GONE
                        binding.tvEmpty.text = if (binding.etSearch.text.isNullOrEmpty()) {
                            "Search for your favorite movies"
                        } else {
                            "No movies found"
                        }
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        binding.rvSearchResults.visibility = View.VISIBLE
                        adapter.setMovies(state.data)
                    }
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvSearchResults.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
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

