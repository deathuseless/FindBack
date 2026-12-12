package app.findback.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import app.findback.domain.Identity
import app.findback.domain.Keywords
import app.findback.domain.PhoneFix
import app.findback.domain.Place
import app.findback.domain.Priority
import app.findback.domain.Source
import kotlinx.coroutines.flow.Flow

@Database(entities = [SavedObject::class, SightingRow::class], version = 1)
internal abstract class MemoryDatabase : RoomDatabase() {
    abstract fun objects(): ObjectDao
}

@Entity
internal data class SavedObject(
    @PrimaryKey val id: String,
    @Embedded val details: Details,
    val createdAt: Long,
    val updatedAt: Long,
)

internal data class Details(
    val name: String,
    val description: String,
    @Embedded val keywords: Keywords,
    val priority: Priority,
) {
    fun identity() = Identity(name, description, keywords, priority)
}

internal data class Record(
    val recordedAt: Long,
    @Embedded val place: Place,
    @Embedded val fix: PhoneFix? = null,
)

internal data class Photo(val path: String, val source: Source)

@Entity(
    tableName = "Sighting",
    foreignKeys = [
        ForeignKey(SavedObject::class, ["id"], ["objectId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("objectId"), Index("path", unique = true)],
)
internal data class SightingRow(
    @PrimaryKey val id: String,
    val objectId: String,
    @Embedded val record: Record,
    @Embedded val photo: Photo,
)

internal data class Timeline(
    @Embedded val item: SavedObject,
    @Relation(parentColumn = "id", entityColumn = "objectId") val rows: List<SightingRow>,
)

@Dao
internal interface ObjectDao {
    @Transaction
    @Query("SELECT * FROM SavedObject")
    fun observe(): Flow<List<Timeline>>

    @Query("SELECT * FROM SavedObject WHERE id = :id")
    suspend fun find(id: String): SavedObject

    @Query("SELECT path FROM Sighting")
    suspend fun paths(): List<String>

    @Insert
    suspend fun insert(item: SavedObject)

    @Insert
    suspend fun insert(row: SightingRow)

    @Update
    suspend fun update(item: SavedObject)

    @Query("DELETE FROM SavedObject WHERE id = :id")
    suspend fun delete(id: String)
}
