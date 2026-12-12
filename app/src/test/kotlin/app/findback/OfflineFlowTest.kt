package app.findback

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w320dp-h480dp-night")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OfflineFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun importSaveAskAndUpdateHistory() {
        val original = File(compose.activity.cacheDir, "local.jpg")
        original.outputStream().use {
            Bitmap.createBitmap(100, 80, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
        click("Get started")
        click("Save object")
        click("Camera")
        compose.runOnIdle {
            val request = shadowOf(compose.activity).lastRequestedPermission
            compose.activity.activityResultRegistry.dispatchResult(request.requestCode, false)
        }
        awaitText(compose.activity.getString(R.string.denied))
        importPhoto(original)
        enter("Object name *", "Black Calculator")
        enter("Place label *", "Bedroom / Bookshelf")
        click("High")
        click("Save")
        awaitText("Last recorded at Bedroom / Bookshelf")
        awaitText("High")
        compose.onNodeWithText("Back").performClick()
        enter("Ask FindBack", "Where did I last put my calculator?")
        awaitText("I found “Black Calculator”.")
        click("Black Calculator")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("New sighting"))
        click("New sighting")
        importPhoto(original)
        enter("Place label *", "School / Desk")
        click("Save")
        awaitText("Last recorded at School / Desk")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Recorded at Bedroom / Bookshelf"))
        awaitText("Recorded at Bedroom / Bookshelf")
    }

    private fun importPhoto(original: File) {
        click("Import photo")
        compose.runOnIdle {
            val activity = shadowOf(compose.activity)
            val request = activity.nextStartedActivityForResult
            activity.receiveResult(request.intent, Activity.RESULT_OK, Intent().setData(Uri.fromFile(original)))
        }
        awaitText("Rotate")
    }

    private fun enter(label: String, value: String) {
        awaitText(label)
        compose.onNodeWithText(label).performScrollTo().performTextInput(value)
    }

    private fun click(text: String) {
        awaitText(text)
        compose.onNodeWithText(text).performScrollTo().performClick()
    }

    private fun awaitText(text: String) {
        compose.waitUntil(10000) {
            compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
