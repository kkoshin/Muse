package io.github.kkoshin.muse.feature.setting

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.muse.core.manager.AccountManager
import io.github.kkoshin.muse.core.manager.SpeechProcessorManager
import io.github.kkoshin.muse.core.provider.CharacterQuota
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.screenshot.FakeTtsProvider
import io.github.kkoshin.muse.screenshot.MuseSampleData
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.renderAndCapture
import io.github.kkoshin.muse.screenshot.testAccountManager
import io.github.kkoshin.muse.screenshot.testSpeechProcessorManager
import kotlinx.coroutines.runBlocking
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
 * Renders the Settings screen in the "API key set, voices picked" state that
 * the Open Design prototype shows: masked key, quota, three selected voices,
 * current version and export folder.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*SettingsWithVoicesScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class SettingsWithVoicesScreenshotTest {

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
    fun settingsWithKeyAndVoices() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val speechProcessorManager = testSpeechProcessorManager(
            context,
            FakeTtsProvider(
                voices = MuseSampleData.voices,
                quota = CharacterQuota(consumed = 12_345, total = 100_000, status = null),
            ),
        )
        runBlocking { speechProcessorManager.updateAvailableVoice(MuseSampleData.selectedVoiceIds) }

        compose.renderAndCapture(
            fileName = "settings-with-key-and-voices.png",
            expectedTexts = listOf("Setting", "87655/100000", "3 voice(s) selected"),
            koinModule = settingsModule(speechProcessorManager),
        ) {
            SettingScreen(
                args = SettingArgs(),
                versionName = "0.2.2",
                versionCode = 9,
                folderPath = "/storage/emulated/0/Music/μ's",
                onLaunchVoiceScreen = {},
                onLaunchOpenSourceScreen = {},
                onOpenURL = {},
            )
        }
    }
}

private fun settingsModule(speechProcessorManager: SpeechProcessorManager): Module = module {
    single<SpeechProcessorManager> { speechProcessorManager }
    single<AccountManager> { testAccountManager(MuseSampleData.API_KEY) }
    single<ToastManager> { NoopToastManager }
}
