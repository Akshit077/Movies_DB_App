package com.example.demo.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.demo.R
import com.example.demo.data.MovieDetailResponse
import com.example.demo.data.MovieItem
import com.example.demo.data.UiState
import com.example.demo.databinding.ActivityMovieDetailBinding
import com.example.demo.vm.MovieDetailViewModel

class MovieDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MOVIE_ID = "movie_id"
    }

    private lateinit var binding: ActivityMovieDetailBinding
    private val viewModel: MovieDetailViewModel by viewModels()

    private var movieId: Int = 0
    private var currentMovie: MovieDetailResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMovieDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        movieId = intent.getIntExtra(EXTRA_MOVIE_ID, 0)

        // Handle deeplink
        handleDeepLink(intent)

        setupToolbar()
        setupButtons()
        observeViewModel()

        if (movieId != 0) {
            viewModel.loadMovieDetail(movieId)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent) {
        val data: Uri? = intent.data
        if (data != null && data.scheme == "movieapp" && data.host == "movie") {
            val id = data.lastPathSegment?.toIntOrNull()
            if (id != null) {
                movieId = id
                viewModel.loadMovieDetail(movieId)
            }
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupButtons() {
        binding.btnBookmark.setOnClickListener {
            currentMovie?.let { movie ->
                val movieItem = MovieItem(
                    id = movie.id,
                    title = movie.title,
                    overview = movie.overview,
                    posterPath = movie.posterPath,
                    backdropPath = movie.backdropPath,
                    releaseDate = movie.releaseDate,
                    voteAverage = movie.voteAverage,
                    voteCount = movie.voteCount
                )
                viewModel.toggleBookmark(movieItem)
            }
        }

        binding.btnShare.setOnClickListener {
            currentMovie?.let { movie ->
                shareMovie(movie)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.movieDetail.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    currentMovie = state.data
                    displayMovieDetails(state.data)
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.isBookmarked.observe(this) { isBookmarked ->
            updateBookmarkButton(isBookmarked)
        }
    }

    private fun displayMovieDetails(movie: MovieDetailResponse) {
        binding.tvTitle.text = movie.title
        binding.tvTagline.text = movie.tagline ?: ""
        binding.tvRating.text = String.format("%.1f", movie.voteAverage)
        binding.tvVoteCount.text = "(${movie.voteCount} votes)"
        binding.tvOverview.text = movie.overview

        val year = movie.releaseDate.take(4)
        val runtime = if (movie.runtime != null) "${movie.runtime / 60}h ${movie.runtime % 60}m" else ""
        val genre = movie.genres.firstOrNull()?.name ?: ""
        binding.tvInfo.text = listOf(year, runtime, genre).filter { it.isNotEmpty() }.joinToString(" • ")

        binding.tvGenres.text = movie.genres.joinToString(", ") { it.name }

        val backdropUrl = "https://image.tmdb.org/t/p/w780${movie.backdropPath}"
        val posterUrl = "https://image.tmdb.org/t/p/w500${movie.posterPath}"

        Glide.with(this)
            .load(backdropUrl)
            .placeholder(R.drawable.ic_placeholder)
            .into(binding.ivBackdrop)

        Glide.with(this)
            .load(posterUrl)
            .placeholder(R.drawable.ic_placeholder)
            .into(binding.ivPoster)
    }

    private fun updateBookmarkButton(isBookmarked: Boolean) {
        if (isBookmarked) {
            binding.btnBookmark.text = "Bookmarked"
            binding.btnBookmark.setIconResource(R.drawable.ic_bookmark_filled)
        } else {
            binding.btnBookmark.text = "Bookmark"
            binding.btnBookmark.setIconResource(R.drawable.ic_bookmark_outline)
        }
    }

    private fun shareMovie(movie: MovieDetailResponse) {
        val deepLink = "movieapp://movie/${movie.id}"
        val shareText = "Check out ${movie.title}!\n\n${movie.overview.take(100)}...\n\nOpen in app: $deepLink"

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, movie.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share via"))
    }
}

