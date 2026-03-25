package com.example.watchmovie.ui.search

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.watchmovie.R
import com.example.watchmovie.network.MovieSearchResult

class SearchAdapter(
    private val onItemClick: (MovieSearchResult) -> Unit
) : ListAdapter<MovieSearchResult, SearchAdapter.ViewHolder>(SearchDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvYear: TextView = itemView.findViewById(R.id.tvYear)
        private val tvGenre: TextView = itemView.findViewById(R.id.tvGenre)

        fun bind(movie: MovieSearchResult) {
            tvTitle.text = movie.Title
            tvYear.text = movie.Year
            tvGenre.text = "" // Жанр загрузим позже

            Glide.with(itemView.context).load(movie.Poster).into(ivPoster)

            // Долгий клик (аналог правой кнопки мыши)
            itemView.setOnLongClickListener {
                onItemClick(movie)
                true
            }
        }
    }

    class SearchDiffCallback : DiffUtil.ItemCallback<MovieSearchResult>() {
        override fun areItemsTheSame(oldItem: MovieSearchResult, newItem: MovieSearchResult): Boolean {
            return oldItem.imdbID == newItem.imdbID
        }

        override fun areContentsTheSame(oldItem: MovieSearchResult, newItem: MovieSearchResult): Boolean {
            return oldItem == newItem
        }
    }
}