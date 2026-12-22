import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Feature module (`:feature:<name>`): a Kotlin Multiplatform library with Compose Multiplatform UI.
 * Same targets as [KmpLibraryConventionPlugin]. Every feature gets `:core:ui` (theme and shared components) in
 * `commonMain`. Every feature owns its API DTOs in `data`, so the plugin also applies
 * kotlinx.serialization and adds `kotlinx-serialization-json` to `commonMain`. Its screens have screenshot tests
 * ([configureScreenshotTests]).
 */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpTargets(includeAndroidResourcesInHostTests = true)
        applyCompose()
        applySerialization()
        applyCoreUi()
        configureScreenshotTests()
    }
}

private fun Project.applyCoreUi() {
    extensions.configure<KotlinMultiplatformExtension> {
        sourceSets.getByName("commonMain").dependencies {
            implementation(project(":core:ui"))
        }
    }
}

private fun Project.applySerialization() {
    pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

    extensions.configure<KotlinMultiplatformExtension> {
        sourceSets.getByName("commonMain").dependencies {
            implementation(libs.findLibrary("kotlinx-serialization-json").get())
        }
    }
}
