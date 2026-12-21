package io.github.vladimirizdinsky.nodestead.feature.users.data

import io.github.vladimirizdinsky.nodestead.core.network.ApiClient
import io.github.vladimirizdinsky.nodestead.core.session.Session
import io.github.vladimirizdinsky.nodestead.core.session.SessionStore
import io.github.vladimirizdinsky.nodestead.core.session.SessionUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.InvitationRole
import io.github.vladimirizdinsky.nodestead.feature.users.domain.LoadUsersResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.ManagedUser
import io.github.vladimirizdinsky.nodestead.feature.users.domain.RevokeUserResult
import io.github.vladimirizdinsky.nodestead.feature.users.domain.UsersError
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
import kotlin.time.Instant

class UsersRepositoryImplTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val sessionStore = SessionStore(MemoryStorage()).also {
        it.save(Session("http://home.test:8080", "admin-token", SessionUser("u1", "Alex", "admin")))
    }

    private fun repository(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        UsersRepositoryImpl(UsersApi(ApiClient(HttpClient(MockEngine { handler(it) }), sessionStore, "0.3.0")))

    private fun respondingWith(status: HttpStatusCode, body: String = "") =
        repository { respond(body, status, jsonHeaders) }

    private fun listBody(vararg entries: String) = """{"users":[${entries.joinToString(",")}]}"""

    @Test
    fun listMapsMembersAndPendingInvitations() = runTest {
        val body = listBody(
            """{"id":"u1","name":"Alex","role":"admin","expiresAt":null}""",
            """{"id":"u2","name":"Sam","role":"user","expiresAt":null}""",
            """{"id":"u3","name":"","role":"visitor","expiresAt":"2026-12-18T12:00:00Z"}""",
        )

        val result = respondingWith(HttpStatusCode.OK, body).list()

        val expected = listOf(
            ManagedUser.Member("u1", "Alex", InvitationRole.Admin),
            ManagedUser.Member("u2", "Sam", InvitationRole.User),
            ManagedUser.PendingInvitation("u3", InvitationRole.Visitor, Instant.parse("2026-12-18T12:00:00Z")),
        )
        assertEquals(LoadUsersResult.Loaded(expected), result)
    }

    @Test
    fun listWithUnknownRoleIsUnexpected() = runTest {
        val body = listBody("""{"id":"u1","name":"Alex","role":"owner","expiresAt":null}""")

        assertEquals(LoadUsersResult.Failed(UsersError.Unexpected), respondingWith(HttpStatusCode.OK, body).list())
    }

    @Test
    fun listWithInvalidExpiryIsUnexpected() = runTest {
        val body = listBody("""{"id":"u3","name":"","role":"user","expiresAt":"tomorrow"}""")

        assertEquals(LoadUsersResult.Failed(UsersError.Unexpected), respondingWith(HttpStatusCode.OK, body).list())
    }

    @Test
    fun listErrorsAreMapped() = runTest {
        assertEquals(
            LoadUsersResult.Failed(UsersError.Forbidden),
            respondingWith(HttpStatusCode.Forbidden).list(),
        )
        assertEquals(
            LoadUsersResult.Failed(UsersError.ServerUnavailable),
            respondingWith(HttpStatusCode.ServiceUnavailable).list(),
        )
        assertEquals(
            LoadUsersResult.Failed(UsersError.ServerUnreachable),
            repository { throw IOException("offline") }.list(),
        )
    }

    @Test
    fun revokeNoContentIsRevoked() = runTest {
        assertEquals(RevokeUserResult.Revoked, repository { respond("", HttpStatusCode.NoContent) }.revoke("u2"))
    }

    @Test
    fun revokeNotFoundIsRevoked() = runTest {
        assertEquals(RevokeUserResult.Revoked, respondingWith(HttpStatusCode.NotFound).revoke("u2"))
    }

    @Test
    fun revokeErrorsAreMapped() = runTest {
        assertEquals(
            RevokeUserResult.Failed(UsersError.Forbidden),
            respondingWith(HttpStatusCode.Forbidden).revoke("u2"),
        )
        assertEquals(
            RevokeUserResult.Failed(UsersError.Unexpected),
            respondingWith(HttpStatusCode.Conflict).revoke("u1"),
        )
        assertEquals(
            RevokeUserResult.Failed(UsersError.ServerUnreachable),
            repository { throw IOException("offline") }.revoke("u2"),
        )
    }
}
