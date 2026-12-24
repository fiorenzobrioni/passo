package com.callbackdev.passo.feature.today

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.sessions.LiveSessionState
import com.callbackdev.passo.core.designsystem.components.SessionCardActions
import com.callbackdev.passo.core.designsystem.components.SessionCardTags
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.domain.routes.GpsLine
import com.callbackdev.passo.core.domain.routes.GpsLineAction
import com.callbackdev.passo.core.domain.routes.LiveMeasure
import com.callbackdev.passo.core.domain.sessions.Outing
import com.callbackdev.passo.core.domain.sessions.SessionPlans
import com.callbackdev.passo.core.domain.today.DayMinute
import com.callbackdev.passo.core.domain.today.TodayOverview
import com.callbackdev.passo.core.domain.today.TypicalDayCalculator
import com.callbackdev.passo.core.domain.ways.WayToday
import com.callbackdev.passo.core.domain.ways.Ways
import com.callbackdev.passo.core.model.Profile
import com.callbackdev.passo.core.model.Session
import com.callbackdev.passo.core.model.SessionEnd
import com.callbackdev.passo.core.model.SessionGoalKind
import com.callbackdev.passo.core.model.SessionIntensity
import com.callbackdev.passo.core.model.SessionMilestone
import com.callbackdev.passo.core.model.SessionState
import com.callbackdev.passo.core.model.SessionTotals
import com.callbackdev.passo.core.model.SessionVoice
import com.callbackdev.passo.core.model.UnitPreference
import com.callbackdev.passo.core.model.WayId
import com.callbackdev.passo.core.model.WayJourney
import com.callbackdev.passo.core.model.WayJourneyState
import com.callbackdev.passo.core.testing.assertAccessible
import com.callbackdev.passo.core.testing.walkPage
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate
import java.util.Locale

/** Today's states, drawn from a state rather than a database (PLANNING.md §11 Phase 3: UI tests). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h891dp-xxhdpi")
class TodayScreenTest {
    @get:Rule val compose = createComposeRule()

    private val date = LocalDate.of(2026, 9, 24)
    private val noon = 12 * 60.0 + 30

    /** A morning walk and scattered steps, on a phone with four weeks of Thursdays behind it. */
    private val morning = buildList {
        for (m in 0 until 35) add(DayMinute(7 * 60 + 40 + m, 112))
        for (h in 9..11) for (m in 0 until 60 step 7) add(DayMinute(h * 60 + m, 35))
        for (m in 0 until 12) add(DayMinute(12 * 60 + 10 + m, 96))
    }

    private val usual = TypicalDayCalculator.typical(
        listOf(
            listOf(DayMinute(8 * 60, 1_800), DayMinute(13 * 60, 1_500), DayMinute(18 * 60, 3_000)),
            listOf(DayMinute(8 * 60, 1_200), DayMinute(12 * 60, 1_700), DayMinute(19 * 60, 2_600)),
        ),
    )

    private fun state(
        minutes: List<DayMinute> = morning,
        status: TrackingStatus = TrackingStatus.COUNTING,
        typical: Boolean = true,
        goal: Int = 8_000,
        firstDay: Boolean = false,
    ) = TodayUiState(
        date = date,
        nowMinute = noon,
        overview = TodayOverview.of(
            minutes,
            Profile(heightMeters = 1.76, weightKg = 72.0),
            goal,
            noon,
            usual.takeIf {
                typical
            },
        ),
        status = status,
        units = UnitPreference.METRIC,
        walkingStepLength = 0.73,
        firstDay = firstDay,
        celebrate = false,
    )

    @Test
    fun `in season the year's card opens its pages, and closes for good`() {
        var opened: Int? = null
        var closed: Int? = null
        show(state().copy(yearCard = 2026), onOpenYear = { opened = it }, onCloseYear = { closed = it })

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.YEAR))
        compose.onNodeWithText("Your 2026 on foot").assertIsDisplayed()
        compose.assertAccessible()
        compose.onNodeWithText("Open").performClick()
        compose.onNodeWithText("Close").performClick()
        assertThat(opened).isEqualTo(2026)
        assertThat(closed).isEqualTo(2026)
    }

    private fun show(
        state: TodayUiState,
        dark: Boolean = false,
        onResume: () -> Unit = {},
        onAllow: () -> Unit = {},
        onOpenSessions: () -> Unit = {},
        onOpenGuide: () -> Unit = {},
        onOpenWay: (WayId, Long) -> Unit = { _, _ -> },
        sessionActions: SessionCardActions = SessionCardActions(),
        onOpenYear: (Int) -> Unit = {},
        onCloseYear: (Int) -> Unit = {},
        onOpenInsights: () -> Unit = {},
    ) {
        compose.setContent {
            PassoTheme(darkTheme = dark) {
                TodayScreen(
                    state = state,
                    askInSettings = false,
                    onOpenSettings = {},
                    onAllow = onAllow,
                    onResume = onResume,
                    onCelebrated = {},
                    onOpenSessions = onOpenSessions,
                    onOpenGuide = onOpenGuide,
                    onOpenWay = onOpenWay,
                    onOpenYear = onOpenYear,
                    onCloseYear = onCloseYear,
                    onOpenInsights = onOpenInsights,
                    sessionActions = { sessionActions },
                )
            }
        }
    }

    private val outing = Session(
        id = 4,
        planId = 1,
        name = null,
        goalKind = SessionGoalKind.TIME,
        goalValue = 20,
        intensity = SessionIntensity.BRISK,
        milestones = setOf(SessionMilestone.HALF),
        vibrate = true,
        localEpochDay = date.toEpochDay(),
        startedAtMillis = 0,
        totals = SessionTotals(
            steps = 1_240,
            movingMillis = 12 * 60_000,
            zoneMillis = 11 * 60_000,
            distanceMeters = 905.0,
            activeKcal = 33.0,
        ),
    )

    /**
     * The Camino Portugués begun 20 days ago, 4.2 km a day since (84 km, past Barcelos), and
     * [today] metres today: by default the day's own distance, as the ViewModel takes it, which
     * carries the reader past Ponte de Lima. [arrived] stands 1 km from Santiago since yesterday.
     */
    private fun way(today: Double = state().overview.metrics.distanceMeters, arrived: Boolean = false): WayToday {
        val start = date.toEpochDay() - 20
        val way = Ways.of(WayId.CAMINO_PORTUGUES)
        val before = if (arrived) {
            mapOf(start to (way.lengthMeters - 1_000).toDouble())
        } else {
            (start until date.toEpochDay()).associateWith { 4_200.0 }
        }
        val journey = WayJourney(7, WayId.CAMINO_PORTUGUES, start, 0, WayJourneyState.ACTIVE, null, 0)
        return WayToday.of(way, journey, before + (date.toEpochDay() to today), date.toEpochDay())
    }

    @Test
    fun `a way under way closes the page with what today did for it`() {
        var opened: Pair<WayId, Long>? = null
        show(state().copy(way = way()), onOpenWay = { id, journey -> opened = id to journey })

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.WAY))
        compose.onNodeWithText("Camino Portugués").assertIsDisplayed()
        compose.onNodeWithText("Today, 4.39\u00A0km further along").assertIsDisplayed()
        compose.onNodeWithText("Past Ponte de Lima", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Next stage:", substring = true).assertIsDisplayed()
        snapshot("today_way")
        compose.onNodeWithTag(TodayTags.WAY).performClick()
        assertThat(opened).isEqualTo(WayId.CAMINO_PORTUGUES to 7L)
    }

    @Test
    fun `in the dark the way's card reads as in the light`() {
        show(state().copy(way = way()), dark = true)

        // To the foot of the page: the card is the last item, the bar its last line.
        compose.onNodeWithTag(TodayTags.LIST).performScrollToKey("way")
        compose.onNodeWithTag(TodayTags.WAY_BAR, useUnmergedTree = true).assertIsDisplayed()
        snapshot("today_way_dark")
    }

    @Test
    fun `before the day's first steps the way's card says where the reader stands`() {
        show(state().copy(way = way(today = 0.0)))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.WAY))
        compose.onNodeWithText("further along", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Past Barcelos").assertIsDisplayed()
        compose.onNodeWithText("Next stage:", substring = true).assertIsDisplayed()
    }

    @Test
    fun `on the day of arrival the card says so, with today's last stretch`() {
        show(state().copy(way = way(today = 3_000.0, arrived = true)))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.WAY))
        compose.onNodeWithText("Arrived in Santiago de Compostela").assertIsDisplayed()
        compose.onNodeWithText("The last 1.00\u00A0km today").assertIsDisplayed()
        compose.onNodeWithText("Next stage:", substring = true).assertDoesNotExist()
        snapshot("today_way_arrived")
    }

    @Test
    fun `with no way under way there is no card`() {
        show(state())

        compose.onNodeWithTag(TodayTags.WAY).assertDoesNotExist()
    }

    @Test
    fun `counting, Today offers an outing`() {
        var opened = false
        show(state(), onOpenSessions = { opened = true })

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.START_OUTING))
        compose.onNodeWithText("Start an\u00A0outing").performClick()
        assertThat(opened).isTrue()
    }

    @Test
    fun `the reader can take the button away`() {
        show(state().copy(startOutingButton = false))

        compose.onNodeWithTag(TodayTags.START_OUTING).assertDoesNotExist()
    }

    @Test
    fun `an outing measured with GPS says so on Today, with its pace and the receiver's line`() {
        val asked = mutableListOf<GpsLineAction>()
        val measured = outing.copy(
            totals = outing.totals.copy(distanceMeters = 1_190.0, activeKcal = 44.0),
            gps = true,
            stepsMeters = 905.0,
            measuredShare = 0.97,
        )
        val live = LiveSessionState(
            measured,
            cadence = 108,
            canKeepGoing = false,
            alertsWhileScreenOff = true,
            measure = LiveMeasure(paceNow = 588.0, line = GpsLine.STOPPED),
        )
        show(state().copy(session = live), sessionActions = SessionCardActions(onGps = { asked += it }))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(SessionCardTags.GPS_ACTION))
        compose.onNodeWithTag(SessionCardTags.STATS)
            .assertContentDescriptionContains("Measured: 1.19 km · estimated: 44 kcal", substring = true)
        compose.onNodeWithTag(SessionCardTags.PACE)
            .assertContentDescriptionContains("Pace: 10 minutes 5 seconds a kilometre", substring = true)
        compose.onNodeWithText("GPS stopped. Your outing goes on from your steps.").assertIsDisplayed()
        compose.onNodeWithTag(SessionCardTags.GPS_ACTION).performClick()
        assertThat(asked).containsExactly(GpsLineAction.RESUME_GPS)
        snapshot("today_outing_gps")
    }

    @Test
    fun `without the button, an outing under way still has its card`() {
        val live = LiveSessionState(outing, cadence = 108, canKeepGoing = false, alertsWhileScreenOff = true)
        show(state().copy(startOutingButton = false, session = live))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(SessionCardTags.CARD))
    }

    @Test
    fun `an outing under way has its card, with pause and stop`() {
        var paused = false
        val live = LiveSessionState(outing, cadence = 108, canKeepGoing = false, alertsWhileScreenOff = true)
        show(state().copy(session = live), sessionActions = SessionCardActions(onPause = { paused = true }))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(SessionCardTags.CARD))
        compose.onNodeWithText("Past halfway: 8 min to go.").assertIsDisplayed()
        compose.onNodeWithText("Start an\u00A0outing").assertDoesNotExist()
        compose.onNodeWithTag(SessionCardTags.PAUSE).performClick()
        assertThat(paused).isTrue()
        snapshot("today_outing")
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 1.5f)
    fun `an outing begun while the page is open is brought into view`() {
        var current by mutableStateOf(state())
        compose.setContent {
            PassoTheme {
                TodayScreen(current, askInSettings = false, onOpenSettings = {
                }, onAllow = {}, onResume = {}, onCelebrated = {})
            }
        }
        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.METRICS))
        compose.onNodeWithTag(TodayTags.RING).assertIsNotDisplayed()

        // A launcher's shortcut: the outing starts, and Today is on screen, scrolled to its tiles.
        current = current.copy(
            session = LiveSessionState(outing, cadence = 108, canKeepGoing = false, alertsWhileScreenOff = true),
        )

        compose.onNodeWithTag(SessionCardTags.CARD).assertIsDisplayed()
        compose.onNodeWithTag(SessionCardTags.PAUSE).assertIsDisplayed()
    }

    @Test
    fun `a walk through a city carries its small map, and the place ahead`() {
        val walk = checkNotNull(
            SessionPlans.startWalk(
                Ways.of(WayId.MILAN_DUOMO_NAVIGLI),
                fromMeters = 3_216,
                voice = SessionVoice.HEADPHONES,
                nowMillis = 0,
                localEpochDay = date.toEpochDay(),
            ),
        ).copy(id = 5, totals = outing.totals.copy(distanceMeters = 200.0))
        val live = LiveSessionState(walk, cadence = 104, canKeepGoing = false, alertsWhileScreenOff = true)
        show(state().copy(session = live))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(SessionCardTags.CARD))
        compose.onNodeWithText("A walk in Milan").assertExists()
        // The place ahead is the card's headline, with how far it is under it.
        compose.onNode(hasTestTag(SessionCardTags.SENTENCE) and hasText("Sempione Park")).assertExists()
        compose.onNodeWithText("The next place, 230\u00A0m ahead", substring = true).assertExists()
        compose.onNodeWithTag(SessionCardTags.MAP).assertExists()
        snapshot("today_walk")
    }

    @Test
    fun `an outing's row in the day's list is a door, said as one`() {
        val done = outing.copy(
            id = 9,
            state = SessionState.FINISHED,
            end = SessionEnd.STOPPED,
            startedAtMillis = 1_000L * 60 * (9 * 60),
            endedAtMillis = 1_000L * 60 * (9 * 60 + 25),
        )
        val opened = mutableListOf<Long>()
        compose.setContent {
            PassoTheme {
                TodayScreen(
                    state = state().copy(outings = listOf(Outing.Planned(done, 9 * 60, 9 * 60 + 25))),
                    askInSettings = false,
                    onOpenSettings = {},
                    onAllow = {},
                    onResume = {},
                    onCelebrated = {},
                    onOpenOuting = { opened += it },
                )
            }
        }
        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.WALKS))
        val row = compose.onNode(hasContentDescription("Brisk walk from", substring = true))
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        assertThat(row.fetchSemanticsNode().config[SemanticsActions.OnClick].label).isEqualTo("See the outing")
        compose.assertAccessible()
        row.performClick()
        assertThat(opened).containsExactly(9L)
        snapshot("today_outing_row")
    }

    @Test
    fun `a city walk's small map is the door to the walk`() {
        val walk = checkNotNull(
            SessionPlans.startWalk(
                Ways.of(WayId.MILAN_DUOMO_NAVIGLI),
                fromMeters = 3_216,
                voice = SessionVoice.HEADPHONES,
                nowMillis = 0,
                localEpochDay = date.toEpochDay(),
            ),
        ).copy(id = 5, totals = outing.totals.copy(distanceMeters = 200.0))
        val live = LiveSessionState(walk, cadence = 104, canKeepGoing = false, alertsWhileScreenOff = true)
        var walks = 0
        var outings = 0
        show(
            state().copy(session = live),
            sessionActions = SessionCardActions(onOpen = { outings++ }, onOpenWalk = { walks++ }),
        )

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(SessionCardTags.MAP))
        val map = compose.onNodeWithTag(SessionCardTags.MAP)
        map.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        assertThat(map.fetchSemanticsNode().config[SemanticsActions.OnClick].label).isEqualTo("See the walk")
        // Still the walk's progress to TalkBack, as before it was a door.
        map.assertContentDescriptionContains("Next: Sempione Park", substring = true)
        map.performClick()
        assertThat(walks).isEqualTo(1)
        // «See the outing» still opens the outing.
        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasText("See the outing"))
        compose.onNodeWithText("See the outing").performClick()
        assertThat(outings).isEqualTo(1)
        compose.assertAccessible()
    }

    @Test
    fun `an outing that reached its goal can keep going, or be put away`() {
        var kept = false
        var closed = false
        val done = outing.copy(
            state = SessionState.FINISHED,
            end = SessionEnd.GOAL,
            startedAtMillis = 1_000L * 60 * (12 * 60),
            endedAtMillis = 1_000L * 60 * (12 * 60 + 22),
            reachedAtMillis = 1,
            totals = outing.totals.copy(movingMillis = 20 * 60_000, zoneMillis = 17 * 60_000, steps = 2_140),
        )
        val live = LiveSessionState(done, cadence = null, canKeepGoing = true, alertsWhileScreenOff = true)
        var opened = false
        show(
            state().copy(session = live),
            dark = true,
            sessionActions = SessionCardActions(
                onKeepGoing = { kept = true },
                onClose = { closed = true },
                onOpen = { opened = true },
            ),
        )

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(SessionCardTags.CARD))
        compose.onNodeWithText("Goal reached: 20 min.").assertIsDisplayed()
        compose.onNodeWithText("17 of 20 min at the pace you set").assertIsDisplayed()
        snapshot("today_outing_done_dark")
        compose.onNodeWithTag(SessionCardTags.KEEP_GOING).performClick()
        compose.onNodeWithTag(SessionCardTags.CLOSE).performClick()
        // «See the outing»: its own page.
        compose.onNodeWithText("See the outing").performClick()
        assertThat(kept).isTrue()
        assertThat(closed).isTrue()
        assertThat(opened).isTrue()
    }

    private fun us(value: Int) = String.format(Locale.US, "%,d", value)

    @Test
    fun `the ring says the count, the goal and the usual pace`() {
        val state = state()
        show(state)

        compose.onNode(
            hasContentDescription("${us(state.overview.steps)} steps of 8,000", substring = true),
        ).assertIsDisplayed()
        compose.onNode(hasContentDescription("A usual day is at", substring = true)).assertExists()
        // The estimates have their own row under the sentence: the ring does not read them again.
        compose.onNode(hasContentDescription("Estimated so far", substring = true)).assertDoesNotExist()
        snapshot("today_light")
    }

    @Test
    fun `the headline compares with a usual day and says what is left`() {
        val state = state()
        show(state)

        compose.onNodeWithText("steps ahead of your usual pace", substring = true).assertIsDisplayed()
        compose.onNodeWithText(toGo(state), substring = true).assertIsDisplayed()
    }

    @Test
    fun `without a usual day the headline is what is left`() {
        val state = state(typical = false)
        show(state)

        compose.onNodeWithText(toGo(state), substring = true).assertIsDisplayed()
        compose.onNodeWithText("ahead of your usual pace", substring = true).assertDoesNotExist()
    }

    @Test
    fun `a met goal says when`() {
        show(state(goal = 5_000))

        compose.onNodeWithText("Goal reached at", substring = true).assertIsDisplayed()
        compose.onNode(hasContentDescription("Goal reached.", substring = true)).assertIsDisplayed()
    }

    @Test
    fun `a met goal in the dark`() {
        show(state(goal = 5_000), dark = true)

        compose.onNode(hasContentDescription("Goal reached.", substring = true)).assertIsDisplayed()
        snapshot("today_goal_dark")
    }

    @Test
    fun `a missing permission is stated, with the way back`() {
        var asked = false
        show(state(status = TrackingStatus.PERMISSION_NEEDED), onAllow = { asked = true })

        compose.onNodeWithText("Passo is not counting").assertIsDisplayed()
        compose.onNodeWithText("Allow").performClick()
        assertThat(asked).isTrue()
    }

    @Test
    fun `a pause is stated, with resume`() {
        var resumed = false
        show(state(status = TrackingStatus.PAUSED), onResume = { resumed = true })

        compose.onNodeWithText("Counting is paused").assertIsDisplayed()
        compose.onNodeWithText("Resume").performClick()
        assertThat(resumed).isTrue()
    }

    @Test
    fun `the first day explains why it starts from zero, and offers the guide`() {
        var guide = false
        show(state(firstDay = true), onOpenGuide = { guide = true })

        compose.onNodeWithText("Counting starts today").assertExists()
        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasText("How Passo works"))
        compose.onNodeWithText("How Passo works").performClick()
        assertThat(guide).isTrue()
    }

    @Test
    fun `an empty day has no cadence tile and says so`() {
        show(state(minutes = emptyList(), typical = false))

        compose.onNodeWithText("No steps yet today", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(
            TodayTags.LIST,
        ).performScrollToNode(hasContentDescription("Brisk minutes", substring = true))
        compose.onNode(hasContentDescription("Average cadence", substring = true)).assertDoesNotExist()
        snapshot("today_empty")
    }

    @Test
    fun `the day's three amounts stand in one row under the sentence, above the chart`() {
        show(state())

        val headline = compose.onNodeWithTag(TodayTags.HEADLINE).getBoundsInRoot()
        val distance = compose.onNode(hasContentDescription("Distance:", substring = true)).getBoundsInRoot()
        val calories = compose.onNode(hasContentDescription("Active calories:", substring = true)).getBoundsInRoot()
        val active = compose.onNode(hasContentDescription("Active minutes:", substring = true)).getBoundsInRoot()
        assertThat(distance.top).isGreaterThan(headline.bottom)
        assertThat(calories.top).isEqualTo(distance.top)
        assertThat(active.top).isEqualTo(distance.top)
        assertThat(active.left).isGreaterThan(calories.left)
        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.TREND))
        assertThat(compose.onNodeWithTag(TodayTags.TREND).getBoundsInRoot().top).isGreaterThan(distance.bottom)
    }

    @Test
    fun `the metrics say what they mean`() {
        show(state())

        // Each of the three amounts reads its own meaning, which the short line under them leaves to the guide.
        compose.onNode(hasContentDescription("Estimate, with a step of 73 cm", substring = true)).assertExists()
        compose.onNode(hasContentDescription("Minutes with 40 steps or more", substring = true)).assertExists()
        compose.onNodeWithTag(
            TodayTags.LIST,
        ).performScrollToNode(hasContentDescription("Average cadence", substring = true))
        compose.onNode(
            hasContentDescription("Today’s share of the WHO’s 150 a week: done", substring = true),
        ).assertExists()
        snapshot("today_metrics")
    }

    @Test
    fun `a streak of days at the goal stands beside the date`() {
        show(state().copy(streakDays = 12))

        compose.onNodeWithTag(TodayTags.STREAK).assertIsDisplayed()
        compose.onNode(hasContentDescription("12 days in a row at the goal")).assertIsDisplayed()
    }

    @Test
    fun `the streak opens Insights`() {
        var opened = false
        show(state().copy(streakDays = 12), onOpenInsights = { opened = true })

        compose.onNodeWithTag(TodayTags.STREAK).assertHasClickAction().performClick()
        assertThat(opened).isTrue()
    }

    @Test
    fun `the date and the gear stay while the page scrolls under them`() {
        show(state().copy(streakDays = 12, way = way()))
        val gear = compose.onNode(hasContentDescription("Settings")).getBoundsInRoot()

        compose.onNodeWithTag(TodayTags.LIST).performScrollToKey("way")
        compose.onNodeWithTag(TodayTags.RING).assertDoesNotExist()
        compose.onNodeWithText("Thursday, September 24").assertIsDisplayed()
        assertThat(compose.onNode(hasContentDescription("Settings")).getBoundsInRoot()).isEqualTo(gear)
        assertThat(compose.onNodeWithTag(TodayTags.LIST).getBoundsInRoot().top).isAtLeast(gear.bottom)
    }

    @Test
    fun `behind a usual day, what is left comes first and the comparison under it`() {
        val behind = state(minutes = listOf(DayMinute(8 * 60, 900)), goal = 5_000)
        show(behind)

        val left = compose.onNodeWithText(toGo(behind), substring = true, useUnmergedTree = true).getBoundsInRoot()
        val usual = compose.onNodeWithText("behind your usual pace", substring = true, useUnmergedTree = true)
        assertThat(usual.getBoundsInRoot().top).isAtLeast(left.bottom)
    }

    @Test
    fun `before anyone's first steps the chart reads no usual zero`() {
        val none = state(minutes = emptyList())
        show(none.copy(overview = none.overview.copy(usualNow = 0)))

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.TREND))
        compose.onNodeWithText("usual 0", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Usual: the Thursdays of the last 4 weeks.").assertExists()
    }

    @Test
    fun `one day at the goal is not a streak yet`() {
        show(state().copy(streakDays = 1))

        compose.onNodeWithTag(TodayTags.STREAK).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, the whole day still reads`() {
        show(state(firstDay = true).copy(way = way(), streakDays = 12))

        compose.onNodeWithTag(TodayTags.HEADLINE).assertIsDisplayed()
        compose.walkPage(hasTestTag(TodayTags.LIST), "today_large_text")
    }

    @Test
    @Config(qualifiers = "it-rIT-w384dp-h832dp-xxhdpi")
    fun `on a tall phone the day's chart begins on the first screen, under two sentences of two lines`() {
        // Behind a usual day with the goal far: in Italian, both sentences take two lines.
        show(state(minutes = List(30) { DayMinute(8 * 60 + it, 29) }))

        compose.onNodeWithText("indietro rispetto al solito", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Ne mancano", substring = true).assertIsDisplayed()
        // The owner's phone at its default display size: a 38dp status bar and a 95dp bottom bar,
        // neither drawn here, so the first screen ends 133dp above the window's bottom. The day's
        // three amounts stand under the sentence, and the chart begins under them: its readout and
        // the top of its plot, where the goal's line runs, are on the first screen, the rest one
        // short scroll away (owner, 10 Nov 2026, the Today review; the chart was whole until then).
        val firstScreenEnd = 832.dp - 38.dp - 95.dp
        val stats = compose.onNodeWithTag(TodayTags.STATS).getBoundsInRoot()
        val chart = compose.onNodeWithTag(TodayTags.CHART).getBoundsInRoot()
        assertThat(stats.bottom).isAtMost(firstScreenEnd)
        assertThat(chart.top + 64.dp).isAtMost(firstScreenEnd)
        snapshot("today_first_screen")
    }

    @Test
    fun `on a phone the cards keep the screen margin`() {
        show(state())

        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.METRICS))
        compose.onNodeWithTag(TodayTags.METRICS).assertLeftPositionInRootIsEqualTo(16.dp).assertWidthIsEqualTo(379.dp)
    }

    @Test
    @Config(qualifiers = "en-rUS-w841dp-h701dp-xhdpi")
    fun `on an open foldable the day is a column in the middle`() {
        show(state().copy(way = way()))

        // (841 - 640) / 2 on each side, then the cards' own 16dp margin.
        compose.onNodeWithTag(TodayTags.LIST).performScrollToNode(hasTestTag(TodayTags.METRICS))
        compose.onNodeWithTag(TodayTags.METRICS)
            .assertLeftPositionInRootIsEqualTo(116.5.dp)
            .assertWidthIsEqualTo(608.dp)
        compose.onNodeWithTag(TodayTags.LIST).performScrollToIndex(0)
        compose.walkPage(hasTestTag(TodayTags.LIST), "today_foldable")
    }

    /**
     * Writes what the screen looks like to `build/screenshots`, for a person to look at: not an
     * assertion, and skipped where the graphics runtime cannot draw.
     */
    private fun toGo(state: TodayUiState): String {
        val left = state.overview.remaining
        return "${us(left)} steps to go: about\u00A0${TodayOverview.minutesToWalk(left)}\u00A0minutes of brisk walking"
    }

    private fun snapshot(name: String) {
        compose.waitForIdle()
        compose.assertAccessible()
        runCatching {
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            val dir = File("build/screenshots").apply { mkdirs() }
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
