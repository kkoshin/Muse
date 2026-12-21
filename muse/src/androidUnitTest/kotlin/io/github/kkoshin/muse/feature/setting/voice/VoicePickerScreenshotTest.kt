package io.github.kkoshin.muse.feature.setting.voice

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.muse.core.manager.SpeechProcessorManager
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.screenshot.FakeTtsProvider
import io.github.kkoshin.muse.screenshot.MuseSampleData
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.renderAndCapture
import io.github.kkoshin.muse.screenshot.testSpeechProcessorManager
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
 * Renders the Voices picker offscreen with the sample voice list, three of
 * them selected.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*VoicePickerScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class VoicePickerScreenshotTest {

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
    fun voicesWithSelection() = renderVoicePicker("voices-selected.png")

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun voicesWithSelectionDark() = renderVoicePicker("voices-selected-dark.png")

    private fun renderVoicePicker(fileName: String) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        compose.renderAndCapture(
            fileName = fileName,
            expectedTexts = listOf("Voices", "American", "British"),
            koinModule = voicePickerModule(context),
        ) {
            VoicePicker(
                selectedVoiceIds = MuseSampleData.selectedVoiceIds,
                onBack = {},
            )
        }
    }
}

private fun voicePickerModule(context: Context): Module = module {
    single<SpeechProcessorManager> {
        testSpeechProcessorManager(context, FakeTtsProvider(voices = MuseSampleData.voices))
    }
    single<ToastManager> { NoopToastManager }
}
