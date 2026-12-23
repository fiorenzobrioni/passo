package com.callbackdev.passo.feature.sessions

import com.callbackdev.passo.core.data.tracking.LiveToday
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Test

/** «The rest of the day» is of the day it is, however long ago the page was first opened. */
class StepsOfTodayTest {
    private val stored: (Long) -> Flow<Int> = { day -> flowOf(if (day == MONDAY) 9_000 else 300) }

    @Test
    fun `when the day turns, the count is the new day's`() = runBlocking {
        val day = MutableStateFlow(MONDAY)
        val live = MutableStateFlow<LiveToday?>(null)
        val steps = stepsOfToday(day, live, stored)
        assertThat(steps.first()).isEqualTo(9_000)

        day.value = MONDAY + 1
        assertThat(steps.first()).isEqualTo(300)

        // The service's own count, of that day only.
        live.value = LiveToday(MONDAY + 1, 450, emptyList())
        assertThat(steps.first()).isEqualTo(450)
        live.value = LiveToday(MONDAY, 9_100, emptyList())
        assertThat(steps.first()).isEqualTo(300)
    }

    private companion object {
        const val MONDAY = 20_000L
    }
}
