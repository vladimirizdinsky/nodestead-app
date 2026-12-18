import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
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
 */
internal fun Project.configureKmpTargets() {
    pluginManager.apply("org.jetbrains.kotlin.multiplatform")
    pluginManager.apply("com.android.kotlin.multiplatform.library")

    extensions.configure<KotlinMultiplatformExtension> {
        extensions.getByType<KotlinMultiplatformAndroidLibraryTarget>().apply {
            namespace = defaultNamespace()
            compileSdk = libs.intVersion("android-compileSdk")
            minSdk = libs.intVersion("android-minSdk")
            // Runs commonTest + androidHostTest on the JVM
            withHostTest {}
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
        }
        iosArm64()
        iosSimulatorArm64()
    }
}

/**
 * Compose Multiplatform compiler and runtime plugins, plus `lifecycle-runtime-compose` in `commonMain` so routes and
 * the app shell can collect state with `collectAsStateWithLifecycle()`.
 */
internal fun Project.applyCompose() {
    pluginManager.apply("org.jetbrains.compose")
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

    extensions.configure<KotlinMultiplatformExtension> {
        sourceSets.getByName("commonMain").dependencies {
            implementation(libs.findLibrary("lifecycle-runtime-compose").get())
        }
    }
}
