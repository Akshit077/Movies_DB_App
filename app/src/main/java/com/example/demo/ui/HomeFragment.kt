package com.example.demo.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.demo.adapter.MovieAdapter
import com.example.demo.adapter.MovieHorizontalAdapter
import com.example.demo.data.UiState
import com.example.demo.databinding.FragmentHomeBinding
import com.example.demo.vm.HomeViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    private lateinit var trendingAdapter: MovieHorizontalAdapter
    private lateinit var nowPlayingAdapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        setupSwipeRefresh()
        observeViewModel()
    }

    private fun setupAdapters() {
        trendingAdapter = MovieHorizontalAdapter { movie ->
            openMovieDetail(movie.id)
        }
        binding.rvTrending.adapter = trendingAdapter

        nowPlayingAdapter = MovieAdapter(
            onMovieClick = { movie -> openMovieDetail(movie.id) },
            onBookmarkClick = { movie -> viewModel.toggleBookmark(movie) }
        )
        binding.rvNowPlaying.adapter = nowPlayingAdapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadHomeData()
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    trendingAdapter.setMovies(state.data.trendingMovies)
                    nowPlayingAdapter.setMovies(state.data.nowPlayingMovies)
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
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
