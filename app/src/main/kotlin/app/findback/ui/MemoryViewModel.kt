package app.findback.ui

import android.app.Application
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.findback.FindBack
import app.findback.R
import app.findback.data.Transform
import app.findback.domain.Evidence
import app.findback.domain.Identity
import app.findback.domain.Memory
import app.findback.domain.Place
import app.findback.domain.Source
import app.findback.search.FastFind
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

internal enum class Screen { INTRO, HOME, DETAIL, CREATE, EDIT, ADD, CAMERA }

internal data class Gallery(val records: List<Memory>, val matches: List<Memory>)

internal class MemoryViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as FindBack
    private val preferences = app.getSharedPreferences("intro", 0)
    private val repository = app.repository
    private val images = app.images
    private var returnTo = Screen.CREATE

    var screen by mutableStateOf(if (preferences.contains("seen")) Screen.HOME else Screen.INTRO)
        private set
    var selected by mutableStateOf<String?>(null)
        private set
    var identity by mutableStateOf(Identity())
    var place by mutableStateOf(Place())
    var photo by mutableStateOf<Evidence?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<Int?>(null)
    val query = MutableStateFlow("")
    val gallery = combine(repository.memories, query) { records, text ->
        Gallery(records, if (text.isBlank()) records else FastFind.search(text, records))
    }.flowOn(Dispatchers.Default).catch {
        message = R.string.read_error
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch(Dispatchers.IO) { images.clear() }
    }

    fun start() {
        preferences.edit { putBoolean("seen", true) }
        screen = Screen.HOME
    }

    fun open(target: Screen, memory: Memory? = null) {
        if (busy) return
        message = null
        selected = memory?.id
        identity = memory?.identity ?: Identity()
        place = Place()
        replace(null)
        screen = target
    }

    fun camera() {
        returnTo = screen
        screen = Screen.CAMERA
    }

    fun back() {
        if (busy) return
        message = null
        when (screen) {
            Screen.CAMERA -> screen = returnTo
            Screen.ADD, Screen.EDIT -> {
                replace(null)
                screen = Screen.DETAIL
            }
            else -> open(Screen.HOME)
        }
    }

    fun pick(uri: Uri) = perform(R.string.photo_error) {
        replace(withContext(Dispatchers.IO) { images.pick(uri) })
    }

    fun transform(action: Transform) = perform(R.string.photo_error) {
        val current = requireNotNull(photo)
        replace(withContext(Dispatchers.IO) { images.prepare(current, action) })
    }

    fun capture(controller: LifecycleCameraController) = perform(R.string.camera_error) {
        val temp = withContext(Dispatchers.IO) { images.temporary() }
        try {
            suspendCancellableCoroutine { continuation ->
                controller.takePicture(
                    ImageCapture.OutputFileOptions.Builder(temp).build(),
                    ContextCompat.getMainExecutor(app),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                            continuation.resume(Unit)
                        }

                        override fun onError(exception: ImageCaptureException) {
                            continuation.resumeWithException(exception)
                        }
                    },
                )
            }
            replace(withContext(Dispatchers.IO) { images.prepare(Evidence(temp, Source.CAMERA)) })
            screen = returnTo
        } finally {
            withContext(Dispatchers.IO) { temp.delete() }
        }
    }

    fun save() = perform(R.string.save_error) {
        if (screen == Screen.EDIT) {
            repository.edit(requireNotNull(selected), identity)
        } else {
            selected = repository.record(selected, identity, place, requireNotNull(photo))
        }
        replace(null)
        screen = Screen.DETAIL
        message = R.string.saved
    }

    fun delete() = perform(R.string.delete_error) {
        repository.delete(requireNotNull(selected))
        selected = null
        screen = Screen.HOME
        message = R.string.deleted
    }

    private fun replace(next: Evidence?) {
        val previous = photo
        photo = next
        if (previous != null) viewModelScope.launch(Dispatchers.IO) { previous.file.delete() }
    }

    private fun perform(error: Int, action: suspend () -> Unit) {
        if (busy) return
        busy = true
        message = null
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                message = error
            } finally {
                busy = false
            }
        }
    }
}
