plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)

    testImplementation(libs.kotlin.test)
}

tasks.test {
    useJUnitPlatform()
    // StringResourcesTest checks the Compose resources of all modules
    val repositoryRoot = rootDir.parentFile
    systemProperty("nodestead.repositoryRoot", repositoryRoot.absolutePath)
    inputs.files(
        fileTree(repositoryRoot) {
            include("*/src/*/composeResources/**/strings.xml", "*/*/src/*/composeResources/**/strings.xml")
        },
    ).withPathSensitivity(PathSensitivity.RELATIVE)
}

gradlePlugin {
    plugins {
        register("kmpCompose") {
            id = "nodestead.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("kmpLibrary") {
            id = "nodestead.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("kmpUi") {
            id = "nodestead.kmp.ui"
            implementationClass = "KmpUiConventionPlugin"
        }
        register("kmpFeature") {
            id = "nodestead.kmp.feature"
            implementationClass = "KmpFeatureConventionPlugin"
        }
        register("kmpScreenshot") {
            id = "nodestead.kmp.screenshot"
            implementationClass = "KmpScreenshotConventionPlugin"
        }
        register("androidApplication") {
            id = "nodestead.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
    }
}
