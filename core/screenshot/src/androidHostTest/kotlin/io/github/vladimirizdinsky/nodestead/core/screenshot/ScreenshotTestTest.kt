package io.github.vladimirizdinsky.nodestead.core.screenshot

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class ScreenshotTestTest {
    @Test
    fun fileNameWithDefaultFontScaleHasOnlyTheTheme() {
        assertEquals("buttons_light.png", screenshotFileName("buttons", ScreenshotTheme.Light))
        assertEquals("buttons_dark.png", screenshotFileName("buttons", ScreenshotTheme.Dark, SCREENSHOT_FONT_SCALE))
    }

    @Test
    fun fileNameWithAnotherFontScaleContainsTheScale() {
        assertEquals("buttons_font2_light.png", screenshotFileName("buttons", ScreenshotTheme.Light, 2f))
        assertEquals("buttons_font1.5_dark.png", screenshotFileName("buttons", ScreenshotTheme.Dark, 1.5f))
    }

    @Test
    fun timeZoneIsFixedDuringTheTestAndRestoredAfterIt() {
        val original = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
        try {
            // only the @Before / @After methods are called directly, Robolectric does not run this instance
            val test = object : ScreenshotTest() {}
            test.fixTimeZone()
            assertEquals(SCREENSHOT_TIME_ZONE, TimeZone.getDefault().id)
            test.restoreTimeZone()
            assertEquals("America/New_York", TimeZone.getDefault().id)
        } finally {
            TimeZone.setDefault(original)
        }
    }
}
