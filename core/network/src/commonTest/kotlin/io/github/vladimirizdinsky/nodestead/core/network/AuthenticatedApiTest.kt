package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.Role
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.User
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class AuthenticatedApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val user = User(id = "u1", name = "Alex", role = Role.USER)
    private val session = Session(serverUrl = "http://home.test:8080/", token = "device-token", user = user)
    private val sessionStore = SessionStore(InMemorySecureStorage())
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(status: HttpStatusCode, body: String = "") = NodesteadApi(
        HttpClient(
            MockEngine {
                requests += it
                respond(body, status, jsonHeaders)
            },
        ),
        baseUrl = "http://public.test",
        appVersion = "0.1.1",
        sessionStore = sessionStore,
    )

    @Test
    fun meGoesToSessionServerWithBearerToken() = runTest {
        sessionStore.save(session)

        val result = api(HttpStatusCode.OK, """{"id":"u1","name":"Alex","role":"user"}""").getMe()

        assertEquals(ApiResult.Success(user), result)
        val request = requests.single()
        assertEquals("http://home.test:8080/api/me", request.url.toString())
        assertEquals("Bearer device-token", request.headers[HttpHeaders.Authorization])
        assertEquals("0.1.1", request.headers[APP_VERSION_HEADER])
        assertEquals(session, sessionStore.session.value)
    }

    @Test
    fun unauthorizedClearsSession() = runTest {
        sessionStore.save(session)

        val result = api(HttpStatusCode.Unauthorized).getMe()

        assertEquals(ApiResult.Unauthorized, result)
        assertNull(sessionStore.session.value)
    }

    @Test
    fun otherErrorsKeepSession() = runTest {
        sessionStore.save(session)

        val result = api(HttpStatusCode.InternalServerError).getMe()

        assertIs<ApiResult.Failure>(result)
        assertEquals(session, sessionStore.session.value)
    }

    @Test
    fun withoutSessionIsUnauthorizedWithoutRequest() = runTest {
        val result = api(HttpStatusCode.OK).getMe()

        assertEquals(ApiResult.Unauthorized, result)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun publicCallSendsNoToken() = runTest {
        sessionStore.save(session)

        api(HttpStatusCode.ServiceUnavailable).getStatus()

        assertEquals("http://public.test/api/status", requests.single().url.toString())
        assertNull(requests.single().headers[HttpHeaders.Authorization])
    }
}
