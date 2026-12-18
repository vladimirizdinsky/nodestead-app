package io.github.vladimirizdinsky.nodestead.core.network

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
import kotlin.test.assertTrue

class CreateInvitationApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()
    private val session = Session(
        serverUrl = "http://home.test:8080",
        token = "admin-token",
        user = SessionUser(id = "u1", name = "Alex", role = "admin"),
    )

    private fun api(status: HttpStatusCode, body: String = "", store: SessionStore? = null) = NodesteadApi(
        HttpClient(
            MockEngine {
                requests += it
                respond(body, status, jsonHeaders)
            },
        ),
        sessionStore = store ?: SessionStore(InMemorySecureStorage()).also { it.save(session) },
        appVersion = "0.3.0",
    )

    @Test
    fun createPostsRoleAndValidityWithToken() = runTest {
        val body = """{"code":"abc","link":"http://home.test:8080/invite/abc",""" +
            """"expiresAt":"2026-12-18T12:00:00Z","userId":"u9"}"""

        val result = api(HttpStatusCode.Created, body).createInvitation(role = "visitor", validity = "3h")

        val expected = Invitation(
            code = "abc",
            link = "http://home.test:8080/invite/abc",
            expiresAt = "2026-12-18T12:00:00Z",
            userId = "u9",
        )
        assertEquals(ApiResult.Success(expected), result)
        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("http://home.test:8080/api/invitations", request.url.toString())
        assertEquals("Bearer admin-token", request.headers[HttpHeaders.Authorization])
        assertEquals("0.3.0", request.headers[APP_VERSION_HEADER])
        assertEquals("""{"role":"visitor","validity":"3h"}""", (request.body as TextContent).text)
    }

    @Test
    fun forbiddenIsFailureWithStatus() = runTest {
        val result = api(HttpStatusCode.Forbidden).createInvitation(role = "user", validity = "1h")

        val cause = assertIs<UnexpectedStatusException>(assertIs<ApiResult.Failure>(result).cause)
        assertEquals(HttpStatusCode.Forbidden, cause.status)
    }

    @Test
    fun withoutSessionNothingIsSent() = runTest {
        val result = api(HttpStatusCode.Created, store = SessionStore(InMemorySecureStorage()))
            .createInvitation(role = "user", validity = "1h")

        assertEquals(ApiResult.Unauthorized, result)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun toStringHidesCodeAndLink() {
        val text = Invitation("secret-code", "http://home.test/invite/secret-code", "2026-12-18T12:00:00Z", "u9")
            .toString()

        assertFalse("secret-code" in text)
    }
}
