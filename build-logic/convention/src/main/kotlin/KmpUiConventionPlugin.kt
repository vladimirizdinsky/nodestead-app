import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * The shared UI module (`:core:ui`): a Kotlin Multiplatform library with Compose Multiplatform – the theme
 * (palette, typography, shapes) and shared components. Same targets as [KmpLibraryConventionPlugin]; feature modules
 * get it through [KmpFeatureConventionPlugin].
 */
class KmpUiConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpTargets()
        applyCompose()
    }
}
