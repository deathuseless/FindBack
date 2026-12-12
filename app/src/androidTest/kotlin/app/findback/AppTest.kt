package app.findback

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun registrationOffersImportBeforeCameraPermission() {
        compose.waitUntil(10000) {
            compose.onAllNodes(hasText("Get started") or hasText("My objects")).fetchSemanticsNodes().isNotEmpty()
        }
        if (compose.onAllNodes(hasText("Get started")).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Get started").performScrollTo().performClick()
        }
        compose.waitUntil(10000) {
            compose.onAllNodes(hasText("Save object")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Save object").performClick()
        compose.onNodeWithText("Import photo").assertExists()
        compose.onNodeWithText("Object name *").performTextInput("Black Calculator")
        compose.onNodeWithText("Place label *").performTextInput("Bedroom / Bookshelf")
        compose.onNodeWithText("Low").assertIsOn()
        compose.onNodeWithText("Save").performScrollTo()
        compose.onNodeWithText("High").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.onNodeWithText("High").assertIsOn()
        compose.onNodeWithText("Low").assertIsOff()
        compose.onNodeWithText("Back").performClick()
        compose.onNodeWithText("Ask FindBack").assertExists()
    }
}
