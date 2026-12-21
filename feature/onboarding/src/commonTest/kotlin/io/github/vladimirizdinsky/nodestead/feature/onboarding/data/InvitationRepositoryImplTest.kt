package io.github.vladimirizdinsky.nodestead.feature.onboarding.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.InvitationLink
import io.github.vladimirizdinsky.nodestead.feature.onboarding.domain.JoinResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException

class InvitationRepositoryImplTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val link = InvitationLink("http://192.168.1.20:8080", "abc123")
    private val storage = MemoryStorage()
    private val sessionStore = SessionStore(storage)

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        InvitationRepositoryImpl(
            OnboardingApi(ApiClient(HttpClient(MockEngine(handler)), sessionStore, "0.2.0")),
            sessionStore,
        )

    private fun respondingWith(status: HttpStatusCode, body: String = "") =
        repository { respond(body, status, jsonHeaders) }

    @Test
    fun successSavesSessionForLinkServer() = runTest {
        val body = """{"token":"new-token","user":{"id":"u7","name":"Alex","role":"user"}}"""

        val result = respondingWith(HttpStatusCode.Created, body).redeem(link, "Alex")

        assertEquals(JoinResult.Joined, result)
        val expected = Session("http://192.168.1.20:8080", "new-token", SessionUser("u7", "Alex", "user"))
        assertEquals(expected, sessionStore.session.value)
        assertEquals(expected, SessionStore(storage).session.value)
    }

    @Test
    fun notFoundIsInvitationNotFound() = runTest {
        assertEquals(JoinResult.InvitationNotFound, respondingWith(HttpStatusCode.NotFound).redeem(link, "Alex"))
        assertNull(sessionStore.session.value)
    }

    @Test
    fun goneIsInvitationExpired() = runTest {
        assertEquals(JoinResult.InvitationExpired, respondingWith(HttpStatusCode.Gone).redeem(link, "Alex"))
        assertNull(sessionStore.session.value)
    }

    @Test
    fun otherStatusesAreMapped() = runTest {
        mapOf(
            HttpStatusCode.BadRequest to JoinResult.InvalidName,
            HttpStatusCode.TooManyRequests to JoinResult.TooManyAttempts,
            HttpStatusCode.ServiceUnavailable to JoinResult.ServerUnavailable,
            HttpStatusCode.InternalServerError to JoinResult.UnexpectedError,
        ).forEach { (status, expected) ->
            assertEquals(expected, respondingWith(status).redeem(link, "Alex"), status.toString())
        }
    }

    @Test
    fun networkErrorIsServerUnreachable() = runTest {
        val result = repository { throw IOException("connection refused") }.redeem(link, "Alex")

        assertEquals(JoinResult.ServerUnreachable, result)
        assertNull(sessionStore.session.value)
    }

    @Test
    fun storageFailureIsUnexpectedError() = runTest {
        val store = SessionStore(MemoryStorage(failOnWrite = true))
        val body = """{"token":"new-token","user":{"id":"u7","name":"Alex","role":"user"}}"""
        val engine = MockEngine { respond(body, HttpStatusCode.Created, jsonHeaders) }
        val api = OnboardingApi(ApiClient(HttpClient(engine), store, "0.2.0"))

        val result = InvitationRepositoryImpl(api, store).redeem(link, "Alex")

        assertEquals(JoinResult.UnexpectedError, result)
        assertNull(store.session.value)
    }
}

/** In-memory storage; [failOnWrite] simulates a platform storage that refuses the value. */
internal class MemoryStorage(private val failOnWrite: Boolean = false) : SecureStorage {
    private var value: String? = null

    override fun read(): String? = value

    override fun write(value: String) {
        check(!failOnWrite) { "storage refused the value" }
        this.value = value
    }

    override fun delete() {
        value = null
    }
}
