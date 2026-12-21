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
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Session handling of [ApiClient.authenticatedCall] and [ApiClient.sessionServerCall]. */
class ApiClientAuthTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = Session(
        serverUrl = "http://home.test:8080/",
        token = "device-token",
        user = SessionUser(id = "u1", name = "Kitchen tablet", role = "user"),
    )
    private val requests = mutableListOf<HttpRequestData>()

    private fun client(
        store: SessionStore,
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) = ApiClient(
        HttpClient(
            MockEngine {
                requests += it
                handler(it)
            },
        ),
        sessionStore = store,
        appVersion = "0.1.1",
    )

    private fun storeWithSession() = SessionStore(InMemorySecureStorage()).also { it.save(session) }

    private suspend fun ApiClient.authenticatedProbe(): ApiResult<Probe> = authenticatedCall("/test/probe")

    private suspend fun ApiClient.sessionServerProbe(): ApiResult<Probe> = sessionServerCall("/test/probe")

    @Test
    fun authenticatedCallSendsBearerTokenToSessionServer() = runTest {
        val client = client(storeWithSession()) { respond("""{"value":"ok"}""", HttpStatusCode.OK, jsonHeaders) }

        val result = client.authenticatedCall<Probe>("/test/probe") { method = HttpMethod.Delete }

        assertEquals(ApiResult.Success(Probe("ok")), result)
        val request = requests.single()
        assertEquals(HttpMethod.Delete, request.method)
        assertEquals("http://home.test:8080/test/probe", request.url.toString())
        assertEquals("Bearer device-token", request.headers[HttpHeaders.Authorization])
        assertEquals("0.1.1", request.headers[APP_VERSION_HEADER])
    }

    @Test
    fun unauthorizedClearsSession() = runTest {
        val store = storeWithSession()

        val result = client(store) { respond("", HttpStatusCode.Unauthorized) }.authenticatedProbe()

        assertEquals(ApiResult.Unauthorized, result)
        assertNull(store.session.value)
    }

    @Test
    fun unauthorizedKeepsSessionReplacedDuringCall() = runTest {
        val store = storeWithSession()
        val newSession = session.copy(token = "new-token")

        val result = client(store) {
            store.save(newSession)
            respond("", HttpStatusCode.Unauthorized)
        }.authenticatedProbe()

        assertEquals(ApiResult.Unauthorized, result)
        assertEquals(newSession, store.session.value)
    }

    @Test
    fun authenticatedCallWithoutSessionSendsNothing() = runTest {
        val result = client(SessionStore(InMemorySecureStorage())) { respond("", HttpStatusCode.OK) }
            .authenticatedProbe()

        assertEquals(ApiResult.Unauthorized, result)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun sessionServerCallUsesSessionServerWithoutToken() = runTest {
        client(storeWithSession()) { respond("", HttpStatusCode.ServiceUnavailable) }.sessionServerProbe()

        val request = requests.single()
        assertEquals("http://home.test:8080/test/probe", request.url.toString())
        assertEquals("0.1.1", request.headers[APP_VERSION_HEADER])
        assertNull(request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun sessionServerCallWithoutSessionSendsNothing() = runTest {
        val result = client(SessionStore(InMemorySecureStorage())) { respond("", HttpStatusCode.OK) }
            .sessionServerProbe()

        assertIs<NoServerException>(assertIs<ApiResult.Failure>(result).cause)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun unauthorizedCallWithoutTokenKeepsSession() = runTest {
        val store = storeWithSession()

        val result = client(store) { respond("", HttpStatusCode.Unauthorized) }.sessionServerProbe()

        assertIs<ApiResult.Unauthorized>(result)
        assertEquals(session, store.session.value)
    }
}
