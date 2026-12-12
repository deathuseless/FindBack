package app.findback.ui

import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.findback.R
import java.util.concurrent.ExecutionException

@Composable
internal fun Camera(model: MemoryViewModel) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val controller = remember(context) { LifecycleCameraController(context) }
    val preview = remember(context) { PreviewView(context) }

    DisposableEffect(controller, owner) {
        var active = true
        try {
            controller.setEnabledUseCases(CameraController.IMAGE_CAPTURE)
            controller.bindToLifecycle(owner)
            preview.controller = controller
            val ready = controller.initializationFuture
            ready.addListener({
                if (active) {
                    try {
                        ready.get()
                        if (controller.cameraInfo == null) model.message = R.string.camera_error
                    } catch (failure: ExecutionException) {
                        model.message = R.string.camera_error
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        } catch (failure: RuntimeException) {
            model.message = R.string.camera_error
        }
        onDispose {
            active = false
            preview.controller = null
            controller.unbind()
        }
    }
    Column {
        AndroidView(factory = { preview }, modifier = Modifier.fillMaxWidth().weight(1f))
        PrimaryAction(R.string.shutter, { model.capture(controller) }, enabled = !model.busy)
    }
}
