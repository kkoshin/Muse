package io.github.kkoshin.muse.feature.dashboard

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.repo.MuseRepo
import io.github.kkoshin.muse.screenshot.MuseSampleData
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.awaitText
import io.github.kkoshin.muse.screenshot.renderAndCapture
import io.github.kkoshin.muse.screenshot.testRepo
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
 * Renders the New project (script creator) screen offscreen: empty draft and a
 * typed draft.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*ScriptCreatorScreenScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class ScriptCreatorScreenScreenshotTest {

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
    fun scriptCreatorEmpty() = renderCreator(
        fileName = "script-creator-empty.png",
        expectedTexts = listOf("Enter text", "Paste", "Import"),
    )

    @Test
    fun scriptCreatorWithText() = renderCreator(
        fileName = "script-creator-text.png",
        beforeCapture = {
            awaitText("Enter text")
            onNode(hasSetTextAction()).performTextInput(MuseSampleData.CREATOR_TEXT)
            awaitText(MuseSampleData.CREATOR_TEXT)
        },
    )

    private fun renderCreator(
        fileName: String,
        expectedTexts: List<String> = emptyList(),
        beforeCapture: androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, ComponentActivity>.() -> Unit = {},
    ) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = testRepo(context)

        compose.renderAndCapture(
            fileName = fileName,
            expectedTexts = expectedTexts,
            koinModule = creatorModule(repo),
            beforeCapture = beforeCapture,
        ) {
            ScriptCreatorScreen(onResult = {})
        }
    }
}

private fun creatorModule(repo: MuseRepo): Module = module {
    single<MuseRepo> { repo }
    single<ToastManager> { NoopToastManager }
}
