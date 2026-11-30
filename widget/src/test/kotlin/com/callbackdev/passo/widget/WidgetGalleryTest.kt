package com.callbackdev.passo.widget

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ResolveInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.designsystem.theme.WidgetCardColor
import com.callbackdev.passo.core.designsystem.theme.WidgetFinish
import com.callbackdev.passo.core.domain.today.DayMinute
import com.callbackdev.passo.core.domain.today.HourlySteps
import com.callbackdev.passo.core.domain.today.TodayOverview
import com.callbackdev.passo.core.domain.widget.CountingState
import com.callbackdev.passo.core.model.Profile
import com.callbackdev.passo.core.model.Session
import com.callbackdev.passo.core.model.SessionGoalKind
import com.callbackdev.passo.core.model.SessionIntensity
import com.callbackdev.passo.core.model.SessionMilestone
import com.callbackdev.passo.core.model.SessionState
import com.callbackdev.passo.core.model.SessionTotals
import com.callbackdev.passo.core.tracking.AppDoors
import com.callbackdev.passo.core.tracking.SessionControl
import com.callbackdev.passo.core.tracking.TrackingControl
import com.callbackdev.passo.widget.glance.GlanceWidgetContent
import com.callbackdev.passo.widget.words.WordsWidgetContent
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Every form of both cards, drawn to `build/screenshots` to be looked at after a change to a
 * layout (CLAUDE.md). Not an assertion: the arithmetic is pinned by the layout tests.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h891dp-xhdpi")
class WidgetGalleryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val out = File("build/screenshots")

    private val sizes = listOf(
        Grants.OneByOne,
        Grants.TwoByOne,
        Grants.ThreeByOne,
        Grants.FourByOne,
        Grants.TwoByTwo,
        Grants.ThreeByTwo,
        Grants.FourByTwo,
        Grants.FourByThree,
    )

    @Test
    fun `at a glance, every size`() {
        val board = HomeBoard(context, widthDp = 380)
        sizes.forEach { size ->
            board.row(size to renderCard(context, size) { GlanceWidgetContent(WidgetSamples.model()) })
        }
        board.draw().saveTo(out, "widget-glance-sizes")
    }

    @Test
    fun `in words, every size`() {
        val board = HomeBoard(context, widthDp = 380)
        sizes.forEach { size ->
            board.row(size to renderCard(context, size) { WordsWidgetContent(WidgetSamples.model()) })
        }
        board.draw().saveTo(out, "widget-words-sizes")
    }

    @Test
    fun `the pair side by side, in every dress`() {
        val looks = listOf(
            WidgetLook(),
            WidgetLook(cardColor = WidgetCardColor.CLAY),
            WidgetLook(background = WidgetBackground.LIGHT),
            WidgetLook(background = WidgetBackground.DARK),
            WidgetLook(opacityPct = 0, background = WidgetBackground.SYSTEM),
        )
        val board = HomeBoard(context, widthDp = 380)
        looks.forEach { look ->
            board.row(
                Grants.FourByOne to
                    renderCard(context, Grants.FourByOne) { GlanceWidgetContent(WidgetSamples.model(look)) },
            )
            board.row(
                Grants.FourByOne to
                    renderCard(context, Grants.FourByOne) { WordsWidgetContent(WidgetSamples.model(look)) },
            )
        }
        board.draw().saveTo(out, "widget-dresses")
    }

    @Test
    fun `every finish, on every kind of ground`() {
        WidgetFinish.entries.forEach { finish ->
            fun look(color: WidgetCardColor) = WidgetLook(cardColor = color, finish = finish)
            val board = HomeBoard(context, widthDp = 380)
            board.row(
                Grants.FourByOne to
                    renderCard(context, Grants.FourByOne) {
                        GlanceWidgetContent(WidgetSamples.model(look(WidgetCardColor.GREEN)))
                    },
            )
            board.row(
                Grants.FourByOne to
                    renderCard(context, Grants.FourByOne) {
                        WordsWidgetContent(WidgetSamples.model(look(WidgetCardColor.OCHRE)))
                    },
            )
            board.row(
                Grants.TwoByTwo to
                    renderCard(context, Grants.TwoByTwo) {
                        GlanceWidgetContent(WidgetSamples.model(look(WidgetCardColor.CLAY)))
                    },
                Grants.TwoByTwo to
                    renderCard(context, Grants.TwoByTwo) {
                        WordsWidgetContent(WidgetSamples.model(look(WidgetCardColor.PLUM)))
                    },
            )
            board.row(
                Grants.FourByTwo to
                    renderCard(context, Grants.FourByTwo) {
                        GlanceWidgetContent(WidgetSamples.model(look(WidgetCardColor.BLUE)))
                    },
            )
            listOf(
                WidgetLook(background = WidgetBackground.LIGHT, finish = finish),
                WidgetLook(background = WidgetBackground.DARK, finish = finish),
                WidgetLook(cardColor = WidgetCardColor.TEAL, finish = finish, opacityPct = 60),
            ).forEach { look ->
                board.row(
                    Grants.FourByOne to
                        renderCard(context, Grants.FourByOne) { GlanceWidgetContent(WidgetSamples.model(look)) },
                )
            }
            board.draw().saveTo(out, "widget-finish-${finish.name.lowercase()}")
        }
    }

    @Test
    fun `the last seven days under the count`() {
        val look = WidgetLook(panel = WidgetPanel.WEEK)
        val board = HomeBoard(context, widthDp = 380)
        listOf(Grants.ThreeByTwo, Grants.FourByTwo, Grants.FourByThree).forEach { size ->
            board.row(size to renderCard(context, size) { GlanceWidgetContent(WidgetSamples.model(look)) })
        }
        board.draw().saveTo(out, "widget-glance-week")
    }

    @Test
    fun `the ring on the right`() {
        val look = WidgetLook(arrangement = WidgetArrangement.RING_END)
        val board = HomeBoard(context, widthDp = 380)
        listOf(Grants.TwoByOne, Grants.ThreeByOne, Grants.FourByOne, Grants.FourByTwo).forEach { size ->
            board.row(size to renderCard(context, size) { GlanceWidgetContent(WidgetSamples.model(look)) })
        }
        board.draw().saveTo(out, "widget-glance-mirrored")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xhdpi")
    fun `in Italian, side by side`() {
        val board = HomeBoard(context, widthDp = 380)
        listOf(Grants.OneByOne to Grants.OneByOne, Grants.TwoByOne to Grants.TwoByOne).forEach { (a, b) ->
            board.row(
                a to renderCard(context, a) { GlanceWidgetContent(WidgetSamples.model()) },
                b to renderCard(context, b) { WordsWidgetContent(WidgetSamples.model()) },
            )
        }
        listOf(Grants.ThreeByOne, Grants.FourByOne, Grants.FourByTwo, Grants.FourByThree).forEach { size ->
            board.row(size to renderCard(context, size) { GlanceWidgetContent(WidgetSamples.model()) })
            board.row(size to renderCard(context, size) { WordsWidgetContent(WidgetSamples.model()) })
        }
        board.row(
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { GlanceWidgetContent(WidgetSamples.model()) },
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { WordsWidgetContent(WidgetSamples.model()) },
        )
        board.draw().saveTo(out, "widget-italian")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xhdpi", fontScale = 1.3f)
    fun `the goal reached, in Italian at large text`() {
        // The owner's card of 5 Oct 2026: the whole sentence would lose its time, the short one keeps it.
        val minutes = (13 * 60 until 14 * 60 + 40).map { DayMinute(it, 96) }
        val overview = TodayOverview.of(
            minutes = minutes,
            profile = Profile(heightMeters = 1.78, weightKg = 74.0),
            goalSteps = 8_000,
            nowMinute = 15 * 60.0,
            typical = null,
        )
        val model = WidgetSamples.model().copy(day = WidgetDay(overview, HourlySteps.of(minutes), 15 * 60))
        val board = HomeBoard(context, widthDp = 380)
        listOf(Grants.FourByOne, Grants.TwoByTwo).forEach { size ->
            board.row(size to renderCard(context, size) { GlanceWidgetContent(model) })
        }
        board.draw().saveTo(out, "widget-goal-reached-large-text")
    }

    @Test
    fun `states that are not counting`() {
        val board = HomeBoard(context, widthDp = 380)
        listOf(
            CountingState.PAUSED,
            CountingState.STOPPED,
            CountingState.PERMISSION_NEEDED,
            CountingState.NOT_SET_UP,
        ).forEach { state ->
            val model = WidgetSamples.model(state = state).let { if (state.hasCount) it else it.copy(day = null) }
            board.row(Grants.FourByOne to renderCard(context, Grants.FourByOne) { GlanceWidgetContent(model) })
            board.row(Grants.FourByOne to renderCard(context, Grants.FourByOne) { WordsWidgetContent(model) })
        }
        board.row(
            Grants.FourByOne to renderCard(context, Grants.FourByOne) {
                GlanceWidgetContent(WidgetModel.unavailable())
            },
        )
        val paused = WidgetSamples.model(state = CountingState.PAUSED)
        board.row(
            Grants.OneByOne to renderCard(context, Grants.OneByOne) { GlanceWidgetContent(paused) },
            Grants.TwoByOne to renderCard(context, Grants.TwoByOne) { GlanceWidgetContent(paused) },
        )
        board.row(
            Grants.OneByOne to renderCard(context, Grants.OneByOne) { WordsWidgetContent(paused) },
            Grants.TwoByOne to renderCard(context, Grants.TwoByOne) { WordsWidgetContent(paused) },
        )
        board.row(
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { GlanceWidgetContent(paused) },
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { WordsWidgetContent(paused) },
        )
        board.row(Grants.FourByTwo to renderCard(context, Grants.FourByTwo) { GlanceWidgetContent(paused) })
        board.draw().saveTo(out, "widget-states")
    }

    @Test
    fun `an outing under way takes the sentence's place`() {
        val outing = Session(
            planId = 1,
            name = null,
            goalKind = SessionGoalKind.TIME,
            goalValue = 20,
            intensity = SessionIntensity.BRISK,
            milestones = setOf(SessionMilestone.HALF),
            vibrate = true,
            localEpochDay = 0,
            startedAtMillis = 0,
            totals = SessionTotals(steps = 1_240, movingMillis = 12 * 60_000L),
        )
        val walking = WidgetSamples.model().copy(session = outing)
        val paused = walking.copy(session = outing.copy(state = SessionState.PAUSED))
        val board = HomeBoard(context, widthDp = 380)
        listOf(walking, paused).forEach { model ->
            board.row(Grants.FourByOne to renderCard(context, Grants.FourByOne) { GlanceWidgetContent(model) })
            board.row(Grants.FourByOne to renderCard(context, Grants.FourByOne) { WordsWidgetContent(model) })
        }
        board.row(
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { GlanceWidgetContent(walking) },
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { WordsWidgetContent(walking) },
        )
        board.row(Grants.FourByTwo to renderCard(context, Grants.FourByTwo) { GlanceWidgetContent(walking) })
        board.draw().saveTo(out, "widget-outing")
    }

    @Test
    fun `an open outing under way says how far it has come, with no goal`() {
        val open = Session(
            planId = 1,
            name = null,
            goalKind = SessionGoalKind.OPEN,
            goalValue = 0,
            intensity = SessionIntensity.FREE,
            milestones = emptySet(),
            vibrate = true,
            localEpochDay = 0,
            startedAtMillis = 0,
            totals = SessionTotals(steps = 2_820, movingMillis = 25 * 60_000L, distanceMeters = 2_100.0),
        )
        val walking = WidgetSamples.model().copy(session = open)
        val board = HomeBoard(context, widthDp = 380)
        board.row(Grants.FourByOne to renderCard(context, Grants.FourByOne) { GlanceWidgetContent(walking) })
        board.row(Grants.FourByOne to renderCard(context, Grants.FourByOne) { WordsWidgetContent(walking) })
        board.row(
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { GlanceWidgetContent(walking) },
            Grants.TwoByTwo to renderCard(context, Grants.TwoByTwo) { WordsWidgetContent(walking) },
        )
        board.draw().saveTo(out, "widget-open-outing")
    }

    @Test
    fun `a card that shows an outing opens that outing, any other Today`() {
        // The app's launcher activity, which this module does not have.
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(context.packageName)
        val info = ResolveInfo().apply {
            activityInfo = ActivityInfo().apply {
                packageName = context.packageName
                name = "com.callbackdev.passo.MainActivity"
            }
        }
        shadowOf(context.packageManager).addResolveInfoForIntent(launcher, info)
        val outing = WidgetSamples.model().copy(
            session = Session(
                id = 31,
                planId = 1,
                name = null,
                goalKind = SessionGoalKind.OPEN,
                goalValue = 0,
                intensity = SessionIntensity.FREE,
                milestones = emptySet(),
                vibrate = true,
                localEpochDay = 0,
                startedAtMillis = 0,
            ),
        )
        val tap = checkNotNull(widgetTapIntent(context, outing.state, outing.session?.id))
        assertThat(tap.getLongExtra(SessionControl.EXTRA_OPEN_OUTING, 0L)).isEqualTo(31L)
        assertThat(tap.hasExtra(AppDoors.EXTRA_OPEN_TODAY)).isFalse()
        // Today by name: the launcher's intent alone brings the app back on the page it was left on.
        val day = checkNotNull(widgetTapIntent(context, WidgetSamples.model().state))
        assertThat(day.hasExtra(SessionControl.EXTRA_OPEN_OUTING)).isFalse()
        assertThat(day.getBooleanExtra(AppDoors.EXTRA_OPEN_TODAY, false)).isTrue()
        assertThat(day.hasExtra(TrackingControl.EXTRA_RESUME)).isFalse()
        // Paused: Today, where its button is, asking to resume.
        val paused = checkNotNull(widgetTapIntent(context, CountingState.PAUSED))
        assertThat(paused.getBooleanExtra(AppDoors.EXTRA_OPEN_TODAY, false)).isTrue()
        assertThat(paused.getBooleanExtra(TrackingControl.EXTRA_RESUME, false)).isTrue()
    }
}
