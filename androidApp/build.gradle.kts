plugins {
    alias(libs.plugins.nodestead.android.application)
}

android {
    namespace = "io.github.vladimirizdinsky.nodestead"

    defaultConfig {
        applicationId = "io.github.vladimirizdinsky.nodestead"
        // versionCode / versionName come from version.txt (nodestead.android.application)
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(project.dependencies.platform(libs.koin.bom))
    implementation(libs.koin.android)
}
