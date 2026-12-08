package hu.filmlista

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import hu.filmlista.databinding.ItemFilmBinding

//a RecyclerView adaptere. Minden filmből csinál egy listasort (item_film), és megjeleníti.

class FilmAdapter(
    private val onItemClick: (Film) -> Unit,
    private val onDeleteClick: (Film) -> Unit,
    private val onWatchedToggled: (Film, Boolean) -> Unit
) : ListAdapter<Film, FilmAdapter.FilmViewHolder>(FilmDiffCallback()) {

    inner class FilmViewHolder(private val binding: ItemFilmBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(film: Film) {
            val context = binding.root.context

            binding.tvTitle.text = film.title

            val director = film.director.ifBlank { context.getString(R.string.director_unknown) }
            binding.tvSubtitle.text = context.getString(R.string.film_info, director, film.year)


            binding.tvFilmGenre.text = film.genre


            binding.ivPoster.load(film.posterUrl) {
                crossfade(true)
            }

            binding.ratingBarItem.rating = film.rating
            binding.checkWatchedItem.isChecked = film.watched

            binding.root.setOnClickListener { onItemClick(film) }
            binding.btnDelete.setOnClickListener { onDeleteClick(film) }
            binding.checkWatchedItem.setOnClickListener {
                onWatchedToggled(film, binding.checkWatchedItem.isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmViewHolder {
        val binding = ItemFilmBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FilmViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FilmViewHolder, position: Int) {
        holder.bind(getItem(position))
    }


    class FilmDiffCallback : DiffUtil.ItemCallback<Film>() {
        override fun areItemsTheSame(oldItem: Film, newItem: Film) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Film, newItem: Film) = oldItem == newItem
    }
}