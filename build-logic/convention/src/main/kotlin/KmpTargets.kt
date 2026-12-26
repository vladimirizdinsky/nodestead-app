import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

private const val BASE_PACKAGE = "io.github.vladimirizdinsky.nodestead"

/**
 * Android namespace derived from the module path:
 * `:core:network` → `io.github.vladimirizdinsky.nodestead.core.network`.
 */
internal fun Project.defaultNamespace(): String = namespaceFor(path)

internal fun namespaceFor(projectPath: String): String =
    (listOf(BASE_PACKAGE) + projectPath.split(':').filter { it.isNotEmpty() }.map { it.replace("-", "") })
        .joinToString(".")

/**
 * Kotlin Multiplatform with the targets of every Nodestead module: Android (KMP library, host tests on the JVM)
 * and iOS (arm64 device + arm64 simulator). The Android namespace defaults to [defaultNamespace].
 * [includeAndroidResourcesInHostTests] gives the host tests the Android resources (incl. the Compose resources), so
 * screenshot tests ([configureScreenshotTests]) render the real texts.
 */
internal fun Project.configureKmpTargets(includeAndroidResourcesInHostTests: Boolean = false) {
    pluginManager.apply("org.jetbrains.kotlin.multiplatform")
    pluginManager.apply("com.android.kotlin.multiplatform.library")

    extensions.configure<KotlinMultiplatformExtension> {
        extensions.getByType<KotlinMultiplatformAndroidLibraryTarget>().apply {
            namespace = defaultNamespace()
            compileSdk = libs.intVersion("android-compileSdk")
            minSdk = libs.intVersion("android-minSdk")
            // Runs commonTest + androidHostTest on the JVM
            withHostTest {
                isIncludeAndroidResources = includeAndroidResourcesInHostTests
            }
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
        }
        iosArm64()
        iosSimulatorArm64()
    }
}

/** Package of the generated `Res` class of a module: `:feature:onboarding` → `…feature.onboarding.resources`. */
internal fun resourcesPackageFor(projectPath: String): String = "${namespaceFor(projectPath).lowercase()}.resources"

/**
 * Compose Multiplatform compiler and runtime plugins, plus `lifecycle-runtime-compose` in `commonMain` so routes and
 * the app shell can collect state with `collectAsStateWithLifecycle()`, and Compose resources
 * (`src/commonMain/composeResources`, `values` = English, `values-sk` = Slovak) with an internal `Res` class in
 * [resourcesPackageFor].
 */
internal fun Project.applyCompose() {
    pluginManager.apply("org.jetbrains.compose")
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

    extensions.configure<KotlinMultiplatformExtension> {
        // Compose resources of an Android KMP library are packaged only with Android resources enabled
        extensions.getByType<KotlinMultiplatformAndroidLibraryTarget>().androidResources.enable = true
        sourceSets.getByName("commonMain").dependencies {
            implementation(libs.findLibrary("lifecycle-runtime-compose").get())
            implementation(libs.findLibrary("compose-components-resources").get())
        }
    }
    extensions.getByType<ComposeExtension>().extensions.configure<ResourcesExtension> {
        packageOfResClass = resourcesPackageFor(path)
        publicResClass = false
        generateResClass = ResourcesExtension.ResourceClassGeneration.Always
    }
}
