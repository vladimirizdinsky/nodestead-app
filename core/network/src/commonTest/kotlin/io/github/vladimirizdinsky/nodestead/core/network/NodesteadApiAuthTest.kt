package io.github.vladimirizdinsky.nodestead.core.network

import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NodesteadApiAuthTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = Session(
        serverUrl = "http://home.test:8080/",
        token = "device-token",
        user = SessionUser(id = "u1", name = "Kitchen tablet", role = "user"),
    )
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(
        store: SessionStore,
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = NodesteadApi(
        HttpClient(
            MockEngine {
                requests += it
                handler(it)
            },
        ),
        sessionStore = store,
        baseUrl = "http://default.test",
        appVersion = "0.1.1",
    )

    private fun storeWithSession() = SessionStore(InMemorySecureStorage()).also { it.save(session) }

    @Test
    fun meSendsBearerTokenToSessionServer() = runTest {
        val api = api(storeWithSession()) {
            respond("""{"id":"u1","name":"Kitchen tablet","role":"user"}""", HttpStatusCode.OK, jsonHeaders)
        }

        val result = api.getMe()

        assertEquals(ApiResult.Success(User(id = "u1", name = "Kitchen tablet", role = "user")), result)
        val request = requests.single()
        assertEquals("http://home.test:8080/api/me", request.url.toString())
        assertEquals("Bearer device-token", request.headers[HttpHeaders.Authorization])
        assertEquals("0.1.1", request.headers[APP_VERSION_HEADER])
    }

    @Test
    fun unauthorizedClearsSession() = runTest {
        val store = storeWithSession()

        val result = api(store) { respond("", HttpStatusCode.Unauthorized) }.getMe()

        assertEquals(ApiResult.Unauthorized, result)
        assertNull(store.session.value)
    }

    @Test
    fun unauthorizedKeepsSessionReplacedDuringCall() = runTest {
        val store = storeWithSession()
        val newSession = session.copy(token = "new-token")

        val result = api(store) {
            store.save(newSession)
            respond("", HttpStatusCode.Unauthorized)
        }.getMe()

        assertEquals(ApiResult.Unauthorized, result)
        assertEquals(newSession, store.session.value)
    }

    @Test
    fun authenticatedCallWithoutSessionSendsNothing() = runTest {
        val result = api(SessionStore(InMemorySecureStorage())) { respond("", HttpStatusCode.OK) }.getMe()

        assertEquals(ApiResult.Unauthorized, result)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun statusUsesSessionServerWithoutToken() = runTest {
        api(storeWithSession()) { respond("", HttpStatusCode.ServiceUnavailable) }.getStatus()

        val request = requests.single()
        assertEquals("http://home.test:8080/api/status", request.url.toString())
        assertNull(request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun statusWithoutSessionUsesDefaultServer() = runTest {
        api(SessionStore(InMemorySecureStorage())) { respond("", HttpStatusCode.ServiceUnavailable) }.getStatus()

        assertEquals("http://default.test/api/status", requests.single().url.toString())
    }

    @Test
    fun unauthorizedPublicCallKeepsSession() = runTest {
        val store = storeWithSession()

        val result = api(store) { respond("", HttpStatusCode.Unauthorized) }.getStatus()

        assertIs<ApiResult.Unauthorized>(result)
        assertEquals(session, store.session.value)
    }
}
