import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

/**
 * Android application module (thin entry point).
 * AGP 9 compiles Kotlin itself, so no separate Kotlin Android plugin is applied.
 *
 * - `versionName`/`versionCode` come from `version.txt` in the root (maintained by release-please).
 * - The release build is signed when the signing environment variables are present
 *   (`SIGNING_STORE_FILE`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`).
 * - `releaseInfo` collects the release APK, its SHA-256 and `release.json` into `build/release/`.
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) { configure() }
    }

    private fun Project.configure() {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        val appVersion = AppVersion.parse(rootProject.file("version.txt").readText())
        val signing = SigningEnv.read { providers.environmentVariable(it).orNull }

        extensions.configure<ApplicationExtension> {
            compileSdk = libs.intVersion("android-compileSdk")
            defaultConfig {
                minSdk = libs.intVersion("android-minSdk")
                targetSdk = libs.intVersion("android-targetSdk")
                versionName = appVersion.name
                versionCode = appVersion.code
            }
            if (signing != null) {
                signingConfigs.create("release") {
                    storeFile = file(signing.storeFile)
                    storePassword = signing.storePassword
                    keyAlias = signing.keyAlias
                    keyPassword = signing.keyPassword
                }
                buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            buildFeatures {
                compose = true
                // BuildConfig.DEBUG selects the debug-only development server URL
                buildConfig = true
            }
        }

        tasks.register<ReleaseInfoTask>("releaseInfo") {
            group = "distribution"
            description = "Builds the release APK and writes it with its SHA-256 and release.json to build/release/."
            dependsOn("assembleRelease")
            apkDirectory.set(layout.buildDirectory.dir("outputs/apk/release"))
            versionName.set(appVersion.name)
            versionCode.set(appVersion.code)
            requiredApiVersion.set(providers.gradleProperty("nodestead.requiredApiVersion"))
            val requireSigningProperty = providers.gradleProperty("nodestead.requireSigning")
            requireSigning.set(requireSigningProperty.map(String::toBoolean).orElse(false))
            outputDirectory.set(layout.buildDirectory.dir("release"))
        }
    }
}

/** Signing configuration from environment variables; `null` when any of them is missing. */
internal data class SigningEnv(
    val storeFile: String,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
) {
    companion object {
        private const val STORE_FILE = "SIGNING_STORE_FILE"
        private const val STORE_PASSWORD = "SIGNING_STORE_PASSWORD"
        private const val KEY_ALIAS = "SIGNING_KEY_ALIAS"
        private const val KEY_PASSWORD = "SIGNING_KEY_PASSWORD"
        private val NAMES = listOf(STORE_FILE, STORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD)

        fun read(env: (String) -> String?): SigningEnv? {
            val values = NAMES
                .mapNotNull { name -> env(name)?.takeIf(String::isNotBlank)?.let { name to it } }
                .toMap()
            return if (values.size < NAMES.size) {
                null
            } else {
                SigningEnv(
                    storeFile = values.getValue(STORE_FILE),
                    storePassword = values.getValue(STORE_PASSWORD),
                    keyAlias = values.getValue(KEY_ALIAS),
                    keyPassword = values.getValue(KEY_PASSWORD),
                )
            }
        }
    }
}
