package io.github.kkoshin.muse.feature.setting

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.renderAndCapture
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the About API Key help screen offscreen.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*ApiKeyHelpScreenScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ApiKeyHelpScreenScreenshotTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun resetKoin() {
        runCatching { stopKoin() }
    }

    @After
    fun tearDownKoin() {
        runCatching { stopKoin() }
    }

    @Test
    fun apiKeyHelp() = renderApiKeyHelp("api-key-help.png")

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun apiKeyHelpDark() = renderApiKeyHelp("api-key-help-dark.png")

    private fun renderApiKeyHelp(fileName: String) {
        compose.renderAndCapture(
            fileName = fileName,
            expectedTexts = listOf("About API Key"),
            koinModule = module {
                single<ToastManager> { NoopToastManager }
            },
        ) {
            ApiKeyHelpScreen(
                onGoToSettings = {},
                onOpenURL = {},
            )
        }
    }
}
