package io.github.vladimirizdinsky.nodestead.feature.maintenance.data

import io.github.vladimirizdinsky.nodestead.core.network.APP_VERSION_HEADER
import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.network.ApiResult
import io.github.vladimirizdinsky.nodestead.core.network.Maintenance
import io.github.vladimirizdinsky.nodestead.core.network.NoServerException
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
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

class StatusApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val requests = mutableListOf<HttpRequestData>()
    private val session = Session(
        serverUrl = "http://server.test/",
        token = "device-token",
        user = SessionUser("u1", "Living room tablet", "user"),
    )

    private fun api(body: String, store: SessionStore = SessionStore(MemoryStorage()).also { it.save(session) }) =
        StatusApi(
            ApiClient(
                HttpClient(
                    MockEngine {
                        requests += it
                        respond(body, HttpStatusCode.OK, jsonHeaders)
                    },
                ),
                sessionStore = store,
                appVersion = "0.1.1",
            ),
        )

    @Test
    fun statusParsesAllFields() = runTest {
        val body = """
            {"apiVersion":"1.1.0","minAppVersion":"0.1.0","latestAppVersion":"0.2.0","extra":1,
             "maintenance":{"active":true,"message":"Upgrading","until":"2026-12-10T14:00:00Z"}}
        """.trimIndent()

        val result = api(body).getStatus()

        val expected = Status(
            apiVersion = "1.1.0",
            minAppVersion = "0.1.0",
            latestAppVersion = "0.2.0",
            maintenance = Maintenance(active = true, message = "Upgrading", until = "2026-12-10T14:00:00Z"),
        )
        assertEquals(ApiResult.Success(expected), result)
    }

    @Test
    fun statusIsGetOnSessionServerWithAppVersionWithoutToken() = runTest {
        val body = """{"apiVersion":"1.1.0","minAppVersion":"0.1.0","latestAppVersion":"0.1.0",""" +
            """"maintenance":{"active":false}}"""

        val result = api(body).getStatus()

        val status = assertIs<ApiResult.Success<Status>>(result).value
        assertEquals(Maintenance(active = false, message = null, until = null), status.maintenance)
        val request = requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("http://server.test/api/status", request.url.toString())
        assertEquals("0.1.1", request.headers[APP_VERSION_HEADER])
        assertNull(request.headers[HttpHeaders.Authorization])
    }

    @Test
    fun statusWithoutSessionSendsNothing() = runTest {
        val result = api("", SessionStore(MemoryStorage())).getStatus()

        assertIs<NoServerException>(assertIs<ApiResult.Failure>(result).cause)
        assertTrue(requests.isEmpty())
    }
}
