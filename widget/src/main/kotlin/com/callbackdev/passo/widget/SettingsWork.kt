package com.callbackdev.passo.widget

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * What a card's settings screen asks for, carried out by the process and not by the screen
 * (`docs/adr/0005-widgets.md`, decision 17; owner, 1 Dec 2026: the card "not always at once,
 * often many seconds or the wake from standby").
 *
 * The screen's own scope ends with the screen. A choice made as the reader leaves (a tap, then
 * «Done» or back at once) was cut short there: saved and never repainted, or not saved at all,
 * and the card stayed as it was until the tracking service repainted it at the next screen-on.
 * [scope] is the process's, so nothing a screen does to itself reaches the work.
 *
 * One piece of work at a time, in the order asked: a look saved first is repainted first, and
 * what is asked last (the repaint as the screen closes) runs after every choice still on its
 * way. Asked from the main thread on a scope that starts at once, so the order of the calls is
 * the order of the work.
 */
internal class SettingsWork(private val scope: CoroutineScope) {
    private val order = Mutex()

    fun run(work: suspend () -> Unit): Job = scope.launch { order.withLock { work() } }
}
