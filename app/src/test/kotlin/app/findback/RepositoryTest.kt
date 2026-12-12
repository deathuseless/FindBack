package app.findback

import android.content.Context
import android.graphics.Bitmap
import androidx.room.Room
import app.findback.data.Images
import app.findback.data.LocalRepository
import app.findback.data.MemoryDatabase
import app.findback.data.PhotoStore
import app.findback.domain.Evidence
import app.findback.domain.Identity
import app.findback.domain.Place
import app.findback.domain.Priority
import app.findback.domain.Source
import app.findback.search.FastFind
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepositoryTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val root get() = File(context.filesDir, "photos")

    @Test
    fun reopenRecordSearchEditAndDelete() = runBlocking {
        val original = File(context.cacheDir, "input.jpg")
        original.outputStream().use {
            Bitmap.createBitmap(60, 40, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
        val photo = Images(context).prepare(Evidence(original, Source.PHOTO_PICKER))
        val identity = Identity("Black Calculator")
        val first = Room.databaseBuilder(context, MemoryDatabase::class.java, "test.db").build()
        val id = LocalRepository(first, PhotoStore(root)).record(null, identity, Place("Bedroom / Bookshelf"), photo)
        first.close()

        val reopened = Room.databaseBuilder(context, MemoryDatabase::class.java, "test.db").build()
        try {
            val repository = LocalRepository(reopened, PhotoStore(root))
            val orphan = File(root, "interrupted.tmp").apply { writeText("unfinished") }
            val records = repository.memories.first()
            val result = FastFind.search("Where did I last put my calculator?", records).single()
            assertEquals("Bedroom / Bookshelf", result.latest.place.label)
            assertEquals(60, Images.decode(result.latest.photo.file, 128)?.width)
            assertFalse(orphan.exists())

            repository.record(id, identity, Place("School / Desk"), photo)
            repository.edit(id, identity.copy(priority = Priority.HIGH))
            val updated = FastFind.search("calculator", repository.memories.first()).single()
            assertEquals(Priority.HIGH, updated.identity.priority)
            assertEquals(listOf("School / Desk", "Bedroom / Bookshelf"), updated.history.map { it.place.label })
            assertEquals(2, root.listFiles()?.size)
            repository.delete(id)
            assertTrue(repository.memories.first().isEmpty())
            assertTrue(reopened.objects().paths().isEmpty())
            assertEquals(0, root.listFiles()?.size)
            assertTrue(original.exists())
        } finally {
            reopened.close()
        }
    }

    @Test
    fun failedTransactionDoesNotLeakPhoto() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(context, MemoryDatabase::class.java).build()
        try {
            val repository = LocalRepository(database, PhotoStore(root))
            val input = File(context.cacheDir, "input.jpg").apply { writeText("fixture") }
            val failure = runCatching {
                repository.record("absent", Identity("Bag"), Place("Hall"), Evidence(input, Source.CAMERA))
            }
            assertTrue(failure.isFailure)
            assertEquals(0, root.listFiles()?.size)
            assertTrue(repository.memories.first().isEmpty())
        } finally {
            database.close()
        }
    }
}
