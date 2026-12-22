plugins {
    alias(libs.plugins.nodestead.kmp.library)
    // rememberLocalNetworkPermission() is a @Composable helper (no visible UI, no resources)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
        }
        androidMain.dependencies {
            implementation(libs.compose.ui)
            implementation(libs.androidx.activity.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
