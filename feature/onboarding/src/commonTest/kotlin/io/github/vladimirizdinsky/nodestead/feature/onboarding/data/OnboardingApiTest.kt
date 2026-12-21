package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import io.github.vladimirizdinsky.nodestead.core.network.APP_VERSION_HEADER
import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.UnexpectedStatusException
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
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

class OnboardingApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(status: HttpStatusCode, body: String = "", store: SessionStore = SessionStore(MemoryStorage())) =
        OnboardingApi(
            ApiClient(
                HttpClient(
                    MockEngine {
                        requests += it
                        respond(body, status, jsonHeaders)
                    },
                ),
                sessionStore = store,
                appVersion = "0.2.0",
            ),
        )

    @Test
    fun redeemPostsNameToLinkServer() = runTest {
        val body = """{"token":"new-token","user":{"id":"u7","name":"Alex","role":"user"}}"""

        val result = api(HttpStatusCode.Created, body).redeemInvitation("http://192.168.1.20:8080/", "abc-123", "Alex")

        assertEquals(ApiResult.Success(Redemption("new-token", User("u7", "Alex", "user"))), result)
        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("http://192.168.1.20:8080/api/invitations/abc-123/redeem", request.url.toString())
        assertEquals("0.2.0", request.headers[APP_VERSION_HEADER])
        assertNull(request.headers[HttpHeaders.Authorization])
        assertEquals("""{"name":"Alex"}""", (request.body as TextContent).text)
    }

    @Test
    fun redeemEncodesCodeInPath() = runTest {
        api(HttpStatusCode.Gone).redeemInvitation("https://home.example", "a b", "Alex")

        assertEquals("https://home.example/api/invitations/a%20b/redeem", requests.single().url.toString())
    }

    @Test
    fun expiredInvitationIsFailureWithStatus() = runTest {
        val result = api(HttpStatusCode.Gone).redeemInvitation("https://home.example", "abc", "Alex")

        val cause = assertIs<ApiResult.Failure>(result).cause
        assertEquals(HttpStatusCode.Gone, assertIs<UnexpectedStatusException>(cause).status)
    }

    @Test
    fun meSendsBearerTokenToSessionServer() = runTest {
        val store = SessionStore(MemoryStorage()).also {
            it.save(Session("http://home.test:8080/", "device-token", SessionUser("u1", "Kitchen tablet", "user")))
        }
        val body = """{"id":"u1","name":"Kitchen tablet","role":"user"}"""

        val result = api(HttpStatusCode.OK, body, store).getMe()

        assertEquals(ApiResult.Success(User(id = "u1", name = "Kitchen tablet", role = "user")), result)
        val request = requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("http://home.test:8080/api/me", request.url.toString())
        assertEquals("Bearer device-token", request.headers[HttpHeaders.Authorization])
        assertEquals("0.2.0", request.headers[APP_VERSION_HEADER])
    }

    @Test
    fun redemptionHidesToken() {
        assertFalse(Redemption("secret-token", User("u1", "Alex", "user")).toString().contains("secret-token"))
    }
}
