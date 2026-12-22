package io.github.vladimirizdinsky.nodestead.core.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LightIconRequestsTest {
    @Test
    fun singleCallerRestoresOriginal() {
        val requests = LightIconRequests<String>()
        requests.acquire(WINDOW, currentLight = true)
        assertEquals(true, requests.release(WINDOW))
    }

    @Test
    fun overlappingCallersRestoreOnlyAfterLast() {
        val requests = LightIconRequests<String>()
        requests.acquire(WINDOW, currentLight = true)
        // The second top bar sees the already cleared appearance; the original must be kept.
        requests.acquire(WINDOW, currentLight = false)
        assertNull(requests.release(WINDOW))
        assertEquals(true, requests.release(WINDOW))
    }

    @Test
    fun windowsAreCountedSeparately() {
        val requests = LightIconRequests<String>()
        requests.acquire(WINDOW, currentLight = true)
        requests.acquire(OTHER_WINDOW, currentLight = false)
        assertEquals(false, requests.release(OTHER_WINDOW))
        assertEquals(true, requests.release(WINDOW))
    }

    @Test
    fun startsOverAfterLastRelease() {
        val requests = LightIconRequests<String>()
        requests.acquire(WINDOW, currentLight = true)
        requests.release(WINDOW)
        requests.acquire(WINDOW, currentLight = false)
        assertEquals(false, requests.release(WINDOW))
    }

    @Test
    fun releaseWithoutAcquireIsIgnored() {
        assertNull(LightIconRequests<String>().release(WINDOW))
    }

    private companion object {
        const val WINDOW = "window"
        const val OTHER_WINDOW = "other window"
    }
}
