package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.content.TextContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull

class RedeemInvitationApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(status: HttpStatusCode, body: String = "") = NodesteadApi(
        HttpClient(
            MockEngine {
                requests += it
                respond(body, status, jsonHeaders)
            },
        ),
        sessionStore = SessionStore(InMemorySecureStorage()),
        appVersion = "0.2.0",
    )

    @Test
    fun redeemPostsNameToLinkServer() = runTest {
        val body = """{"token":"new-token","user":{"id":"u7","name":"Alex","role":"user"}}"""

        val api = api(HttpStatusCode.Created, body)

        val result = api.redeemInvitation("http://192.168.1.20:8080/", "abc-123", "Alex")

        assertEquals(ApiResult.Success(Redemption("new-token", User("u7", "Alex", "user"))), result)
        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("http://192.168.1.20:8080/api/invitations/abc-123/redeem", request.url.toString())
        assertEquals("0.2.0", request.headers[APP_VERSION_HEADER])
        assertNull(request.headers[HttpHeaders.Authorization])
        assertEquals("""{"name":"Alex"}""", (request.body as TextContent).text)
    }

    @Test
    fun expiredInvitationIsFailureWithStatus() = runTest {
        val result = api(HttpStatusCode.Gone).redeemInvitation("https://home.example", "abc", "Alex")

        val cause = assertIs<ApiResult.Failure>(result).cause
        assertEquals(HttpStatusCode.Gone, assertIs<UnexpectedStatusException>(cause).status)
    }

    @Test
    fun redemptionHidesToken() {
        assertFalse(Redemption("secret-token", User("u1", "Alex", "user")).toString().contains("secret-token"))
    }
}
