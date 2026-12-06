import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.security.MessageDigest

/**
 * Collects the release APK into `build/release/`:
 * `nodestead-<version>.apk`, `nodestead-<version>.apk.sha256` and `release.json`.
 */
abstract class ReleaseInfoTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val apkDirectory: DirectoryProperty

    @get:Input
    abstract val versionName: Property<String>

    @get:Input
    abstract val versionCode: Property<Int>

    @get:Input
    abstract val requiredApiVersion: Property<String>

    @get:Input
    abstract val requireSigning: Property<Boolean>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun collect() {
        val apks = apkDirectory.get().asFile.listFiles { file -> file.extension == "apk" }.orEmpty()
        val apk = apks.singleOrNull()
            ?: throw GradleException("Expected exactly one release APK, found: ${apks.toList()}")
        val signed = !apk.name.contains("unsigned")
        if (requireSigning.get() && !signed) {
            throw GradleException("Release APK is not signed – signing secrets are missing")
        }

        val out = outputDirectory.get().asFile.apply {
            deleteRecursively()
            mkdirs()
        }
        val name = "nodestead-${versionName.get()}.apk"
        val target = out.resolve(name)
        apk.copyTo(target, overwrite = true)

        val sha256 = MessageDigest.getInstance("SHA-256").digest(target.readBytes())
            .joinToString("") { "%02x".format(it) }
        out.resolve("$name.sha256").writeText("$sha256  $name\n")
        val releaseJson = listOf(
            "versionName" to "\"${versionName.get()}\"",
            "versionCode" to "${versionCode.get()}",
            "requiredApiVersion" to "\"${requiredApiVersion.get()}\"",
            "apk" to "\"$name\"",
            "sha256" to "\"$sha256\"",
            "signed" to "$signed",
        ).joinToString(separator = ",\n", prefix = "{\n", postfix = "\n}\n") { (key, value) -> "  \"$key\": $value" }
        out.resolve("release.json").writeText(releaseJson)
        logger.lifecycle("Release ${versionName.get()} (${versionCode.get()}), signed=$signed → $out")
    }
}
