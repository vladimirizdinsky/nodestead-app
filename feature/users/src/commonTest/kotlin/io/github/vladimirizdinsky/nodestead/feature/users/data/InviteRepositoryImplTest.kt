package io.github.vladimirizdinsky.nodestead.feature.users.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.session.SecureStorage
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreateInvitationResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.CreatedInvitation
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationValidity
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.content.TextContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class InviteRepositoryImplTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val sessionStore = SessionStore(MemoryStorage()).also {
        it.save(Session("http://home.test:8080", "admin-token", SessionUser("u1", "Alex", "admin")))
    }
    private val requests = mutableListOf<HttpRequestData>()

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        InviteRepositoryImpl(
            UsersApi(
                ApiClient(
                    HttpClient(
                        MockEngine {
                            requests += it
                            handler(it)
                        },
                    ),
                    sessionStore,
                    "0.3.0",
                ),
            ),
        )

    private fun respondingWith(status: HttpStatusCode, body: String = "") =
        repository { respond(body, status, jsonHeaders) }

    private fun invitationBody(expiresAt: String = "2026-12-18T12:00:00Z") =
        """{"code":"abc","link":"http://home.test:8080/invite/abc","expiresAt":"$expiresAt","userId":"u9"}"""

    @Test
    fun createdInvitationHasLinkAndExpiry() = runTest {
        val result = respondingWith(HttpStatusCode.Created, invitationBody())
            .create(InvitationRole.User, InvitationValidity.OneHour)

        val expected = CreatedInvitation("http://home.test:8080/invite/abc", Instant.parse("2026-12-18T12:00:00Z"))
        assertEquals(CreateInvitationResult.Created(expected), result)
    }

    @Test
    fun sendsApiValuesOfEachRoleAndValidity() = runTest {
        val repository = respondingWith(HttpStatusCode.Created, invitationBody())
        val validities = mapOf(
            InvitationValidity.FifteenMinutes to "15m",
            InvitationValidity.OneHour to "1h",
            InvitationValidity.ThreeHours to "3h",
            InvitationValidity.SixHours to "6h",
            InvitationValidity.TwelveHours to "12h",
        )
        val roles = mapOf(
            InvitationRole.Admin to "admin",
            InvitationRole.User to "user",
            InvitationRole.Visitor to "visitor",
        )

        validities.keys.forEach { repository.create(InvitationRole.User, it) }
        roles.keys.forEach { repository.create(it, InvitationValidity.OneHour) }

        val expected = validities.values.map { """{"role":"user","validity":"$it"}""" } +
            roles.values.map { """{"role":"$it","validity":"1h"}""" }
        assertEquals(expected, requests.map { (it.body as TextContent).text })
    }

    @Test
    fun forbiddenIsForbidden() = runTest {
        val result = respondingWith(HttpStatusCode.Forbidden).create(InvitationRole.User, InvitationValidity.OneHour)

        assertEquals(CreateInvitationResult.Forbidden, result)
    }

    @Test
    fun maintenanceIsServerUnavailable() = runTest {
        val result = respondingWith(HttpStatusCode.ServiceUnavailable)
            .create(InvitationRole.User, InvitationValidity.OneHour)

        assertEquals(CreateInvitationResult.ServerUnavailable, result)
    }

    @Test
    fun networkErrorIsServerUnreachable() = runTest {
        val result = repository { throw IOException("offline") }
            .create(InvitationRole.User, InvitationValidity.OneHour)

        assertEquals(CreateInvitationResult.ServerUnreachable, result)
    }

    @Test
    fun badRequestIsUnexpectedError() = runTest {
        val result = respondingWith(HttpStatusCode.BadRequest).create(InvitationRole.User, InvitationValidity.OneHour)

        assertEquals(CreateInvitationResult.UnexpectedError, result)
    }

    @Test
    fun invalidExpiryIsUnexpectedError() = runTest {
        val result = respondingWith(HttpStatusCode.Created, invitationBody(expiresAt = "tomorrow"))
            .create(InvitationRole.User, InvitationValidity.OneHour)

        assertEquals(CreateInvitationResult.UnexpectedError, result)
    }
}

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
