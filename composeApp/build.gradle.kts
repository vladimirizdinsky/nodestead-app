plugins {
    alias(libs.plugins.nodestead.kmp.compose)
}

kotlin {
    android {
        namespace = "io.github.vladimirizdinsky.nodestead.shared"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.network)
            implementation(projects.feature.maintenance)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui.tooling.preview)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
