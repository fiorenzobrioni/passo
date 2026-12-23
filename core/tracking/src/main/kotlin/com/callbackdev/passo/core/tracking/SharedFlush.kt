package com.callbackdev.passo.core.tracking

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * One flush of the sensor at a time, shared by whoever asks for it while it is under way: its
 * completion covers them all. [request] asks the hardware, and says whether an answer will come.
 *
 * A flush whose answer never came is forgotten when the wait for it gives up: the sensor is
 * registered again at every change of the screen, which drops the answers still on their way,
 * and a flush kept waiting for one of those would stand in for every later one, the shutdown's
 * included, until the service's end.
 *
 * Main thread only, like the tracking service that drives it.
 */
internal class SharedFlush(private val request: () -> Boolean) {
    private var pending: CompletableDeferred<Unit>? = null

    /** Asks, or joins the flush under way; false when it is refused, or silent for [timeoutMillis]. */
    suspend fun await(timeoutMillis: Long): Boolean {
        val done = pending ?: CompletableDeferred<Unit>().also { fresh ->
            pending = fresh
            if (!request()) {
                pending = null
                return false
            }
        }
        val answered = withTimeoutOrNull(timeoutMillis) { done.await() } != null
        if (!answered && pending === done) pending = null
        return answered
    }

    /** The sensor has handed over everything it held when it was asked. */
    fun completed() {
        pending?.complete(Unit)
        pending = null
    }
}
