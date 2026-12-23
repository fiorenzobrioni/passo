package com.callbackdev.passo.core.tracking

import android.app.Application
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.domain.sessions.SessionPlans
import com.callbackdev.passo.core.model.SessionGoalKind
import com.callbackdev.passo.core.model.SessionIntensity
import com.callbackdev.passo.core.model.UnitPreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf

/**
 * A plan's shortcut wears the mark its row wears on the Outings page: the interval walk was set
 * apart from the other walks there, and its shortcut kept the way to a flag until 9 Nov 2026.
 */
@RunWith(AndroidJUnit4::class)
class SessionShortcutsTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()

    /** Pins the shortcut [id], as a launcher does; refused for one that was switched off. */
    private fun pin(id: String) = ShortcutManagerCompat.requestPinShortcut(
        context,
        ShortcutInfoCompat.Builder(context, id).setShortLabel(id).setIntent(Intent(Intent.ACTION_MAIN)).build(),
        null,
    )

    @Test
    fun `a pinned shortcut is switched off once its outing is deleted, and only then`() {
        // The app's page a launcher opens, which the shortcuts open too.
        val launcher = ComponentName(context, "com.callbackdev.passo.Launcher")
        shadowOf(context.packageManager).run {
            addActivityIfNotPresent(launcher)
            addIntentFilterForActivity(
                launcher,
                IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) },
            )
        }
        val walk = SessionPlans.OPEN_WALK.copy(id = 1)
        val run = SessionPlans.NEW.copy(id = 2)
        pin("outing-1")
        pin("outing-2")

        SessionShortcuts.update(context, listOf(walk, run), UnitPreference.METRIC)
        pin("outing-1")

        SessionShortcuts.update(context, listOf(run), UnitPreference.METRIC)
        assertThrows(IllegalArgumentException::class.java) { pin("outing-1") }
        pin("outing-2")
    }

    @Test
    fun `every plan's shortcut wears its own mark`() {
        SessionIntensity.entries.forEach { intensity ->
            SessionGoalKind.entries.forEach { goal ->
                val expected = when {
                    goal == SessionGoalKind.INTERVALS -> R.drawable.ic_shortcut_intervals

                    intensity == SessionIntensity.RUN -> R.drawable.ic_shortcut_run

                    // A walk with no goal (Phase 21): the way that runs on, with no flag.
                    goal == SessionGoalKind.OPEN -> R.drawable.ic_shortcut_open

                    else -> R.drawable.ic_shortcut_outing
                }
                assertEquals("$intensity, $goal", expected, SessionShortcuts.shortcutIcon(intensity, goal))
            }
        }
    }
}
