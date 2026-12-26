package io.github.vladimirizdinsky.nodestead.core.screenshot

import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import java.util.TimeZone

/** Width of every screenshot (a common phone). */
const val SCREENSHOT_WIDTH_DP = 390

/** Height of a full-screen screenshot. */
const val SCREENSHOT_HEIGHT_DP = 844

/** Language of the texts in the screenshots (the longer Slovak texts show a too narrow layout sooner). */
const val SCREENSHOT_LOCALE = "sk"

/** Screen density of the screenshots: 2 px per dp, sharp enough to read small texts. */
const val SCREENSHOT_DENSITY = "xhdpi"

/** Default font scale of the screenshots; another one is part of the file name ([screenshotFileName]). */
const val SCREENSHOT_FONT_SCALE = 1f

/** A large font scale: every screen also has a screenshot of its main state with it. */
const val SCREENSHOT_LARGE_FONT_SCALE = 2f

/** Default time zone during a screenshot test, so local times do not depend on the machine. */
const val SCREENSHOT_TIME_ZONE = "Europe/Bratislava"

/** Android SDK the screenshots are rendered with (the newest one Robolectric supports). */
const val SCREENSHOT_SDK = 36

/** The two themes every screenshot is taken in; [suffix] ends the file name, [qualifier] sets the system mode. */
enum class ScreenshotTheme(val suffix: String, val qualifier: String) {
    Light("light", "notnight"),
    Dark("dark", "night"),
}

/**
 * File name of a screenshot: `<name>_<theme>.png` with the default [SCREENSHOT_FONT_SCALE], otherwise
 * `<name>_font<scale>_<theme>.png` (e.g. `buttons_font2_light.png`, `buttons_font1.5_dark.png`).
 */
fun screenshotFileName(name: String, theme: ScreenshotTheme, fontScale: Float = SCREENSHOT_FONT_SCALE): String {
    val fontPart = when (fontScale) {
        SCREENSHOT_FONT_SCALE -> ""
        fontScale.toInt().toFloat() -> "_font${fontScale.toInt()}"
        else -> "_font$fontScale"
    }
    return "$name${fontPart}_${theme.suffix}.png"
}

/**
 * Base class of a screenshot test in `androidHostTest`, rendered by Robolectric on the JVM (no emulator) and compared
 * by Roborazzi with the references in the module's `screenshots/` directory.
 *
 * The result is the same on CI and locally: fixed size, density, locale, font scale, SDK and default time zone
 * ([SCREENSHOT_TIME_ZONE], restored after the test); the fonts come with
 * Robolectric's Android runtime (not from the machine); the Compose clock does not advance, so animations (e.g. a
 * progress indicator) are captured at their first frame.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [SCREENSHOT_SDK])
abstract class ScreenshotTest {
    /**
     * The activity hosting the content; library modules have none in their manifest. It gets the platform theme of the
     * app (no action bar), so a dialog window has the platform width and margins as in the app.
     */
    @Before
    fun registerHostActivity() {
        val application = RuntimeEnvironment.getApplication()
        shadowOf(application.packageManager)
            .addActivityIfNotPresent(ComponentName(application, ComponentActivity::class.java))
            .theme = android.R.style.Theme_Material_Light_NoActionBar
    }

    private var originalTimeZone: TimeZone? = null

    /** Sets the default time zone to [SCREENSHOT_TIME_ZONE]; [restoreTimeZone] sets the original one back. */
    @Before
    fun fixTimeZone() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone(SCREENSHOT_TIME_ZONE))
    }

    /** Sets the default time zone of the machine back after the test. */
    @After
    fun restoreTimeZone() {
        originalTimeZone?.let(TimeZone::setDefault)
        originalTimeZone = null
    }

    /**
     * Captures [content] in the light and the dark theme ([SCREENSHOT_WIDTH_DP] × [heightDp], [fontScale]) as
     * [screenshotFileName]: `<name>_light.png` and `<name>_dark.png`, with another font scale e.g.
     * `<name>_font2_light.png`. The system is in the light or the dark mode, so `NodesteadTheme` without arguments
     * follows it. Both pictures are checked before the first failure is thrown.
     *
     * A dialog is drawn in its own window, outside the root of [content]: with [withDialogs] the whole screen is
     * captured – all windows, a dialog with its scrim above the content. A dialog window grows up to the full screen
     * width when its content needs more space (e.g. long buttons); a device first measures it at about 320 dp, so such
     * a dialog is wider here than in the app.
     */
    @OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
    protected fun captureScreenshots(
        name: String,
        heightDp: Int = SCREENSHOT_HEIGHT_DP,
        fontScale: Float = SCREENSHOT_FONT_SCALE,
        withDialogs: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        val failures = ScreenshotTheme.entries.mapNotNull { theme ->
            RuntimeEnvironment.setQualifiers(
                "$SCREENSHOT_LOCALE-w${SCREENSHOT_WIDTH_DP}dp-h${heightDp}dp-${theme.qualifier}-$SCREENSHOT_DENSITY",
            )
            RuntimeEnvironment.setFontScale(fontScale)
            val fileName = screenshotFileName(name, theme, fontScale)
            runCatching {
                runAndroidComposeUiTest<ComponentActivity> {
                    mainClock.autoAdvance = false
                    setContent(content)
                    if (withDialogs) {
                        waitForIdle()
                        captureScreenRoboImage(fileName)
                    } else {
                        onRoot().captureRoboImage(fileName)
                    }
                }
            }.exceptionOrNull()
        }
        failures.firstOrNull()?.let { first ->
            failures.drop(1).forEach(first::addSuppressed)
            throw first
        }
    }
}
