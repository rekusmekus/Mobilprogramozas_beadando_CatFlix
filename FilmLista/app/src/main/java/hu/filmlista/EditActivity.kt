package hu.filmlista

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import hu.filmlista.databinding.ActivityEditBinding
import kotlinx.coroutines.launch

class EditActivity : AppCompatActivity() {
    //a szerkesztő képernyő. Itt adok meg vagy módosítok egy filmet, és innen mentem az adatbázisba
    companion object {
        const val EXTRA_FILM_ID = "film_id"
        private const val NO_ID = -1
    }

    private lateinit var binding: ActivityEditBinding
    private val dao by lazy { AppDatabase.getInstance(this).filmDao() }
    private var filmId = NO_ID
    private lateinit var genres: Array<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupGenreSpinner()

        filmId = intent.getIntExtra(EXTRA_FILM_ID, NO_ID)

        if (filmId == NO_ID) {
            setTitle(R.string.title_new_film)
        } else {
            setTitle(R.string.title_edit_film)
            loadFilm(filmId)
        }

        binding.btnSave.setOnClickListener { saveFilm() }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun setupGenreSpinner() {
        genres = resources.getStringArray(R.array.film_genres)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            genres
        )
        binding.spinnerGenre.adapter = adapter
    }

    private fun loadFilm(id: Int) {
        lifecycleScope.launch {
            val film = dao.getById(id) ?: return@launch
            binding.etTitle.setText(film.title)
            binding.etDirector.setText(film.director)
            binding.etYear.setText(film.year.toString())
            binding.ratingBar.rating = film.rating
            binding.checkWatched.isChecked = film.watched

            val genreIndex = genres.indexOf(film.genre)
            if (genreIndex >= 0) {
                binding.spinnerGenre.setSelection(genreIndex)
            }
        }
    }

    private fun saveFilm() {
        val title = binding.etTitle.text.toString().trim()
        val director = binding.etDirector.text.toString().trim()
        val yearText = binding.etYear.text.toString().trim()
        val selectedGenre = binding.spinnerGenre.selectedItem?.toString() ?: genres.first()

        binding.tilTitle.error = null
        binding.tilYear.error = null

        if (title.isEmpty()) {
            binding.tilTitle.error = getString(R.string.error_title_required)
            binding.etTitle.requestFocus()
            return
        }

        val year = yearText.toIntOrNull()
        if (year == null || year !in 1888..2100) {
            binding.tilYear.error = getString(R.string.error_year_invalid)
            binding.etYear.requestFocus()
            return
        }

        val film = Film(
            id = if (filmId == NO_ID) 0 else filmId,
            title = title,
            director = director,
            year = year,
            rating = binding.ratingBar.rating,
            watched = binding.checkWatched.isChecked,
            genre = selectedGenre
        )

        lifecycleScope.launch {
            if (filmId == NO_ID) {
                dao.insert(film)
            } else {
                dao.update(film)
            }
            finish()
        }
    }
}