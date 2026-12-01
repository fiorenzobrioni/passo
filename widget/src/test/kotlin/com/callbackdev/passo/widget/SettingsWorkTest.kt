package com.callbackdev.passo.widget

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * What a card's settings ask for is the process's work, not the screen's (`SettingsWork`): a
 * choice made as the reader leaves was cut short with the screen's own scope, and the card
 * stayed as it was until the next screen-on (owner, 1 Dec 2026).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsWorkTest {
    @Test
    fun `a choice made as the screen closes is still carried out`() = runTest {
        val process = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))
        val work = SettingsWork(process)
        val screen = CoroutineScope(Job() + StandardTestDispatcher(testScheduler))
        val done = mutableListOf<String>()

        // As the screen did: the choice saved and repainted from a coroutine of its own.
        var cutShort = true
        screen.launch {
            delay(50)
            cutShort = false
        }
        // As it does now: handed to the process.
        screen.launch {
            work.run {
                done += "saved"
                delay(50)
                done += "repainted"
            }
        }
        runCurrent()
        screen.cancel()
        advanceUntilIdle()

        assertThat(cutShort).isTrue()
        assertThat(done).containsExactly("saved", "repainted").inOrder()
        process.cancel()
    }

    @Test
    fun `the work is done one piece at a time, in the order it was asked`() = runTest {
        val process = CoroutineScope(SupervisorJob() + StandardTestDispatcher(testScheduler))
        val work = SettingsWork(process)
        val done = mutableListOf<String>()

        // A slow first choice, a quick second one, and the repaint as the screen closes.
        work.run {
            done += "blue saved"
            delay(100)
            done += "blue repainted"
        }
        work.run {
            done += "green saved"
            delay(10)
            done += "green repainted"
        }
        work.run { done += "settled" }
        advanceUntilIdle()

        assertThat(done)
            .containsExactly("blue saved", "blue repainted", "green saved", "green repainted", "settled")
            .inOrder()
        process.cancel()
    }

    @Test
    fun `a piece that fails does not hold up what was asked after it`() = runTest {
        val failures = mutableListOf<Throwable>()
        val process = CoroutineScope(
            SupervisorJob() + StandardTestDispatcher(testScheduler) +
                CoroutineExceptionHandler { _, e -> failures += e },
        )
        val work = SettingsWork(process)
        var settled = false

        work.run { error("the look could not be written") }
        work.run { settled = true }
        advanceUntilIdle()

        assertThat(failures.map { it.message }).containsExactly("the look could not be written")
        assertThat(settled).isTrue()
        process.cancel()
    }
}
