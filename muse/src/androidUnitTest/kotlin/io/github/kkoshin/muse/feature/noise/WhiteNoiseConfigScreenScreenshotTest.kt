package io.github.kkoshin.muse.feature.noise

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.muse.core.manager.AccountManager
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.screenshot.MuseSampleData
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.awaitText
import io.github.kkoshin.muse.screenshot.renderAndCapture
import io.github.kkoshin.muse.screenshot.testAccountManager
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the Sound Effect (white-noise config) screen offscreen: empty prompt,
 * typed prompt, and the expanded Duration panel.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*WhiteNoiseConfigScreenScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class WhiteNoiseConfigScreenScreenshotTest {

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
    fun soundEffectEmpty() = renderSoundConfig(
        expectedTexts = listOf("Sound Effect", "Enter prompt", "Paste", "Generate"),
        fileName = "sound-effect-empty.png",
    )

    @Test
    fun soundEffectWithPrompt() = renderSoundConfig(
        fileName = "sound-effect-prompt.png",
        beforeCapture = {
            awaitText("Enter prompt")
            onNode(hasSetTextAction()).performTextInput(MuseSampleData.SOUND_PROMPT)
            awaitText(MuseSampleData.SOUND_PROMPT)
        },
    )

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun soundEffectWithPromptDark() = renderSoundConfig(
        fileName = "sound-effect-prompt-dark.png",
        beforeCapture = {
            awaitText("Enter prompt")
            onNode(hasSetTextAction()).performTextInput(MuseSampleData.SOUND_PROMPT)
            awaitText(MuseSampleData.SOUND_PROMPT)
        },
    )

    @Test
    fun soundEffectDurationPanel() = renderSoundConfig(
        expectedTexts = listOf("Enter prompt", "Auto", "Generate"),
        fileName = "sound-effect-duration.png",
        beforeCapture = {
            onNode(hasSetTextAction()).performTextInput(MuseSampleData.SOUND_PROMPT)
            onNodeWithText("Auto").performClick()
            awaitText("Automatically pick the best duration")
        },
    )

    private fun renderSoundConfig(
        fileName: String,
        expectedTexts: List<String> = emptyList(),
        beforeCapture: AndroidComposeTestRule<*, ComponentActivity>.() -> Unit = {},
    ) {
        compose.renderAndCapture(
            fileName = fileName,
            expectedTexts = expectedTexts,
            koinModule = soundConfigModule(),
            beforeCapture = beforeCapture,
        ) {
            WhiteNoiseConfigScreen(
                onGenerate = { _, _ -> },
                onNavigateToSettings = {},
                onNavigateToApiKeyHelp = {},
            )
        }
    }
}

private fun soundConfigModule(): Module = module {
    single<AccountManager> { testAccountManager(MuseSampleData.API_KEY) }
    single<ToastManager> { NoopToastManager }
}
