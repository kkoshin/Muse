package io.github.kkoshin.muse.feature.setting

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.elevenlabs.model.SpeechToTextChunkResponseModel
import io.github.kkoshin.muse.core.manager.AccountManager
import io.github.kkoshin.muse.core.manager.SpeechProcessorManager
import io.github.kkoshin.muse.core.provider.AudioIsolationProvider
import io.github.kkoshin.muse.core.provider.CharacterQuota
import io.github.kkoshin.muse.core.provider.STTProvider
import io.github.kkoshin.muse.core.provider.SoundEffectConfig
import io.github.kkoshin.muse.core.provider.SoundEffectProvider
import io.github.kkoshin.muse.core.provider.TTSProvider
import io.github.kkoshin.muse.core.provider.TTSResult
import io.github.kkoshin.muse.core.provider.Voice
import io.github.kkoshin.muse.feature.theme.AppTheme
import io.github.kkoshin.muse.platformbridge.MediaStoreHelper
import io.github.kkoshin.muse.platformbridge.ToastManager
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okio.Sink
import okio.Source
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinApplication
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real settings screen offscreen with Robolectric, so the settings
 * UI can be checked without building/installing an APK.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*SettingScreenScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class SettingScreenScreenshotTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun resetKoin() {
        // Koin's Compose application starts a process-wide context on first
        // composition and does not stop it when the composition is disposed.
        // Clear it so each screenshot gets its own fakes.
        runCatching { stopKoin() }
    }

    @After
    fun tearDownKoin() {
        runCatching { stopKoin() }
    }

    @Test
    fun settingsWithoutApiKey() = renderSettings(
        apiKey = null,
        expectedTexts = listOf("Not set"),
        fileName = "settings-api-key-not-set.png",
    )

    @Test
    fun settingsWithApiKey() = renderSettings(
        apiKey = "sk_test_1234567890",
        expectedTexts = listOf("87655/100000", "No voices selected"),
        fileName = "settings-api-key-set.png",
    )

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun settingsWithoutApiKeyDark() = renderSettings(
        apiKey = null,
        expectedTexts = listOf("Not set"),
        fileName = "settings-api-key-not-set-dark.png",
    )

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun settingsWithApiKeyDark() = renderSettings(
        apiKey = "sk_test_1234567890",
        expectedTexts = listOf("87655/100000", "No voices selected"),
        fileName = "settings-api-key-set-dark.png",
    )

    private fun renderSettings(
        apiKey: String?,
        expectedTexts: List<String>,
        fileName: String,
    ) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val testModule = buildTestModule(context, apiKey)

        compose.setContent { ScreenshotContent(testModule) }
        compose.waitUntil(timeoutMillis = 10_000) {
            expectedTexts.all { text ->
                compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }
        }

        saveScreenshot(fileName)
    }

    private fun saveScreenshot(fileName: String) {
        val content = compose.activity.findViewById<ViewGroup>(android.R.id.content)
        val view = content.getChildAt(0)
        check(view.width > 0 && view.height > 0) {
            "Compose content is not laid out: ${view.width}x${view.height}"
        }

        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))

        val outputDirectory = System.getenv("MUSE_SCREENSHOT_DIR")
            ?.let(::File)
            ?: File(System.getProperty("user.dir"), "build/screenshots")
        val output = File(outputDirectory, fileName)
        output.parentFile?.mkdirs()
        FileOutputStream(output).use { stream ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                "Failed to encode screenshot"
            }
        }
        bitmap.recycle()
        println("saved screenshot: ${output.absolutePath} (${view.width}x${view.height})")
    }
}

@Composable
private fun ScreenshotContent(testModule: Module) {
    KoinApplication(configuration = koinConfiguration { modules(testModule) }) {
        AppTheme {
            SettingScreen(
                args = SettingArgs(),
                versionName = "0.2.1",
                versionCode = 8,
                folderPath = "/storage/emulated/0/Music/Muse",
                onLaunchVoiceScreen = {},
                onLaunchOpenSourceScreen = {},
                onOpenURL = {},
            )
        }
    }
}

private fun buildTestModule(context: Context, apiKey: String?): Module {
    val accountManager = AccountManager(InMemoryPreferencesDataStore())
    if (apiKey != null) {
        runBlocking { accountManager.setElevenLabsApiKey(apiKey) }
    }

    val speechProcessorManager = SpeechProcessorManager(
        appContext = context,
        provider = FakeTtsProvider,
        isolationProvider = FakeAudioIsolationProvider,
        soundEffectProvider = FakeSoundEffectProvider,
        sttProvider = FakeSttProvider,
        mediaStoreHelper = MediaStoreHelper(context),
    )

    return module {
        single { accountManager }
        single { speechProcessorManager }
        single<ToastManager> { NoopToastManager }
    }
}

private class InMemoryPreferencesDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow<Preferences>(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences,
    ): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

private object FakeTtsProvider : TTSProvider {
    override suspend fun generate(voiceId: String, text: String): Result<TTSResult> =
        Result.failure(UnsupportedOperationException("not used by the settings screen"))

    override suspend fun queryQuota(): Result<CharacterQuota> =
        Result.success(CharacterQuota(consumed = 12_345, total = 100_000, status = null))

    override suspend fun queryVoices(): Result<List<Voice>> = Result.success(emptyList())
}

private object FakeAudioIsolationProvider : AudioIsolationProvider {
    override suspend fun removeBackgroundNoise(
        audio: Source,
        audioName: String,
    ): Result<ByteArray> = Result.failure(UnsupportedOperationException("not used"))
}

private object FakeSoundEffectProvider : SoundEffectProvider {
    override suspend fun makeSoundEffects(
        prompt: String,
        config: SoundEffectConfig,
        target: Sink,
    ): Result<Unit> = Result.failure(UnsupportedOperationException("not used"))
}

private object FakeSttProvider : STTProvider {
    override suspend fun transcribeAudio(
        audio: Source,
        audioName: String,
    ): Result<SpeechToTextChunkResponseModel> =
        Result.failure(UnsupportedOperationException("not used"))
}

private object NoopToastManager : ToastManager {
    override fun show(message: String?) = Unit
}
