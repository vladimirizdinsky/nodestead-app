package io.github.vladimirizdinsky.nodestead.core.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UpdateOrAddTest {
    private val success = 0
    private val notFound = -25300
    private val failure = -34018
    private var added = false

    private fun add(status: Int): Int {
        added = true
        return status
    }

    @Test
    fun existingItemIsUpdatedWithoutAdd() {
        val status = updateOrAdd(notFound, update = { success }, add = { add(success) })

        assertEquals(success, status)
        assertFalse(added)
    }

    @Test
    fun missingItemIsAdded() {
        val status = updateOrAdd(notFound, update = { notFound }, add = { add(success) })

        assertEquals(success, status)
        assertTrue(added)
    }

    @Test
    fun failedUpdateIsReturnedWithoutAdd() {
        val status = updateOrAdd(notFound, update = { failure }, add = { add(success) })

        assertEquals(failure, status)
        assertFalse(added)
    }

    @Test
    fun failedAddIsReturned() {
        assertEquals(failure, updateOrAdd(notFound, update = { notFound }, add = { add(failure) }))
    }
}
