package io.github.vladimirizdinsky.nodestead.feature.maintenance.domain

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class CheckServerStatusUseCaseTest {
    private class FakeServerStatusRepository(private val result: Result<ServerState>) : ServerStatusRepository {
        var calls = 0
            private set

        override suspend fun getServerState(): Result<ServerState> {
            calls++
            return result
        }
    }

    @Test
    fun returnsTheStateOfTheRepository() = runTest {
        val repository = FakeServerStatusRepository(Result.success(ServerState.Maintenance("Upgrading", null)))

        val result = CheckServerStatusUseCaseImpl(repository)()

        assertEquals(Result.success<ServerState>(ServerState.Maintenance("Upgrading", null)), result)
        assertEquals(1, repository.calls)
    }

    @Test
    fun passesFailuresThrough() = runTest {
        val cause = IllegalStateException("offline")

        val result = CheckServerStatusUseCaseImpl(FakeServerStatusRepository(Result.failure(cause)))()

        assertSame(cause, result.exceptionOrNull())
    }
}
