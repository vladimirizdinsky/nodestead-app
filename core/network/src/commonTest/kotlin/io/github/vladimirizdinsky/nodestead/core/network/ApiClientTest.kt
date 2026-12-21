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
import io.ktor.client.request.setBody
import io.ktor.content.TextContent
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

/** Result handling of [ApiClient], shown on [ApiClient.publicCall]; the path and the DTO exist only in this test. */
class ApiClientTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) = ApiClient(
        HttpClient(
            MockEngine {
                requests += it
                handler(it)
            },
        ),
        sessionStore = SessionStore(InMemorySecureStorage()).also {
            it.save(Session("http://session.test", "device-token", SessionUser("u1", "Living room tablet", "user")))
        },
        appVersion = "0.1.1",
    )

    private fun respondingWith(status: HttpStatusCode, body: String, headers: Headers = jsonHeaders) =
        client { respond(body, status, headers) }

    private suspend fun ApiClient.probe(): ApiResult<Probe> = publicCall("http://server.test/", "/test/probe")

    @Test
    fun successDecodesBodyIgnoringUnknownFields() = runTest {
        val result = respondingWith(HttpStatusCode.OK, """{"value":"ok","extra":1}""").probe()

        assertEquals(ApiResult.Success(Probe("ok")), result)
    }

    @Test
    fun publicCallSendsPathAndAppVersionToGivenServerWithoutToken() = runTest {
        respondingWith(HttpStatusCode.OK, """{"value":"ok"}""").probe()

        val request = requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("http://server.test/test/probe", request.url.toString())
        assertEquals("0.1.1", request.headers[APP_VERSION_HEADER])
        assertNull(request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun configureSetsMethodAndJsonBody() = runTest {
        val client = respondingWith(HttpStatusCode.NoContent, "", Headers.Empty)

        val result = client.publicCall<Unit>("http://server.test", "/test/probe") {
            method = HttpMethod.Post
            contentType(ContentType.Application.Json)
            setBody(Probe("sent"))
        }

        assertEquals(ApiResult.Success(Unit), result)
        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("""{"value":"sent"}""", (request.body as TextContent).text)
    }

    @Test
    fun maintenanceWithUntil() = runTest {
        val body = """{"maintenance":{"active":true,"message":"Back soon","until":"2026-12-10T14:00:00Z"}}"""

        val result = respondingWith(HttpStatusCode.ServiceUnavailable, body).probe()

        assertEquals(
            ApiResult.Maintenance(Maintenance(active = true, message = "Back soon", until = "2026-12-10T14:00:00Z")),
            result,
        )
    }

    @Test
    fun maintenanceWithNullUntil() = runTest {
        val body = """{"maintenance":{"active":true,"message":"Back soon","until":null},"other":"x"}"""

        val result = respondingWith(HttpStatusCode.ServiceUnavailable, body).probe()

        assertEquals(ApiResult.Maintenance(Maintenance(active = true, message = "Back soon", until = null)), result)
    }

    @Test
    fun maintenanceWithEmptyBodyHasNoDetails() = runTest {
        val result = respondingWith(HttpStatusCode.ServiceUnavailable, "").probe()

        assertNull(assertIs<ApiResult.Maintenance>(result).maintenance)
    }

    @Test
    fun maintenanceWithNonJsonBodyHasNoDetails() = runTest {
        val result = client { respond("<html>Service Unavailable</html>", HttpStatusCode.ServiceUnavailable) }.probe()

        assertNull(assertIs<ApiResult.Maintenance>(result).maintenance)
    }

    @Test
    fun maintenanceWithUnrelatedJsonHasNoDetails() = runTest {
        val result = respondingWith(HttpStatusCode.ServiceUnavailable, """{"error":"overloaded"}""").probe()

        assertNull(assertIs<ApiResult.Maintenance>(result).maintenance)
    }

    @Test
    fun serverErrorIsFailure() = runTest {
        val result = respondingWith(HttpStatusCode.InternalServerError, """{"error":"boom"}""").probe()

        val cause = assertIs<ApiResult.Failure>(result).cause
        assertEquals(HttpStatusCode.InternalServerError, assertIs<UnexpectedStatusException>(cause).status)
    }

    @Test
    fun invalidSuccessBodyIsFailure() = runTest {
        val result = respondingWith(HttpStatusCode.OK, """{"unexpected":true}""").probe()

        assertIs<ApiResult.Failure>(result)
    }

    @Test
    fun networkErrorIsFailure() = runTest {
        val result = client { throw IOException("connection refused") }.probe()

        assertIs<IOException>(assertIs<ApiResult.Failure>(result).cause)
    }
}

/** DTO used only by the tests of `core:network`. */
@Serializable
internal data class Probe(val value: String)
