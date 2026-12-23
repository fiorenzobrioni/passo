package com.callbackdev.passo.core.tracking

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** The sensor's flush, shared while it is under way and never waited for twice once lost. */
class SharedFlushTest {
    private var asked = 0

    @Test
    fun `an answer lost does not stand in for the next flush`() = runBlocking {
        val flush = SharedFlush {
            asked++
            true
        }

        // The sensor was registered again meanwhile: the answer never comes.
        assertThat(flush.await(SHORT_MILLIS)).isFalse()

        val next = async(start = CoroutineStart.UNDISPATCHED) { flush.await(LONG_MILLIS) }
        assertThat(asked).isEqualTo(2)
        flush.completed()
        assertThat(next.await()).isTrue()
    }

    @Test
    fun `asked twice at once, the hardware is asked once and both hear the answer`() = runBlocking {
        val flush = SharedFlush {
            asked++
            true
        }

        val first = async(start = CoroutineStart.UNDISPATCHED) { flush.await(LONG_MILLIS) }
        val second = async(start = CoroutineStart.UNDISPATCHED) { flush.await(LONG_MILLIS) }
        flush.completed()

        assertThat(first.await()).isTrue()
        assertThat(second.await()).isTrue()
        assertThat(asked).isEqualTo(1)
    }

    @Test
    fun `refused, it is not waited for, and is asked again next time`() = runBlocking {
        val flush = SharedFlush {
            asked++
            false
        }

        assertThat(flush.await(LONG_MILLIS)).isFalse()
        assertThat(flush.await(LONG_MILLIS)).isFalse()
        assertThat(asked).isEqualTo(2)
    }

    private companion object {
        const val SHORT_MILLIS = 20L
        const val LONG_MILLIS = 5_000L
    }
}
