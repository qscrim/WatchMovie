package com.example.watchmovie.ui.add

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.watchmovie.data.AppDatabase
import com.example.watchmovie.data.MovieEntity
import com.example.watchmovie.databinding.ActivityAddBinding
import com.example.watchmovie.ui.search.SearchActivity
import kotlinx.coroutines.launch

class AddActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddBinding
    private var currentPoster: String = ""
    private var currentId: String = ""
    private var currentGenre: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSearch.setOnClickListener {
            val title = binding.etTitle.text.toString()
            if (title.isBlank()) {
                Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val year = binding.etYear.text.toString().takeIf { it.isNotBlank() }

            val intent = Intent(this, SearchActivity::class.java).apply {
                putExtra("QUERY", title)
                putExtra("YEAR", year)
            }
            startActivityForResult(intent, 100)
        }

        binding.btnAddMovie.setOnClickListener {
            saveToDatabase()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val title = data?.getStringExtra("RESULT_TITLE")
            val year = data?.getStringExtra("RESULT_YEAR")
            val poster = data?.getStringExtra("RESULT_POSTER")
            val genre = data?.getStringExtra("RESULT_GENRE")
            val id = data?.getStringExtra("RESULT_ID")

            if (title != null && id != null) {
                binding.etTitle.setText(title)
                binding.etYear.setText(year)
                currentPoster = poster ?: ""
                currentId = id
                currentGenre = genre ?: ""

                binding.ivPoster.visibility = View.VISIBLE
                Glide.with(this).load(poster).into(binding.ivPoster)
                binding.tvResultInfo.visibility = View.VISIBLE
                binding.tvResultInfo.text = "$title ($year)\n$genre"
                binding.btnAddMovie.visibility = View.VISIBLE
            }
        }
    }

    private fun saveToDatabase() {
        if (currentId.isBlank()) {
            Toast.makeText(this, "Сначала выберите фильм через поиск", Toast.LENGTH_SHORT).show()
            return
        }
        val movie = MovieEntity(
            id = currentId,
            title = binding.etTitle.text.toString(),
            year = binding.etYear.text.toString(),
            poster = currentPoster,
            genre = currentGenre
        )

        lifecycleScope.launch {
            AppDatabase.getDatabase(this@AddActivity).movieDao().insertMovie(movie)
            Toast.makeText(this@AddActivity, "Фильм добавлен", Toast.LENGTH_SHORT).show()
            finish() // Возврат на Main
        }
    }
}