rootProject.name = "nodestead"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

include(":composeApp")
include(":androidApp")
include(":core:localnetwork")
include(":core:network")
include(":core:screenshot")
include(":core:session")
include(":core:ui")
include(":feature:maintenance")
include(":feature:onboarding")
include(":feature:users")
