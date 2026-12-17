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
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class NodesteadApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private val session = Session(
        serverUrl = "http://server.test/",
        token = "device-token",
        user = SessionUser(id = "u1", name = "Living room tablet", role = "user"),
    )

    private fun api(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        NodesteadApi(
            HttpClient(MockEngine(handler)),
            sessionStore = SessionStore(InMemorySecureStorage()).also { it.save(session) },
            appVersion = "0.1.1",
        )

    private fun respondingWith(status: HttpStatusCode, body: String) =
        api { respond(body, status, jsonHeaders) }

    @Test
    fun statusParsesAllFields() = runTest {
        val body = """
            {"apiVersion":"1.1.0","minAppVersion":"0.1.0","latestAppVersion":"0.2.0","extra":1,
             "maintenance":{"active":true,"message":"Upgrading","until":"2026-12-10T14:00:00Z"}}
        """.trimIndent()

        val result = respondingWith(HttpStatusCode.OK, body).getStatus()

        val status = assertIs<ApiResult.Success<Status>>(result).value
        assertEquals(
            Status(
                apiVersion = "1.1.0",
                minAppVersion = "0.1.0",
                latestAppVersion = "0.2.0",
                maintenance = Maintenance(active = true, message = "Upgrading", until = "2026-12-10T14:00:00Z"),
            ),
            status,
        )
    }

    @Test
    fun statusRequestHitsStatusPathWithAppVersionHeader() = runTest {
        var request: HttpRequestData? = null
        val api = api {
            request = it
            respond(
                """
                    {"apiVersion":"1.1.0","minAppVersion":"0.1.0","latestAppVersion":"0.1.0",
                     "maintenance":{"active":false}}
                """.trimIndent(),
                HttpStatusCode.OK,
                jsonHeaders,
            )
        }

        val result = api.getStatus()

        val status = assertIs<ApiResult.Success<Status>>(result).value
        assertEquals(Maintenance(active = false, message = null, until = null), status.maintenance)
        assertEquals("http://server.test/api/status", request?.url.toString())
        assertEquals("0.1.1", request?.headers?.get(APP_VERSION_HEADER))
    }

    @Test
    fun maintenanceWithUntil() = runTest {
        val body = """{"maintenance":{"active":true,"message":"Back soon","until":"2026-12-10T14:00:00Z"}}"""

        val result = respondingWith(HttpStatusCode.ServiceUnavailable, body).getStatus()

        assertEquals(
            ApiResult.Maintenance(Maintenance(active = true, message = "Back soon", until = "2026-12-10T14:00:00Z")),
            result,
        )
    }

    @Test
    fun maintenanceWithNullUntil() = runTest {
        val body = """{"maintenance":{"active":true,"message":"Back soon","until":null},"other":"x"}"""

        val result = respondingWith(HttpStatusCode.ServiceUnavailable, body).getStatus()

        assertEquals(ApiResult.Maintenance(Maintenance(active = true, message = "Back soon", until = null)), result)
    }

    @Test
    fun maintenanceWithEmptyBodyHasNoDetails() = runTest {
        val result = respondingWith(HttpStatusCode.ServiceUnavailable, "").getStatus()

        assertNull(assertIs<ApiResult.Maintenance>(result).maintenance)
    }

    @Test
    fun maintenanceWithNonJsonBodyHasNoDetails() = runTest {
        val result = api { respond("<html>Service Unavailable</html>", HttpStatusCode.ServiceUnavailable) }.getStatus()

        assertNull(assertIs<ApiResult.Maintenance>(result).maintenance)
    }

    @Test
    fun maintenanceWithUnrelatedJsonHasNoDetails() = runTest {
        val result = respondingWith(HttpStatusCode.ServiceUnavailable, """{"error":"overloaded"}""").getStatus()

        assertNull(assertIs<ApiResult.Maintenance>(result).maintenance)
    }

    @Test
    fun serverErrorIsFailure() = runTest {
        val result = respondingWith(HttpStatusCode.InternalServerError, """{"error":"boom"}""").getStatus()

        val cause = assertIs<ApiResult.Failure>(result).cause
        assertEquals(HttpStatusCode.InternalServerError, assertIs<UnexpectedStatusException>(cause).status)
    }

    @Test
    fun invalidSuccessBodyIsFailure() = runTest {
        val result = respondingWith(HttpStatusCode.OK, """{"unexpected":true}""").getStatus()

        assertIs<ApiResult.Failure>(result)
    }

    @Test
    fun networkErrorIsFailure() = runTest {
        val result = api { throw IOException("connection refused") }.getStatus()

        assertIs<IOException>(assertIs<ApiResult.Failure>(result).cause)
    }
}
