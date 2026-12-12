package app.findback.domain

import java.io.File
import kotlinx.coroutines.flow.Flow

enum class Priority { LOW, MEDIUM, HIGH }
enum class Source { CAMERA, PHOTO_PICKER }

data class Keywords(val aliases: String = "", val tags: String = "")

data class Identity(
    val name: String = "",
    val description: String = "",
    val keywords: Keywords = Keywords(),
    val priority: Priority = Priority.LOW,
)

data class Place(val label: String = "", val note: String = "")
data class Evidence(val file: File, val source: Source)
data class Sighting(val id: String, val time: Long, val place: Place, val photo: Evidence)

data class Memory(val id: String, val identity: Identity, val history: List<Sighting>) {
    val latest get() = history.first()
}

interface ObjectRepository {
    val memories: Flow<List<Memory>>
    suspend fun record(id: String?, identity: Identity, place: Place, photo: Evidence): String
    suspend fun edit(id: String, identity: Identity)
    suspend fun delete(id: String)
}
