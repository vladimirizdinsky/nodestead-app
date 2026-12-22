package io.github.vladimirizdinsky.nodestead.core.screenshot

import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/** Width of every screenshot (a common phone). */
const val SCREENSHOT_WIDTH_DP = 390

/** Height of a full-screen screenshot. */
const val SCREENSHOT_HEIGHT_DP = 844

/** Language of the texts in the screenshots (the longer Slovak texts show a too narrow layout sooner). */
const val SCREENSHOT_LOCALE = "sk"

/** Screen density of the screenshots: 2 px per dp, sharp enough to read small texts. */
const val SCREENSHOT_DENSITY = "xhdpi"

/** Font scale of the screenshots. */
const val SCREENSHOT_FONT_SCALE = 1f

/** Android SDK the screenshots are rendered with (the newest one Robolectric supports). */
const val SCREENSHOT_SDK = 36

/** The two themes every screenshot is taken in; [suffix] ends the file name, [qualifier] sets the system mode. */
enum class ScreenshotTheme(val suffix: String, val qualifier: String) {
    Light("light", "notnight"),
    Dark("dark", "night"),
}

/**
 * Base class of a screenshot test in `androidHostTest`, rendered by Robolectric on the JVM (no emulator) and compared
 * by Roborazzi with the references in the module's `screenshots/` directory.
 *
 * The result is the same on CI and locally: fixed size, density, locale, font scale and SDK; the fonts come with
 * Robolectric's Android runtime (not from the machine); the Compose clock does not advance, so animations (e.g. a
 * progress indicator) are captured at their first frame.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [SCREENSHOT_SDK])
abstract class ScreenshotTest {
    /** The activity hosting the content; library modules have none in their manifest. */
    @Before
    fun registerHostActivity() {
        val application = RuntimeEnvironment.getApplication()
        shadowOf(application.packageManager)
            .addActivityIfNotPresent(ComponentName(application, ComponentActivity::class.java))
    }

    /**
     * Captures [content] as `<name>_light.png` and `<name>_dark.png` ([SCREENSHOT_WIDTH_DP] × [heightDp]). The system
     * is in the light or the dark mode, so `NodesteadTheme` without arguments follows it. Both pictures are checked
     * before the first failure is thrown.
     */
    @OptIn(ExperimentalTestApi::class)
    protected fun captureScreenshots(
        name: String,
        heightDp: Int = SCREENSHOT_HEIGHT_DP,
        content: @Composable () -> Unit,
    ) {
        val failures = ScreenshotTheme.entries.mapNotNull { theme ->
            RuntimeEnvironment.setQualifiers(
                "$SCREENSHOT_LOCALE-w${SCREENSHOT_WIDTH_DP}dp-h${heightDp}dp-${theme.qualifier}-$SCREENSHOT_DENSITY",
            )
            RuntimeEnvironment.setFontScale(SCREENSHOT_FONT_SCALE)
            runCatching {
                runAndroidComposeUiTest<ComponentActivity> {
                    mainClock.autoAdvance = false
                    setContent(content)
                    onRoot().captureRoboImage("${name}_${theme.suffix}.png")
                }
            }.exceptionOrNull()
        }
        failures.firstOrNull()?.let { first ->
            failures.drop(1).forEach(first::addSuppressed)
            throw first
        }
    }
}
