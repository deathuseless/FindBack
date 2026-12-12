package app.findback

import android.app.Application
import androidx.room.Room
import app.findback.data.Images
import app.findback.data.LocalRepository
import app.findback.data.MemoryDatabase
import app.findback.data.PhotoStore
import app.findback.domain.ObjectRepository
import java.io.File

class FindBack : Application() {
    internal val images by lazy { Images(this) }
    internal val repository: ObjectRepository by lazy {
        val database = Room.databaseBuilder(this, MemoryDatabase::class.java, "memory.db").build()
        LocalRepository(database, PhotoStore(File(filesDir, "photos")))
    }
}
