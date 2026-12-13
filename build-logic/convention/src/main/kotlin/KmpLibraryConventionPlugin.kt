import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Shared Kotlin Multiplatform library without UI (e.g. `:core:network`).
 * Targets: Android (KMP library) and iOS (arm64 device + arm64 simulator); namespace from the module path.
 */
class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = target.configureKmpTargets()
}
