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

        assertEquals(
            listOf("https://github.com/gregoruu/MAD-2026-group/blob/main/docs/privacy-policy.md"),
            openedUris
        )
    }

    @Test
    fun termsOfServiceLinkOpensPublishedTerms() {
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

        compose.onNodeWithText("Read the Terms of Service")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()

        assertEquals(
            listOf("https://github.com/gregoruu/MAD-2026-group/blob/main/docs/terms-of-service.md"),
            openedUris
        )
    }

    @Test
    fun termsOfServiceLinkDoesNotCrashWhenNoAppCanOpenIt() {
        var attempts = 0
        val uriHandler = object : UriHandler {
            override fun openUri(uri: String) {
                attempts++
                throw IllegalArgumentException("No activity can open this URI")
            }
        }

        compose.setContent {
            CompositionLocalProvider(LocalUriHandler provides uriHandler) {
                MovaraTheme {
                    AboutScreen(onBack = {})
                }
            }
        }

        compose.onNodeWithText("Read the Terms of Service")
            .performScrollTo()
            .performClick()

        compose.waitForIdle()
        assertEquals(1, attempts)
        compose.onNodeWithText("Read the Terms of Service").assertIsDisplayed()
    }

    @Test
    fun privacyPolicyLinkDoesNotCrashWhenNoAppCanOpenIt() {
        var attempts = 0
        val uriHandler = object : UriHandler {
            override fun openUri(uri: String) {
                attempts++
                throw IllegalArgumentException("No activity can open this URI")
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
            .performClick()

        compose.waitForIdle()
        assertEquals(1, attempts)
        compose.onNodeWithText("Read the Privacy Policy").assertIsDisplayed()
    }
}
