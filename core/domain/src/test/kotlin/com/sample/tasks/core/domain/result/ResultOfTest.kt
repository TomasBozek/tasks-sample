package com.sample.tasks.core.domain.result

import com.sample.tasks.core.domain.error.NoConnectionException
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class ResultOfTest {

    @Test
    fun `domain exception becomes error`() {
        val exception = NoConnectionException()

        val result = resultOf { throw exception }

        assertSame(exception, (result as DataResult.Error).exception)
    }

    @Test
    fun `other exception is not caught`() {
        assertThrows(IllegalStateException::class.java) {
            resultOf { error("unexpected") }
        }
    }
}
