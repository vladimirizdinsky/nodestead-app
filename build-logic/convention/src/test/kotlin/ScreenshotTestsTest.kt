import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenshotTestsTest {
    @Test
    fun reportDirectoryIsUnderRootReports() {
        assertEquals(
            "build/reports/roborazzi/feature-maintenance",
            screenshotReportDirectoryFor(":feature:maintenance"),
        )
    }

    @Test
    fun reportDirectoryOfSingleSegmentPath() {
        assertEquals("build/reports/roborazzi/composeApp", screenshotReportDirectoryFor(":composeApp"))
    }
}
