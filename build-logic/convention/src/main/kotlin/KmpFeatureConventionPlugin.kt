import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Feature module (`:feature:<name>`): a Kotlin Multiplatform library with Compose Multiplatform UI.
 * Same targets as [KmpLibraryConventionPlugin]. Every feature owns its API DTOs in `data`, so the plugin also applies
 * kotlinx.serialization and adds `kotlinx-serialization-json` to `commonMain`.
 */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpTargets()
        applyCompose()
        applySerialization()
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
