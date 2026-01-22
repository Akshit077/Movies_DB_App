package com.example.demo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.demo.R
import com.example.demo.data.MovieItem
import com.example.demo.databinding.ItemMovieBinding

class MovieAdapter(
    private val onMovieClick: (MovieItem) -> Unit,
    private val onBookmarkClick: (MovieItem) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    private val movies = mutableListOf<MovieItem>()

    fun setMovies(newMovies: List<MovieItem>) {
        movies.clear()
        movies.addAll(newMovies)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(movies[position])
    }

    override fun getItemCount() = movies.size

    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieItem) {
            binding.tvTitle.text = movie.title
            binding.tvRating.text = String.format("%.1f", movie.voteAverage)
            binding.tvYear.text = movie.releaseDate.take(4)

            Glide.with(binding.ivPoster.context)
                .load(movie.getPosterUrl())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_error)
                .into(binding.ivPoster)

            binding.ivBookmark.setImageResource(
                if (movie.isBookmarked) R.drawable.ic_bookmark_filled
                else R.drawable.ic_bookmark_outline
            )

            binding.root.setOnClickListener {
                onMovieClick(movie)
            }

            binding.ivBookmark.setOnClickListener {
                onBookmarkClick(movie)
            }
        }
    }
}

