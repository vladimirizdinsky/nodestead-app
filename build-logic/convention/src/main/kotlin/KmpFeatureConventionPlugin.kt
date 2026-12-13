import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Feature module (`:feature:<name>`): a Kotlin Multiplatform library with Compose Multiplatform UI.
 * Same targets as [KmpLibraryConventionPlugin].
 */
class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpTargets()
        applyCompose()
    }
}
