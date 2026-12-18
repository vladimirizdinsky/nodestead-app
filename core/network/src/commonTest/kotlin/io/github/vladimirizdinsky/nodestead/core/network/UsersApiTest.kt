package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class UsersApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()
    private val store = SessionStore(InMemorySecureStorage()).also {
        it.save(Session("http://home.test:8080", "admin-token", SessionUser("u1", "Alex", "admin")))
    }

    private fun api(status: HttpStatusCode, body: String = "", headers: Headers = jsonHeaders) = NodesteadApi(
        HttpClient(
            MockEngine {
                requests += it
                respond(body, status, headers)
            },
        ),
        sessionStore = store,
        appVersion = "0.3.0",
    )

    @Test
    fun listReturnsUsersAndInvitations() = runTest {
        val body = """{"users":[{"id":"u1","name":"Alex","role":"admin","expiresAt":null},""" +
            """{"id":"u2","name":"","role":"visitor","expiresAt":"2026-12-18T12:00:00Z"}]}"""

        val result = api(HttpStatusCode.OK, body).listUsers()

        val expected = UserList(
            listOf(
                UserEntry("u1", "Alex", "admin", null),
                UserEntry("u2", "", "visitor", "2026-12-18T12:00:00Z"),
            ),
        )
        assertEquals(ApiResult.Success(expected), result)
        val request = requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("http://home.test:8080/api/users", request.url.toString())
        assertEquals("Bearer admin-token", request.headers[HttpHeaders.Authorization])
        assertEquals("0.3.0", request.headers[APP_VERSION_HEADER])
    }

    @Test
    fun revokeSendsDeleteAndNoContentIsSuccess() = runTest {
        val result = api(HttpStatusCode.NoContent, headers = Headers.Empty).revokeUser("u 2")

        assertEquals(ApiResult.Success(Unit), result)
        val request = requests.single()
        assertEquals(HttpMethod.Delete, request.method)
        assertEquals("http://home.test:8080/api/users/u%202", request.url.toString())
        assertEquals("Bearer admin-token", request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun revokeConflictIsFailureWithStatus() = runTest {
        val result = api(HttpStatusCode.Conflict, headers = Headers.Empty).revokeUser("u1")

        val cause = assertIs<UnexpectedStatusException>(assertIs<ApiResult.Failure>(result).cause)
        assertEquals(HttpStatusCode.Conflict, cause.status)
    }

    @Test
    fun unauthorizedClearsSession() = runTest {
        val result = api(HttpStatusCode.Unauthorized).listUsers()

        assertEquals(ApiResult.Unauthorized, result)
        assertNull(store.session.value)
    }
}
