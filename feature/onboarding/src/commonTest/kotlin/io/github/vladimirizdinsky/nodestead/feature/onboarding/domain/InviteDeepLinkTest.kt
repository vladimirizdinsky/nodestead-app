package io.github.vladimirizdinsky.nodestead.feature.onboarding.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InviteDeepLinkTest {
    @Test
    fun encodedHttpsLinkIsDecoded() {
        assertEquals(
            "https://home.example.org/invite/abc123",
            parseInviteDeepLink("nodestead://invite?link=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc123"),
        )
    }

    @Test
    fun localHttpLinkWithPortIsAccepted() {
        assertEquals(
            "http://nodestead.local:8080/invite/abc123",
            parseInviteDeepLink("nodestead://invite?link=http%3A%2F%2Fnodestead.local%3A8080%2Finvite%2Fabc123"),
        )
    }

    @Test
    fun ipv6LinkIsDecoded() {
        assertEquals(
            "http://[fd00::1]:8080/invite/abc",
            parseInviteDeepLink("nodestead://invite?link=http%3A%2F%2F%5Bfd00%3A%3A1%5D%3A8080%2Finvite%2Fabc"),
        )
    }

    @Test
    fun schemeAndHostIgnoreCaseAndOtherParametersAreSkipped() {
        assertEquals(
            "https://home.example.org/invite/abc",
            parseInviteDeepLink("NodeStead://INVITE/?source=web&link=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc"),
        )
    }

    @Test
    fun unencodedLinkIsAccepted() {
        assertEquals(
            "https://home.example.org/invite/abc",
            parseInviteDeepLink("nodestead://invite?link=https://home.example.org/invite/abc"),
        )
    }

    @Test
    fun otherDeepLinksAreIgnored() {
        listOf(
            "https://home.example.org/invite/abc",
            "other://invite?link=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc",
            "nodestead://settings?link=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc",
            "nodestead://invite",
            "nodestead://invite?code=abc",
            "nodestead://invite?link=",
            "nodestead://invite?mylink=https%3A%2F%2Fhome.example.org%2Finvite%2Fabc",
        ).forEach { assertNull(parseInviteDeepLink(it), it) }
    }

    @Test
    fun linksRejectedByTheInvitationParserAreIgnored() {
        listOf(
            // plain http to a public host
            "nodestead://invite?link=http%3A%2F%2Fexample.org%2Finvite%2Fabc",
            // not an invitation link
            "nodestead://invite?link=https%3A%2F%2Fexample.org%2Fadmin",
            "nodestead://invite?link=javascript%3Aalert(1)",
        ).forEach { assertNull(parseInviteDeepLink(it), it) }
    }

    @Test
    fun brokenEscapesAreIgnored() {
        listOf(
            "nodestead://invite?link=https%3A%2F%2Fexample.org%2Finvite%2Fabc%",
            "nodestead://invite?link=https%3A%2F%2Fexample.org%2Finvite%2Fabc%4",
            "nodestead://invite?link=https%3A%2F%2Fexample.org%2Finvite%2Fabc%zz",
            "nodestead://invite?link=https%3A%2F%2Fexample.org%2Finvite%2Fabc%FF",
        ).forEach { assertNull(parseInviteDeepLink(it), it) }
    }
}
