package io.github.kkoshin.muse.screenshot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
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
import io.github.kkoshin.muse.database.AppDatabase
import io.github.kkoshin.muse.feature.theme.AppTheme
import io.github.kkoshin.muse.platformbridge.MediaStoreHelper
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.repo.MusePathManager
import io.github.kkoshin.muse.repo.MuseRepo
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okio.Sink
import okio.Source
import org.koin.compose.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module

/**
 * Shared offscreen-screenshot plumbing for the Robolectric screenshot tests.
 *
 * Every screen is rendered with the real composable plus fake providers, so no
 * network, MediaStore or ElevenLabs access happens. PNGs go to
 * `MUSE_SCREENSHOT_DIR` (or `build/screenshots` when unset), matching
 * SettingScreenScreenshotTest.
 */

fun AndroidComposeTestRule<*, ComponentActivity>.renderAndCapture(
    fileName: String,
    expectedTexts: List<String> = emptyList(),
    koinModule: Module = module { },
    beforeCapture: AndroidComposeTestRule<*, ComponentActivity>.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    setContent {
        KoinApplication(configuration = koinConfiguration { modules(koinModule) }) {
            AppTheme {
                content()
            }
        }
    }
    if (expectedTexts.isNotEmpty()) {
        waitUntil(timeoutMillis = 10_000) {
            expectedTexts.all { text ->
                onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }
        }
    }
    beforeCapture()
    waitForIdle()
    saveScreenshot(fileName)
}

fun AndroidComposeTestRule<*, ComponentActivity>.awaitText(text: String) {
    waitUntil(timeoutMillis = 10_000) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
}

private fun AndroidComposeTestRule<*, ComponentActivity>.saveScreenshot(fileName: String) {
    val content = activity.findViewById<ViewGroup>(android.R.id.content)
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

fun testSpeechProcessorManager(
    context: Context,
    ttsProvider: TTSProvider = FakeTtsProvider(),
): SpeechProcessorManager = SpeechProcessorManager(
    appContext = context,
    provider = ttsProvider,
    isolationProvider = FakeAudioIsolationProvider,
    soundEffectProvider = FakeSoundEffectProvider,
    sttProvider = FakeSttProvider,
    mediaStoreHelper = MediaStoreHelper(context),
)

fun testAccountManager(apiKey: String?): AccountManager {
    val accountManager = AccountManager(InMemoryPreferencesDataStore())
    if (apiKey != null) {
        runBlocking { accountManager.setElevenLabsApiKey(apiKey) }
    }
    return accountManager
}

fun testRepo(context: Context): MuseRepo = MuseRepo(
    database = AppDatabase(AndroidSqliteDriver(AppDatabase.Schema, context, null)),
    pathManager = MusePathManager(context),
)

class InMemoryPreferencesDataStore : DataStore<Preferences> {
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

object NoopToastManager : ToastManager {
    override fun show(message: String?) = Unit
}

class FakeTtsProvider(
    private val voices: List<Voice> = emptyList(),
    private val quota: CharacterQuota = CharacterQuota(consumed = 12_345, total = 100_000, status = null),
) : TTSProvider {
    override suspend fun generate(voiceId: String, text: String): Result<TTSResult> =
        Result.failure(UnsupportedOperationException("not used by screenshot tests"))

    override suspend fun queryQuota(): Result<CharacterQuota> = Result.success(quota)

    override suspend fun queryVoices(): Result<List<Voice>> = Result.success(voices)
}

object FakeAudioIsolationProvider : AudioIsolationProvider {
    override suspend fun removeBackgroundNoise(
        audio: Source,
        audioName: String,
    ): Result<ByteArray> = Result.failure(UnsupportedOperationException("not used"))
}

object FakeSoundEffectProvider : SoundEffectProvider {
    override suspend fun makeSoundEffects(
        prompt: String,
        config: SoundEffectConfig,
        target: Sink,
    ): Result<Unit> = Result.failure(UnsupportedOperationException("not used"))
}

object FakeSttProvider : STTProvider {
    override suspend fun transcribeAudio(
        audio: Source,
        audioName: String,
    ): Result<SpeechToTextChunkResponseModel> =
        Result.failure(UnsupportedOperationException("not used"))
}
