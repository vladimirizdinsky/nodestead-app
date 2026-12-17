package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class InvitationLinkParserTest {
    private fun valid(serverUrl: String, code: String = "abc123") =
        ParsedInvitationLink.Valid(InvitationLink(serverUrl, code))

    private val malformed = ParsedInvitationLink.Invalid(InvitationLinkError.Malformed)
    private val insecure = ParsedInvitationLink.Invalid(InvitationLinkError.InsecureHttp)

    @Test
    fun httpsPublicHostIsValid() {
        assertEquals(valid("https://home.example.org"), parseInvitationLink("https://home.example.org/invite/abc123"))
    }

    @Test
    fun httpsWithPortAndTrailingSlashIsValid() {
        val result = parseInvitationLink("  https://203.0.113.5:8443/invite/abc123/ ")

        assertEquals(valid("https://203.0.113.5:8443"), result)
    }

    @Test
    fun schemeAndHostAreNormalized() {
        val result = parseInvitationLink("HTTPS://Home.Example.ORG/invite/AbC_1-x")

        assertEquals(valid("https://home.example.org", "AbC_1-x"), result)
    }

    @Test
    fun httpPrivateAddressesAreValid() {
        listOf(
            "http://10.1.2.3:8080",
            "http://172.16.0.1",
            "http://172.31.255.254",
            "http://192.168.1.20:8080",
            "http://127.0.0.1:8080",
            "http://localhost:8080",
            "http://[fd12:3456::1]:8080",
        ).forEach { server ->
            assertEquals(valid(server), parseInvitationLink("$server/invite/abc123"), server)
        }
    }

    @Test
    fun httpLocalHostNamesAreValid() {
        listOf(
            "http://nodestead.local:8080",
            "http://hub.home.local",
            "http://nodestead.home.arpa:8080",
            "http://nodestead.lan",
            "http://raspberrypi:8080",
            "http://nodestead",
        ).forEach { server ->
            assertEquals(valid(server), parseInvitationLink("$server/invite/abc123"), server)
        }
    }

    @Test
    fun httpIpv6LoopbackAndLinkLocalAreValid() {
        listOf(
            "http://[::1]:8080",
            "http://[0:0:0:0:0:0:0:1]",
            "http://[fe80::1]:8080",
            "http://[febf::1]",
            "http://[fe80:0:0:0:1:2:3:4]",
        ).forEach { server ->
            assertEquals(valid(server), parseInvitationLink("$server/invite/abc123"), server)
        }
    }

    @Test
    fun httpPublicAddressesAreRejected() {
        listOf(
            "http://home.example.org",
            "http://203.0.113.5:8080",
            "http://172.32.0.1",
            "http://172.15.0.1",
            "http://192.169.1.1",
            "http://11.0.0.1",
            "http://[2001:db8::1]",
            "http://[fd::1]",
            "http://localhost.example.org",
            "http://nodestead.local.example.org",
            "http://nodestead.example.lan.com",
            "http://home.arpa.example.org",
            "http://[::2]",
            "http://[::]",
            "http://[fec0::1]",
            "http://[fe7f::1]",
            "http://[::ffff:192.168.1.1]",
            "http://[fd12::1::2]",
        ).forEach { server ->
            assertEquals(insecure, parseInvitationLink("$server/invite/abc123"), server)
        }
    }

    @Test
    fun malformedLinksAreRejected() {
        listOf(
            "",
            "abc123",
            "home.example.org/invite/abc123",
            "ftp://home.example.org/invite/abc123",
            "https://home.example.org/invite/",
            "https://home.example.org/invite/abc/def",
            "https://home.example.org/join/abc123",
            "https://home.example.org/invite/abc123?x=1",
            "https://user@home.example.org/invite/abc123",
            "https://home.example.org:0/invite/abc123",
            "https://home.example.org:65536/invite/abc123",
            "https://home.example.org:/invite/abc123",
            "https://256.1.1.1/invite/abc123",
            "https://[fd12::1/invite/abc123",
            "https://[home]/invite/abc123",
            "https://home_server/invite/abc123",
        ).forEach { link ->
            assertEquals(malformed, parseInvitationLink(link), link)
        }
    }
}
