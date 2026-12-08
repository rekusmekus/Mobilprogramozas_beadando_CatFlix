package hu.filmlista
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import hu.filmlista.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

//a főképernyő -- itt van a filmek listája
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val dao by lazy { AppDatabase.getInstance(this).filmDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarCatflix)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        val adapter = FilmAdapter(
            onItemClick = { film -> openEditor(film.id) },
            onDeleteClick = { film -> confirmDelete(film) },
            onWatchedToggled = { film, watched ->
                lifecycleScope.launch { dao.update(film.copy(watched = watched)) }
            }
        )

        binding.recyclerFilms.layoutManager = LinearLayoutManager(this)
        binding.recyclerFilms.adapter = adapter

        dao.getAll().observe(this) { films ->
            adapter.submitList(films)
            binding.textEmpty.visibility = if (films.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAdd.setOnClickListener { openEditor(null) }
    }

    private fun openEditor(filmId: Int?) {
        val intent = Intent(this, EditActivity::class.java)
        if (filmId != null) {
            intent.putExtra(EditActivity.EXTRA_FILM_ID, filmId)
        }
        startActivity(intent)
    }

    private fun confirmDelete(film: Film) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(getString(R.string.delete_dialog_message, film.title))
            .setPositiveButton(R.string.delete_yes) { _, _ -> deleteFilm(film) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun deleteFilm(film: Film) {
        lifecycleScope.launch { dao.delete(film) }
        Snackbar.make(binding.root, R.string.film_deleted, Snackbar.LENGTH_LONG)
            .setAnchorView(binding.fabAdd)
            .setAction(R.string.undo) {
                lifecycleScope.launch { dao.insert(film) }
            }
            .show()


    }

}
