import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * The shared screenshot test helper ([SCREENSHOT_MODULE]): a Kotlin Multiplatform library with the Compose compiler
 * whose Android code is used only by the host tests of the UI modules ([configureScreenshotTests]).
 */
class KmpScreenshotConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpTargets()
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    }
}
