package app.findback.data

import androidx.room.withTransaction
import app.findback.domain.Evidence
import app.findback.domain.Identity
import app.findback.domain.Memory
import app.findback.domain.ObjectRepository
import app.findback.domain.Place
import app.findback.domain.Sighting
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class LocalRepository(
    private val database: MemoryDatabase,
    private val photos: PhotoStore,
) : ObjectRepository {
    private val dao = database.objects()
    private val writes = Mutex()

    override val memories = dao.observe()
        .onStart { writes.withLock { photos.prune(dao.paths()) } }
        .map { timelines ->
            timelines.map { timeline ->
                val history = timeline.rows.map { row ->
                    val evidence = Evidence(photos.resolve(row.photo.path), row.photo.source)
                    Sighting(row.id, row.record.recordedAt, row.record.place, evidence)
                }.sortedWith(compareByDescending<Sighting> { it.time }.thenBy { it.id })

                Memory(timeline.item.id, timeline.item.details.identity(), history)
            }.sortedWith(compareByDescending<Memory> { it.latest.time }.thenBy { it.id })
        }.flowOn(Dispatchers.IO)

    override suspend fun record(id: String?, identity: Identity, place: Place, photo: Evidence) =
        withContext(Dispatchers.IO + NonCancellable) {
            require(place.label.isNotBlank())
            val details = identity.validated()
            val key = id ?: UUID.randomUUID().toString()
            writes.withLock {
                val file = photos.save(photo.file)
                val now = System.currentTimeMillis()
                try {
                    database.withTransaction {
                        if (id == null) {
                            dao.insert(SavedObject(key, details, now, now))
                        } else {
                            dao.update(dao.find(key).copy(updatedAt = now))
                        }
                        val row = SightingRow(
                            UUID.randomUUID().toString(),
                            key,
                            Record(now, place.copy(label = place.label.trim())),
                            Photo(file.name, photo.source),
                        )
                        dao.insert(row)
                    }
                } catch (failure: Exception) {
                    file.delete()
                    throw failure
                }
            }
            key
        }

    override suspend fun edit(id: String, identity: Identity) {
        database.withTransaction {
            val item = dao.find(id)
            dao.update(item.copy(details = identity.validated(), updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun delete(id: String) {
        withContext(Dispatchers.IO + NonCancellable) {
            writes.withLock {
                dao.delete(id)
                photos.prune(dao.paths())
            }
        }
    }

    private fun Identity.validated(): Details {
        require(name.isNotBlank())
        return Details(name.trim(), description.trim(), keywords, priority)
    }
}
