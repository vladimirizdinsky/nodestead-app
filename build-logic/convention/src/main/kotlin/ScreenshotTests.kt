import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Project
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Module with the shared screenshot test helper (`ScreenshotTest`). */
internal const val SCREENSHOT_MODULE = ":core:screenshot"

/** Directory of the committed reference screenshots, next to the module's `build.gradle.kts`. */
internal const val SCREENSHOTS_DIRECTORY = "screenshots"

/**
 * Directory of the actual and difference pictures of a failed verification, `build/reports/roborazzi/<module>` in the
 * root project (CI uploads `build/reports/` when a check fails): `:feature:maintenance` → `feature-maintenance`.
 */
internal fun screenshotReportDirectoryFor(projectPath: String): String =
    "build/reports/roborazzi/" + projectPath.split(':').filter { it.isNotEmpty() }.joinToString("-")

/**
 * Screenshot tests with Roborazzi + Robolectric in the Android host tests (`androidHostTest`): rendered on the JVM, no
 * emulator. Every test extends `ScreenshotTest` of [SCREENSHOT_MODULE] (fixed size, locale, font scale and SDK).
 *
 * - references: [SCREENSHOTS_DIRECTORY] of the module, committed;
 * - `./gradlew testAndroidHostTest` (CI) verifies them – `roborazzi.test.verify=true` in `gradle.properties`;
 * - `./gradlew recordRoborazziAndroidHostTest` records them again;
 * - on a failure the pictures are in [screenshotReportDirectoryFor].
 */
@OptIn(ExperimentalRoborazziApi::class)
internal fun Project.configureScreenshotTests() {
    pluginManager.apply("io.github.takahirom.roborazzi")

    extensions.configure<KotlinMultiplatformExtension> {
        sourceSets.getByName("androidHostTest").dependencies {
            implementation(project(SCREENSHOT_MODULE))
        }
    }
    extensions.configure<RoborazziExtension> {
        outputDir.set(layout.projectDirectory.dir(SCREENSHOTS_DIRECTORY))
        compare {
            outputDir.set(rootProject.layout.projectDirectory.dir(screenshotReportDirectoryFor(path)))
        }
    }
    tasks.withType<Test>().configureEach {
        // a changed reference must run the tests again (they are cached otherwise)
        inputs.files(fileTree(SCREENSHOTS_DIRECTORY))
            .withPathSensitivity(PathSensitivity.RELATIVE)
            .withPropertyName("screenshotReferences")
    }
}
