package hu.filmlista

import androidx.room.Entity
import androidx.room.PrimaryKey

//Entity-tábla sora év, cim stb
@Entity(tableName = "filmek")
data class Film(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val director: String,
    val year: Int,
    val rating: Float,
    val watched: Boolean,
    val genre: String = "Vígjáték",
    val posterUrl: String? = null
)