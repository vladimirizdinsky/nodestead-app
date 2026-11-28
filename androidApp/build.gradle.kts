plugins {
    alias(libs.plugins.nodestead.android.application)
}

android {
    namespace = "io.github.vladimirizdinsky.nodestead"

    defaultConfig {
        applicationId = "io.github.vladimirizdinsky.nodestead"
        versionCode = 1
        versionName = "0.1.0"
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.androidx.activity.compose)
}
