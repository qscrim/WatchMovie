package com.example.watchmovie.ui.search

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watchmovie.databinding.ActivitySearchBinding
import com.example.watchmovie.network.NetworkModule
import com.example.watchmovie.network.MovieSearchResult
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var adapter: SearchAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val query = intent.getStringExtra("QUERY") ?: ""
        val year = intent.getStringExtra("YEAR")

        setupRecyclerView()
        searchMovies(query, year)
    }

    private fun setupRecyclerView() {
        adapter = SearchAdapter { movie ->
            finishWithResult(movie)
        }
        binding.rvSearch.layoutManager = LinearLayoutManager(this)
        binding.rvSearch.adapter = adapter
    }

    private fun searchMovies(title: String, year: String?) {
        binding.pbLoading.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = NetworkModule.api.searchMovies(
                    NetworkModule.getApiKey(),
                    title,
                    year
                )
                binding.pbLoading.visibility = View.GONE
                if (response.Response == "True" && response.Search != null) {
                    adapter.submitList(response.Search)
                } else {
                    Toast.makeText(this@SearchActivity, "Ничего не найдено", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                binding.pbLoading.visibility = View.GONE
                Toast.makeText(this@SearchActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun finishWithResult(movie: MovieSearchResult) {
        // Получаем полные данные (жанр) перед возвратом
        lifecycleScope.launch {
            try {
                val details = NetworkModule.api.getMovieDetails(
                    NetworkModule.getApiKey(),
                    movie.imdbID
                )
                val resultIntent = Intent().apply {
                    putExtra("RESULT_TITLE", details.Title)
                    putExtra("RESULT_YEAR", details.Year)
                    putExtra("RESULT_POSTER", details.Poster)
                    putExtra("RESULT_GENRE", details.Genre)
                    putExtra("RESULT_ID", details.imdbID)
                }
                setResult(RESULT_OK, resultIntent)
                finish()
            } catch (e: Exception) {
                // Если детали не грузятся, возвращаем базовые
                finish()
            }
        }
    }
}