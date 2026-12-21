package io.github.vladimirizdinsky.nodestead.feature.maintenance.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.maintenance.domain.ServerState
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ServerStatusRepositoryImplTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = Session("http://server.test", "device-token", SessionUser("u1", "Living room tablet", "user"))

    private fun repository(status: HttpStatusCode, body: String): ServerStatusRepositoryImpl {
        val engine = MockEngine { respond(body, status, jsonHeaders) }
        return ServerStatusRepositoryImpl(
            StatusApi(
                ApiClient(
                    HttpClient(engine),
                    sessionStore = SessionStore(MemoryStorage()).also { it.save(session) },
                    appVersion = "0.1.0",
                ),
            ),
        )
    }

    @Test
    fun okStatusGivesNormal() = runTest {
        val body = """
            {"apiVersion":"1.1.0","minAppVersion":"0.1.0","latestAppVersion":"0.2.0","maintenance":{"active":false}}
        """.trimIndent()

        val result = repository(HttpStatusCode.OK, body).getServerState()

        assertEquals(Result.success<ServerState>(ServerState.Normal), result)
    }

    @Test
    fun maintenanceWithBodyGivesMaintenanceWithMessageAndUntil() = runTest {
        val body = """
            {"maintenance":{"active":true,"message":"Upgrading","until":"2026-01-01T12:00:00Z"}}
        """.trimIndent()

        val result = repository(HttpStatusCode.ServiceUnavailable, body).getServerState()

        assertEquals(
            Result.success<ServerState>(ServerState.Maintenance("Upgrading", "2026-01-01T12:00:00Z")),
            result,
        )
    }

    @Test
    fun maintenanceWithoutBodyGivesUnavailable() = runTest {
        val result = repository(HttpStatusCode.ServiceUnavailable, "").getServerState()

        assertEquals(Result.success<ServerState>(ServerState.Unavailable), result)
    }

    @Test
    fun otherErrorGivesFailure() = runTest {
        val result = repository(HttpStatusCode.InternalServerError, "").getServerState()

        assertTrue(result.isFailure)
    }
}

/** In-memory storage. */
internal class MemoryStorage : SecureStorage {
    private var value: String? = null

    override fun read(): String? = value

    override fun write(value: String) {
        this.value = value
    }

    override fun delete() {
        value = null
    }
}
