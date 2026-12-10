package ee.movara.app.ui.about

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ee.movara.app.ui.theme.MovaraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AboutScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun privacyPolicyLinkOpensPublishedPolicy() {
        val openedUris = mutableListOf<String>()
        val uriHandler = object : UriHandler {
            override fun openUri(uri: String) {
                openedUris += uri
            }
        }

        compose.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                MovaraTheme {
                    AboutScreen(onBack = {})
                }
            }
        }

        compose.onNodeWithText("Read the Privacy Policy")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals(listOf(PRIVACY_POLICY_URL), openedUris)
    }
}
