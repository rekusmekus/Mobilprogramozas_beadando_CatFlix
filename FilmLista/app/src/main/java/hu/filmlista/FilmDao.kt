package hu.filmlista

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface FilmDao { //Data Access Object - Adat hozzaférérs objektum

//adatbázis-műveletek (listázás, beszúrás, módosítás, törlés)
    @Query("SELECT * FROM filmek ORDER BY title COLLATE NOCASE ASC")
    fun getAll(): LiveData<List<Film>>

    @Query("SELECT * FROM filmek WHERE id = :id")
    suspend fun getById(id: Int): Film?

    // CREATE
    @Insert
    suspend fun insert(film: Film)

    // UPDATE
    @Update
    suspend fun update(film: Film)

    // DELETE
    @Delete
    suspend fun delete(film: Film)
}
