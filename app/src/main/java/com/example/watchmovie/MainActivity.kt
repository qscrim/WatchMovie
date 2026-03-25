package com.example.watchmovie

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.watchmovie.data.AppDatabase
import com.example.watchmovie.data.MovieEntity
import com.example.watchmovie.databinding.ActivityMainBinding
import com.example.watchmovie.ui.main.MovieAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.watchmovie.ui.add.AddActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: MovieAdapter
    private val selectedMovies = mutableSetOf<MovieEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadMovies()

        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, com.example.watchmovie.ui.add.AddActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = MovieAdapter { movie, isChecked ->
            if (isChecked) selectedMovies.add(movie) else selectedMovies.remove(movie)
        }
        binding.rvMovies.layoutManager = LinearLayoutManager(this)
        binding.rvMovies.adapter = adapter
    }

    private fun loadMovies() {
        val dao = AppDatabase.getDatabase(this).movieDao()
        lifecycleScope.launch {
            dao.getAllMovies().collectLatest { movies ->
                adapter.submitList(movies)
                updateEmptyState(movies.isEmpty())
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.rvMovies.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.ivEmptyImage.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_delete_selected) {
            deleteSelected()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun deleteSelected() {
        if (selectedMovies.isEmpty()) return
        val dao = AppDatabase.getDatabase(this).movieDao()
        lifecycleScope.launch {
            dao.deleteMovies(selectedMovies.toList())
            selectedMovies.clear()
        }
    }
}