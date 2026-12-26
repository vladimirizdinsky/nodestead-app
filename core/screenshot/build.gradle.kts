plugins {
    alias(libs.plugins.nodestead.kmp.screenshot)
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.compose.ui.test)
            implementation(libs.androidx.activity.compose)
            api(libs.junit)
            api(libs.robolectric)
            api(libs.roborazzi)
        }
    }
}
