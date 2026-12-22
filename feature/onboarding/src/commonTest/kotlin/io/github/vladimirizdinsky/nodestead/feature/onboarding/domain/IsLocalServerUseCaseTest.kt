package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsLocalServerUseCaseTest {
    private val isLocalServer = IsLocalServerUseCaseImpl()

    @Test
    fun linksToLocalServersAreLocal() {
        listOf(
            "http://192.168.1.20:8080/invite/abc",
            " https://nodestead.local/invite/abc\n",
            "http://raspberrypi:8080/invite/abc",
            "http://[fd12:3456::1]:8080/invite/abc",
        ).forEach { assertTrue(isLocalServer(it), it) }
    }

    @Test
    fun linksToPublicServersAreNotLocal() {
        listOf("https://home.example.org/invite/abc", "https://203.0.113.5:8443/invite/abc")
            .forEach { assertFalse(isLocalServer(it), it) }
    }

    @Test
    fun invalidLinksAreNotLocal() {
        listOf("", "192.168.1.20", "http://192.168.1.20/", "http://home.example.org/invite/abc")
            .forEach { assertFalse(isLocalServer(it), it) }
    }
}
