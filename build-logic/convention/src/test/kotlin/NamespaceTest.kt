import kotlin.test.Test
import kotlin.test.assertEquals

class NamespaceTest {
    @Test
    fun namespaceFollowsModulePath() {
        assertEquals("io.github.vladimirizdinsky.nodestead.core.network", namespaceFor(":core:network"))
    }

    @Test
    fun coreUiNamespace() {
        assertEquals("io.github.vladimirizdinsky.nodestead.core.ui", namespaceFor(":core:ui"))
    }

    @Test
    fun dashesAreRemoved() {
        assertEquals("io.github.vladimirizdinsky.nodestead.feature.devicelist", namespaceFor(":feature:device-list"))
    }

    @Test
    fun singleSegmentPath() {
        assertEquals("io.github.vladimirizdinsky.nodestead.composeApp", namespaceFor(":composeApp"))
    }

    @Test
    fun resourcesPackageIsLowercaseNamespace() {
        assertEquals("io.github.vladimirizdinsky.nodestead.composeapp.resources", resourcesPackageFor(":composeApp"))
        assertEquals(
            "io.github.vladimirizdinsky.nodestead.feature.onboarding.resources",
            resourcesPackageFor(":feature:onboarding"),
        )
    }
}
