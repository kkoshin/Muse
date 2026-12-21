package io.github.kkoshin.muse.feature.dashboard

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import io.github.kkoshin.muse.platformbridge.ToastManager
import io.github.kkoshin.muse.repo.MuseRepo
import io.github.kkoshin.muse.repo.model.Script
import io.github.kkoshin.muse.screenshot.MuseSampleData
import io.github.kkoshin.muse.screenshot.NoopToastManager
import io.github.kkoshin.muse.screenshot.renderAndCapture
import io.github.kkoshin.muse.screenshot.testRepo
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
 * Renders the Projects (dashboard) screen offscreen: the empty state and the
 * list state. The sample scripts mirror the Open Design prototype.
 *
 * Run:
 *   MUSE_SCREENSHOT_DIR=/absolute/output/dir \
 *     ./gradlew :muse:testDebugUnitTest --tests '*DashboardScreenScreenshotTest*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xhdpi")
class DashboardScreenScreenshotTest {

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
    fun dashboardEmpty() = renderDashboard(
        scripts = emptyList(),
        expectedTexts = listOf("Projects", "No projects :("),
        fileName = "dashboard-empty.png",
    )

    @Test
    fun dashboardWithScripts() = renderDashboard(
        scripts = MuseSampleData.scripts,
        expectedTexts = listOf("Projects") + MuseSampleData.scripts.map { it.summary },
        fileName = "dashboard-scripts.png",
    )

    @Test
    @Config(sdk = [34], qualifiers = "w411dp-h891dp-night-xhdpi")
    fun dashboardWithScriptsDark() = renderDashboard(
        scripts = MuseSampleData.scripts,
        expectedTexts = listOf("Projects") + MuseSampleData.scripts.map { it.summary },
        fileName = "dashboard-scripts-dark.png",
    )

    private fun renderDashboard(
        scripts: List<Script>,
        expectedTexts: List<String>,
        fileName: String,
    ) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = testRepo(context)
        runBlocking { scripts.forEach { repo.insertScript(it) } }

        compose.renderAndCapture(
            fileName = fileName,
            expectedTexts = expectedTexts,
            koinModule = dashboardModule(repo),
        ) {
            DashboardScreen(
                initScriptId = null,
                onLaunchEditor = {},
                onCreateScriptRequest = {},
                onLaunchSettingsPage = {},
                onLaunchAudioIsolation = {},
                onLaunchWhiteNoise = {},
            )
        }
    }
}

private fun dashboardModule(repo: MuseRepo): Module = module {
    single<MuseRepo> { repo }
    single<ToastManager> { NoopToastManager }
    viewModel { DashboardViewModel(get()) }
}
