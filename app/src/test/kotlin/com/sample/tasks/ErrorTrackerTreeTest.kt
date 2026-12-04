package com.sample.tasks

import com.sample.tasks.core.domain.errortracker.ErrorTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorTrackerTreeTest {

    private val errorTracker = FakeErrorTracker()
    private val tree = ErrorTrackerTree(errorTracker)

    @Test
    fun `an error with an exception is recorded together with its message`() {
        val exception = IllegalStateException("boom")

        tree.e(exception, "Session cannot be read")

        assertEquals(listOf<Throwable>(exception), errorTracker.exceptions)
        assertTrue(errorTracker.messages.single().startsWith("Session cannot be read"))
    }

    @Test
    fun `a warning without an exception is logged`() {
        tree.w("Sync skipped")

        assertEquals(listOf("Sync skipped"), errorTracker.messages)
        assertTrue(errorTracker.exceptions.isEmpty())
    }

    @Test
    fun `anything below a warning is ignored`() {
        tree.i("Signed in")
        tree.d(IllegalStateException("boom"), "Debug detail")

        assertTrue(errorTracker.messages.isEmpty())
        assertTrue(errorTracker.exceptions.isEmpty())
    }

    private class FakeErrorTracker : ErrorTracker {
        val exceptions = mutableListOf<Throwable>()
        val messages = mutableListOf<String>()

        override fun recordException(throwable: Throwable) {
            exceptions += throwable
        }

        override fun log(message: String) {
            messages += message
        }
    }
}
