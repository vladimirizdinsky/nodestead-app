import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * The app shell (`:composeApp`): a feature-style module that is also the only iOS framework (`ComposeApp`).
 * The module sets its own Android `namespace`.
 */
class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        configureKmpTargets()
        applyCompose()

        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType(KotlinNativeTarget::class.java).configureEach {
                binaries.framework {
                    baseName = "ComposeApp"
                    isStatic = true
                }
            }
        }
    }
}
