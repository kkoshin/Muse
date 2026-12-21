package io.github.kkoshin.muse.feature.editor

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.muse.core.manager.AccountManager
import io.github.kkoshin.muse.core.manager.SpeechProcessorManager
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.repo.MuseRepo
import io.github.kkoshin.muse.repo.model.Script
import io.github.kkoshin.muse.screenshot.MuseSampleData
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.awaitText
import io.github.kkoshin.muse.screenshot.renderAndCapture
import io.github.kkoshin.muse.screenshot.testAccountManager
import io.github.kkoshin.muse.screenshot.testRepo
import io.github.kkoshin.muse.screenshot.testSpeechProcessorManager
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the Editor screen offscreen in Reading and Dictation mode.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*EditorScreenScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class EditorScreenScreenshotTest {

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
    fun editorReading() = renderEditor(
        script = MuseSampleData.scripts.first(),
        expectedTexts = listOf("Editor", "Reading", "Dictation", MuseSampleData.scripts.first().text),
        fileName = "editor-reading.png",
    )

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun editorReadingDark() = renderEditor(
        script = MuseSampleData.scripts.first(),
        expectedTexts = listOf("Editor", "Reading", "Dictation", MuseSampleData.scripts.first().text),
        fileName = "editor-reading-dark.png",
    )

    @Test
    fun editorDictation() = renderEditor(
        script = MuseSampleData.scripts.first(),
        expectedTexts = listOf("Editor", "Reading", "Dictation", MuseSampleData.scripts.first().text),
        fileName = "editor-dictation.png",
        beforeCapture = {
            onNodeWithText("Dictation").performClick()
            awaitText("Welcome")
        },
    )

    private fun renderEditor(
        script: Script,
        expectedTexts: List<String>,
        fileName: String,
        beforeCapture: AndroidComposeTestRule<*, ComponentActivity>.() -> Unit = {},
    ) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = testRepo(context)
        runBlocking { repo.insertScript(script) }

        compose.renderAndCapture(
            fileName = fileName,
            expectedTexts = expectedTexts,
            koinModule = editorModule(context, repo),
            beforeCapture = beforeCapture,
        ) {
            EditorScreen(
                args = EditorArgs(scriptId = script.id.toString()),
                onExportRequest = { _, _ -> },
                onPickVoice = {},
                onNavigateToSettings = {},
                onNavigateToApiKeyHelp = {},
            )
        }
    }
}

private fun editorModule(context: Context, repo: MuseRepo): Module = module {
    single<MuseRepo> { repo }
    single<SpeechProcessorManager> { testSpeechProcessorManager(context) }
    single<AccountManager> { testAccountManager(MuseSampleData.API_KEY) }
    single<ToastManager> { NoopToastManager }
    viewModel { EditorViewModel(get(), get()) }
}
