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
            implementation(projects.core.session)
            implementation(projects.core.ui)
            implementation(projects.feature.maintenance)
            implementation(projects.feature.onboarding)
            implementation(projects.feature.users)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.navigationevent.compose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui.tooling.preview)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.koin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
