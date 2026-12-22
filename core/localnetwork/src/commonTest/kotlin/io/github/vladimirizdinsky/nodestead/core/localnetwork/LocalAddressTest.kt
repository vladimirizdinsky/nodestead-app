package io.github.vladimirizdinsky.nodestead.core.localnetwork

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalAddressTest {
    @Test
    fun privateIpv4AddressesAreLocal() {
        listOf("10.1.2.3", "127.0.0.1", "172.16.0.1", "172.31.255.254", "192.168.1.20").forEach {
            assertTrue(isLocalHost(it), it)
        }
    }

    @Test
    fun publicIpv4AddressesAreNotLocal() {
        listOf("203.0.113.5", "172.32.0.1", "172.15.0.1", "192.169.1.1", "11.0.0.1", "256.1.1.1", "1.2.3", "123")
            .forEach { assertFalse(isLocalHost(it), it) }
    }

    @Test
    fun localHostNamesAreLocal() {
        listOf("localhost", "raspberrypi", "Nodestead.LOCAL", "hub.home.local", "nodestead.home.arpa", "nodestead.lan")
            .forEach { assertTrue(isLocalHost(it), it) }
    }

    @Test
    fun publicHostNamesAreNotLocal() {
        listOf("home.example.org", "localhost.example.org", "nodestead.local.example.org", "home.arpa.example.org")
            .forEach { assertFalse(isLocalHost(it), it) }
    }

    @Test
    fun emptyHostIsNotLocal() {
        listOf("", " ", "[]").forEach { assertFalse(isLocalHost(it), "'$it'") }
    }

    @Test
    fun ipv6WithAndWithoutBracketsIsChecked() {
        listOf("::1", "[::1]", "0:0:0:0:0:0:0:1", "[fd12:3456::1]", "fe80::1", "[febf::1]").forEach {
            assertTrue(isLocalHost(it), it)
        }
        listOf("[2001:db8::1]", "fd::1", "[::]", "::2", "fec0::1", "fe7f::1", "::ffff:192.168.1.1", "fd12::1::2")
            .forEach { assertFalse(isLocalHost(it), it) }
    }

    @Test
    fun localServerUrlsAreLocal() {
        listOf(
            "http://192.168.1.20:8080",
            "https://nodestead.local",
            "http://raspberrypi:8080",
            "http://[::1]:8080",
            "http://[fd12:3456::1]",
            "HTTP://NODESTEAD.LAN/",
        ).forEach { assertTrue(isLocalServerUrl(it), it) }
    }

    @Test
    fun publicOrMalformedServerUrlsAreNotLocal() {
        listOf(
            "https://home.example.org",
            "http://203.0.113.5:8080",
            "http://[2001:db8::1]:8080",
            "192.168.1.20",
            "http://192.168.1.20/invite/abc",
            "http://[fd12::1",
            "",
        ).forEach { assertFalse(isLocalServerUrl(it), it) }
    }
}
