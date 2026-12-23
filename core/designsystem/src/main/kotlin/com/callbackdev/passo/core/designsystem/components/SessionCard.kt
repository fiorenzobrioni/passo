package com.callbackdev.passo.core.designsystem.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.passo.core.designsystem.R
import com.callbackdev.passo.core.designsystem.format.annotated
import com.callbackdev.passo.core.designsystem.format.capQuestion
import com.callbackdev.passo.core.designsystem.format.clockTime
import com.callbackdev.passo.core.designsystem.format.dayShareText
import com.callbackdev.passo.core.designsystem.format.gpsLineAction
import com.callbackdev.passo.core.designsystem.format.gpsLineText
import com.callbackdev.passo.core.designsystem.format.minuteStripSpoken
import com.callbackdev.passo.core.designsystem.format.movingMinutes
import com.callbackdev.passo.core.designsystem.format.sessionAmount
import com.callbackdev.passo.core.designsystem.format.sessionCadence
import com.callbackdev.passo.core.designsystem.format.sessionDistanceLabel
import com.callbackdev.passo.core.designsystem.format.sessionEstimates
import com.callbackdev.passo.core.designsystem.format.sessionHeadline
import com.callbackdev.passo.core.designsystem.format.sessionName
import com.callbackdev.passo.core.designsystem.format.sessionPace
import com.callbackdev.passo.core.designsystem.format.sessionPaceSpoken
import com.callbackdev.passo.core.designsystem.format.sessionPaceWord
import com.callbackdev.passo.core.designsystem.format.sessionPlaceAhead
import com.callbackdev.passo.core.designsystem.format.sessionProgress
import com.callbackdev.passo.core.designsystem.format.sessionStanding
import com.callbackdev.passo.core.designsystem.format.sessionSteps
import com.callbackdev.passo.core.designsystem.format.sessionZone
import com.callbackdev.passo.core.designsystem.format.stillRouteSpoken
import com.callbackdev.passo.core.designsystem.format.text
import com.callbackdev.passo.core.designsystem.format.unbrokenText
import com.callbackdev.passo.core.designsystem.format.unitOf
import com.callbackdev.passo.core.designsystem.format.walkNextIn
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.GroupShape
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.designsystem.theme.reducedMotion
import com.callbackdev.passo.core.designsystem.ways.placeNameRes
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.domain.routes.GpsLine
import com.callbackdev.passo.core.domain.routes.GpsLineAction
import com.callbackdev.passo.core.domain.routes.LiveMeasure
import com.callbackdev.passo.core.domain.routes.capQuestionMinutes
import com.callbackdev.passo.core.domain.sessions.IntervalSchedule
import com.callbackdev.passo.core.domain.sessions.OutingShape
import com.callbackdev.passo.core.domain.sessions.cadence
import com.callbackdev.passo.core.domain.sessions.cadenceFloor
import com.callbackdev.passo.core.domain.sessions.fraction
import com.callbackdev.passo.core.domain.sessions.goal
import com.callbackdev.passo.core.domain.sessions.intervalAt
import com.callbackdev.passo.core.domain.sessions.pastGoal
import com.callbackdev.passo.core.domain.sessions.pausedMillis
import com.callbackdev.passo.core.domain.sessions.progress
import com.callbackdev.passo.core.domain.ways.WalkPlaces
import com.callbackdev.passo.core.domain.ways.Ways
import com.callbackdev.passo.core.model.IntervalSets
import com.callbackdev.passo.core.model.Session
import com.callbackdev.passo.core.model.SessionEnd
import com.callbackdev.passo.core.model.SessionGoalKind
import com.callbackdev.passo.core.model.SessionIntensity
import com.callbackdev.passo.core.model.SessionState
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId

/**
 * What an outing's card can ask for.
 *
 * @property onGps the way out a line about the satellites offers (docs/adr/0016-location.md):
 *   «Resume GPS», the system's switch for location, the request for the permission.
 * @property onOpen «See the outing»: its own page (Phase 16), on a finished card and, since
 *   Phase 21, on one under way or paused, whose page follows it. Null where the card is already
 *   on a page of its own, or there is none to open.
 * @property onOpenWalk a touch on a city walk's small map: the walk's own page, its places and
 *   its stamps (Phase 23). Null where the walk's page is the one the card is on.
 */
class SessionCardActions(
    val onPause: () -> Unit = {},
    val onResume: () -> Unit = {},
    val onStop: () -> Unit = {},
    val onKeepGoing: () -> Unit = {},
    val onClose: () -> Unit = {},
    val onGps: (GpsLineAction) -> Unit = {},
    val onOpen: (() -> Unit)? = null,
    val onOpenWalk: (() -> Unit)? = null,
)

/**
 * An outing on Today (PLANNING.md §11 Phase 10): under way, paused, or just over. In order:
 * what it is and how it stands, one sentence as its headline, the shape of it (a bar with the
 * reader's milestones marked, how far it is and where it ends at its two ends), then the numbers
 * each over what it is, then the buttons.
 *
 * - Under way: the pace now against the outing's own, the steps, the estimates; Stop and Pause.
 * - Paused: the numbers standing still; Stop and Resume.
 * - Over: when it was and for how long, what it came to, the time at its pace; Close, and "Keep
 *   going" for a while after a goal ([canKeepGoing]), "Resume" after an end by a long stillness.
 *
 * On a city walk (Phase 11) the bar is the walk's small map, the reader's point on it: drawn
 * only while the card is on screen, like every chart here, and a door to the walk's page (Phase
 * 23). An open outing (Phase 21) has no goal
 * and no bar: in its place the shape of the walk (step 21.3), its route so far with GPS and its
 * minutes without; under it, since when it has been under way and its time in motion, then its
 * share of the day's goal. A goal outing taken on past its goal shows its shape too, where the bar
 * would stand full and still: past its goal it is open in all but its name.
 *
 * While it counts the card is a door to the outing's own page («See the outing»), which follows it
 * with its route growing, and carries its buttons too.
 *
 * An outing measured with GPS (Phase 15, docs/adr/0016-location.md) says which of its numbers is
 * a measure: «measured» under the distance where at least nine tenths of it came from fixes, the
 * share its steps gave under that; its pace by the kilometre or the mile, and the pace now, in a
 * line under the numbers. What the receiver is doing has one line, and one only ([GpsLine]),
 * with its way out where it has one. Before the longest an outing stays open the card asks what
 * the notification asks, «Still walking?», with «Keep going».
 *
 * @param cadence the last half minute's pace, for an outing under way.
 * @param showMap false where the walk's own map is already on the page.
 * @param measure what an outing with GPS shows beyond its stored numbers, and the line about
 *   the satellites; empty for any other outing.
 * @param shape its route so far, its minutes and its day's goal, read only while the card is on
 *   screen; null until read, and where the card shows no shape.
 */
@Composable
fun SessionCard(
    session: Session,
    cadence: Int?,
    canKeepGoing: Boolean,
    format: MeasureFormatter,
    actions: SessionCardActions,
    modifier: Modifier = Modifier,
    showMap: Boolean = true,
    measure: LiveMeasure = LiveMeasure(),
    shape: OutingShape? = null,
) {
    val res = LocalResources.current
    val reached = session.reached
    val finished = session.state == SessionState.FINISHED
    val accent = if (reached) PassoTheme.colors.goal else MaterialTheme.colorScheme.primary
    val container = if (reached) PassoTheme.colors.goalContainer else MaterialTheme.colorScheme.primaryContainer
    val mark = if (reached) PassoTheme.colors.goal else MaterialTheme.colorScheme.onPrimaryContainer
    val name = res.sessionName(session)
    val now by cardClock(session)
    val sentence = res.sessionHeadline(session, format, now)
    val interval = session.intervalAt(now)
    val state = when (session.state) {
        SessionState.ACTIVE -> stringResource(R.string.session_card_under_way)
        SessionState.PAUSED -> stringResource(R.string.session_card_paused)
        SessionState.FINISHED -> finishedWhen(session)
    }
    // A slow interval has no pace to keep: its cadence is said in words.
    val pace = if (interval?.fast == false) SessionIntensity.FREE else session.intensity
    // Under way, how the pace stands is said beside the state, in a word: the number is below.
    val paceWord = if (session.state == SessionState.ACTIVE) res.sessionPaceWord(cadence, pace) else null
    val stateLabel = paceWord?.let { stringResource(R.string.session_card_state_pace, state, it) } ?: state
    // An outing that starts or pauses is said once by TalkBack, wherever its card appears: a pane
    // title is announced when it comes and when it changes. Not a finished one, which would be
    // said again each time Today opens; and not the pace's word, which changes as it is walked.
    val pane = if (finished) null else stringResource(R.string.session_card_pane, name, state)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = GroupShape,
        modifier = modifier
            .fillMaxWidth()
            .then(if (pane != null) Modifier.semantics { paneTitle = pane } else Modifier)
            .testTag(SessionCardTags.CARD),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                // The same mark, at the same size, as an outing's card on the Outings page: the
                // names under one another start on one line.
                Surface(color = container, shape = CircleShape, modifier = Modifier.size(SessionMarkSize)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = sessionIcon(session.intensity, session.goalKind),
                            contentDescription = null,
                            tint = mark,
                            modifier = Modifier.size(SessionMarkIconSize),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics {
                            heading()
                        },
                    )
                    Text(
                        text = stateLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = accent,
                    )
                }
            }
            // The sentence is the card's headline: on a city walk, the place walked towards, with
            // how far it is under it.
            val ahead = sessionPlaceAhead(session, now)
            if (ahead != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.testTag(SessionCardTags.SENTENCE).semantics(mergeDescendants = true) { },
                ) {
                    PlaceText(
                        stringResource(placeNameRes(ahead.stop.key)),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        res.walkNextIn(ahead, format),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    sentence,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.testTag(SessionCardTags.SENTENCE),
                )
            }
            val share = shape?.let { res.dayShareText(session, it, format) }
            when {
                // No goal, so no bar to fill: the walk's shape, then how long it has been walked and
                // since when (over, the state's line above says when it was, and this would say it
                // twice), then its share of the day.
                session.open -> {
                    shape?.takeIf { it.drawn(session) }?.let { OutingShapeView(session, it, format, actions.onOpen) }
                    if (!finished || share != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!finished) OpenRow(session, now, format)
                            if (share != null) DayShareLine(share, shape.dayShare(session.totals.steps) ?: 0.0)
                        }
                    }
                }

                session.pastGoal && shape?.drawn(session) == true ->
                    OutingShapeView(session, shape, format, actions.onOpen)

                else -> GoalTrack(session, sentence, format, showMap, now, accent, actions.onOpenWalk)
            }
            if (finished && session.intervals != null) IntervalBars(session, accent)
            SessionStats(session, cadence, pace, format, measure.openMeters)
            // The pace by the kilometre, where the distance is a measure, and the pace now.
            res.sessionPace(session, measure.paceNow, format)?.let { paceLine ->
                val spoken = res.sessionPaceSpoken(session, measure.paceNow, format) ?: paceLine
                Text(
                    text = paceLine,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .testTag(SessionCardTags.PACE)
                        .clearAndSetSemantics { contentDescription = spoken },
                )
            }
            if (session.state != SessionState.ACTIVE) {
                res.sessionZone(session, format)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            SessionNotices(session, measure.line, now, actions)
            when {
                // Three buttons at the most, which go on two lines where one is too short for
                // them (a large text, a narrow phone).
                finished -> FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TextButton(onClick = actions.onClose, modifier = Modifier.testTag(SessionCardTags.CLOSE)) {
                        Text(stringResource(R.string.session_card_close))
                    }
                    actions.onOpen?.let { open ->
                        TextButton(onClick = open, modifier = Modifier.testTag(SessionCardTags.OPEN)) {
                            Text(stringResource(R.string.session_card_open))
                        }
                    }
                    if (canKeepGoing) {
                        FilledTonalButton(
                            onClick = actions.onKeepGoing,
                            modifier = Modifier.testTag(SessionCardTags.KEEP_GOING),
                        ) {
                            ButtonIcon(PassoIcons.Play)
                            Text(
                                stringResource(
                                    if (session.end == SessionEnd.IDLE) {
                                        R.string.session_card_resume
                                    } else {
                                        R.string.session_card_keep_going
                                    },
                                ),
                            )
                        }
                    }
                }

                // Under way: its own page, then the two buttons touched while walking.
                else -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    actions.onOpen?.let { open -> SeeTheOuting(open, Modifier.align(Alignment.End)) }
                    SessionLiveButtons(session, actions)
                }
            }
        }
    }
}

/**
 * What an outing under way asks of the reader, one line each and only when there is one: what the
 * receiver of an outing with GPS is doing, with its way out where it has one ([GpsLine]), and
 * «Still walking?» before its cap, with «Keep going». On its card and on its own page alike
 * (Phase 21): a reader who opened the page never has to go back to answer.
 */
@Composable
fun SessionNotices(session: Session, line: GpsLine?, nowMillis: Long, actions: SessionCardActions) {
    val res = LocalResources.current
    line?.let { GpsNotice(it, onAction = actions.onGps) }
    session.capQuestionMinutes(nowMillis)?.let { minutes ->
        CardNotice(
            icon = PassoIcons.Clock,
            text = res.capQuestion(minutes),
            action = stringResource(R.string.session_card_keep_going),
            onAction = actions.onKeepGoing,
            modifier = Modifier.testTag(SessionCardTags.CAP_QUESTION),
            actionTag = SessionCardTags.CAP_KEEP_GOING,
        )
    }
}

/**
 * Stop, and Pause or Resume, for an outing under way: the two buttons share the width and stand a
 * little taller, since they are touched while walking. On its card and on its own page alike
 * (Phase 21).
 */
@Composable
fun SessionLiveButtons(session: Session, actions: SessionCardActions, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        val live = Modifier.weight(1f).heightIn(min = LIVE_BUTTON_HEIGHT)
        OutlinedButton(
            onClick = actions.onStop,
            contentPadding = LIVE_BUTTON_PADDING,
            modifier = live.testTag(SessionCardTags.STOP),
        ) {
            ButtonIcon(PassoIcons.Stop)
            SegmentLabel(stringResource(R.string.session_card_stop))
        }
        if (session.state == SessionState.PAUSED) {
            FilledTonalButton(
                onClick = actions.onResume,
                contentPadding = LIVE_BUTTON_PADDING,
                modifier = live.testTag(SessionCardTags.RESUME),
            ) {
                ButtonIcon(PassoIcons.Play)
                SegmentLabel(stringResource(R.string.session_card_resume))
            }
        } else {
            FilledTonalButton(
                onClick = actions.onPause,
                contentPadding = LIVE_BUTTON_PADDING,
                modifier = live.testTag(SessionCardTags.PAUSE),
            ) {
                ButtonIcon(PassoIcons.Pause)
                SegmentLabel(stringResource(R.string.session_card_pause))
            }
        }
    }
}

/**
 * A goal outing's way to its goal: a city walk's small map, an interval outing's blocks, or the
 * bar with the reader's milestones, with where it stands and where it ends at its two ends. One
 * node for TalkBack, the progress and the sentence; the walk's map, with [onOpenWalk], is also
 * the door to the walk's page.
 */
@Composable
private fun GoalTrack(
    session: Session,
    sentence: String,
    format: MeasureFormatter,
    showMap: Boolean,
    now: Long,
    accent: Color,
    onOpenWalk: (() -> Unit)?,
) {
    val res = LocalResources.current
    val progressText = res.sessionProgress(session, format)
    val walk = session.walk?.let(Ways::of)
    val along = WalkPlaces.along(session)
    val walkDoor = onOpenWalk?.takeIf { walk != null && along != null && showMap }
    val openWalk = stringResource(R.string.session_card_open_walk)
    val described = Modifier.clearAndSetSemantics {
        contentDescription = res.getString(R.string.session_card_progress_description, progressText, sentence)
        progressBarRangeInfo = ProgressBarRangeInfo(session.progress().toFloat().coerceIn(0f, 1f), 0f..1f)
        if (walkDoor != null) {
            role = Role.Button
            onClick(label = openWalk) {
                walkDoor()
                true
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (walk != null && along != null && showMap) {
            val shape = MaterialTheme.shapes.large
            WayMapView(
                way = walk,
                walkedMeters = along,
                reached = walk.stops.count { it.distanceMeters <= along },
                contentDescription = "",
                detailed = false,
                // Wider than the walk's own frame: a card on Today, not a page.
                ratio = CARD_MAP_RATIO,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(SessionCardTags.MAP)
                    .then(described)
                    // The ripple in the map's own corners.
                    .then(if (walkDoor != null) Modifier.clip(shape).clickable(onClick = walkDoor) else Modifier),
            )
        } else if (session.intervals != null) {
            IntervalTrack(session = session, color = accent, nowMillis = now, modifier = described)
        } else {
            SessionTrack(session = session, color = accent, modifier = described)
        }
        // Where it stands and where it ends, at the two ends of its bar: said by the bar
        // itself to TalkBack, so here they are for the eye only.
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
        ) {
            val ends = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
            Text(
                text = res.sessionStanding(session, format),
                style = ends,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = res.sessionAmount(session.goal(), format),
                style = ends,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
            )
        }
    }
}

/**
 * The time an outing's card is read at, as it passes while the card is on screen: by the second
 * for an interval outing under way, which counts down its interval; by the minute for any other
 * not yet over, whose pause or whose last minutes before the cap are told in minutes with no step
 * to bring them. A ticker of the screen's own, which stops with it (PLANNING.md §9.4).
 */
@Composable
fun cardClock(session: Session): State<Long> {
    val tick = when {
        session.state == SessionState.FINISHED -> null
        session.intervals != null && session.state == SessionState.ACTIVE -> COUNTDOWN_TICK_MILLIS
        else -> MILLIS_PER_MINUTE
    }
    return produceState(System.currentTimeMillis(), tick, session) {
        value = System.currentTimeMillis()
        while (tick != null) {
            delay(tick - System.currentTimeMillis() % tick)
            value = System.currentTimeMillis()
        }
    }
}

/**
 * An open outing's line under its sentence, in place of a goal's bar (Phase 21): since when it has
 * been under way and its time in motion, «Since 10:12 · 41 min in motion», with the time paused
 * when there was some. The sentence above says the time in words; this line, the clock's.
 */
@Composable
private fun OpenRow(session: Session, nowMillis: Long, format: MeasureFormatter) {
    val res = LocalResources.current
    val since = clockTime(minuteOfDay(session.startedAtMillis))
    val moving = format.minutes(session.movingMinutes()).text()
    val paused = session.pausedMillis(nowMillis)
    val text = if (paused >= MILLIS_PER_MINUTE) {
        val pausedText = format.minutes((paused / MILLIS_PER_MINUTE).toInt()).text()
        res.getString(R.string.session_open_row_paused, since, moving, pausedText)
    } else {
        res.getString(R.string.session_open_row, since, moving)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.testTag(SessionCardTags.OPEN_ROW),
    )
}

/** There is a shape to draw: a route with a line, for an outing with GPS, or minutes to draw. */
private fun OutingShape.drawn(session: Session): Boolean = (route != null && session.gps) || minutes != null

/**
 * The shape of a walk on its card (Phase 21.3), in the bar's place: with GPS its route so far,
 * still, which opens the outing's page at a touch; without, its minutes. The minutes stand in
 * while an outing with GPS has no line yet (no fix, or a single one), and the route takes their
 * place as it comes, with a fade (under reduced motion too: a fade is the motion that stays).
 */
@Composable
private fun OutingShapeView(session: Session, shape: OutingShape, format: MeasureFormatter, onOpen: (() -> Unit)?) {
    val res = LocalResources.current
    val route = shape.route?.takeIf { session.gps }
    val minutes = shape.minutes
    val openLabel = stringResource(R.string.session_card_open)
    Crossfade(
        targetState = route != null,
        animationSpec = tween(SHAPE_FADE_MILLIS),
        // The route is taller than the strip: the card grows to it, unless motion is reduced.
        modifier = if (reducedMotion()) Modifier else Modifier.animateContentSize(),
        label = "shape",
    ) { routed ->
        if (routed && route != null) {
            StillRouteView(
                shape = route,
                contentDescription = res.stillRouteSpoken(session, format),
                ratio = CARD_MAP_RATIO,
                onClick = onOpen,
                clickLabel = openLabel,
                modifier = Modifier.fillMaxWidth(),
            )
        } else if (minutes != null) {
            MinuteStrip(minutes = minutes, description = res.minuteStripSpoken(session, minutes))
        }
    }
}

/**
 * The walk's share of its day's goal (Phase 21.3), «34% of today's goal», after a small ring of
 * the day's goal in its colour, as Today's ring is: the walk's part of it, never more than whole.
 * On an outing's card and on its page.
 */
@Composable
fun DayShareLine(text: String, share: Double, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val goal = PassoTheme.colors.goal
    val sweep = (share.coerceIn(0.0, 1.0) * FULL_TURN).toFloat()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.testTag(SessionCardTags.SHARE).semantics(mergeDescendants = true) { },
    ) {
        Canvas(Modifier.size(SHARE_RING)) {
            val width = SHARE_RING_WIDTH.toPx()
            val corner = Offset(width / 2, width / 2)
            val arc = Size(size.width - width, size.height - width)
            drawArc(track, 0f, FULL_TURN.toFloat(), false, corner, arc, style = Stroke(width))
            drawArc(goal, -QUARTER_TURN, sweep, false, corner, arc, style = Stroke(width, cap = StrokeCap.Round))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val SHARE_RING = 14.dp
private val SHARE_RING_WIDTH = 2.5.dp
private const val FULL_TURN = 360.0
private const val QUARTER_TURN = 90f
private const val SHAPE_FADE_MILLIS = 400

/**
 * «See the outing», on a card that counts (Phase 21): its own page, which follows it, with the
 * route growing on a walk with GPS. Above the two buttons a reader touches while walking, at the
 * card's end, as a way on: a door, with the chevron every door on these pages wears.
 */
@Composable
private fun SeeTheOuting(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onOpen,
        modifier = modifier.heightIn(min = LIVE_BUTTON_HEIGHT).testTag(SessionCardTags.OPEN),
    ) {
        Text(stringResource(R.string.session_card_open))
        androidx.compose.foundation.layout.Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Icon(PassoIcons.ChevronRight, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    }
}

/** The mark of an outing's card, here and on the Outings page: one size, so their names line up. */
val SessionMarkSize = 40.dp
val SessionMarkIconSize = 22.dp

private val LIVE_BUTTON_HEIGHT = 48.dp
private val LIVE_BUTTON_PADDING = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

/** A third of the card narrower than this, at the reader's text size, and the numbers go back to lines. */
private val STAT_MIN_WIDTH = 80.dp

/**
 * An outing's numbers, each over what it is: under way the pace now, the steps and the distance
 * (with the calories beside the word that says both are estimates); paused or over, the steps
 * and the two estimates. Three columns between two hairlines, each centred on its own, as
 * Today's three amounts are ([StatStrip]); the figures tabular, so a number that changes does
 * not move its neighbours.
 *
 * One node for TalkBack, read as the two sentences the card always said. Where a third of the
 * card is too narrow for a number at the reader's text size, those sentences are what is shown.
 */
@Composable
private fun SessionStats(
    session: Session,
    cadence: Int?,
    pace: SessionIntensity,
    format: MeasureFormatter,
    openMeters: Double,
) {
    val res = LocalResources.current
    val active = session.state == SessionState.ACTIVE
    val lines = listOf(
        if (active) {
            listOf(res.sessionCadence(cadence, pace, format), res.sessionSteps(session, format)).joinToString(" · ")
        } else {
            res.sessionSteps(session, format)
        },
        res.sessionEstimates(session, format, openMeters),
    )
    val spoken = lines.joinToString(". ")
    val unit = SpanStyle(fontSize = MaterialTheme.typography.bodyMedium.fontSize)
    val steps = StripStat(
        AnnotatedString(format.steps(session.totals.steps)),
        pluralStringResource(R.plurals.session_stat_steps, session.totals.steps),
    )
    // With the stretch whose fixes are not in yet: shown, as the steps estimate it.
    val distance = format.distance(session.totals.distanceMeters + openMeters).annotated(unit)
    val energy = format.energy(session.totals.activeKcal)
    val estimate = stringResource(R.string.session_stat_estimate)
    // What the distance is, under it: an estimate, measured, or how much of it the steps gave.
    val stats = if (active) {
        val now = format.cadence(cadence ?: 0)
        listOf(
            StripStat(AnnotatedString(if (cadence == null) NO_VALUE else now.number), res.unitOf(now)),
            steps,
            // A little wider than the other two: its label carries the calories as well.
            StripStat(
                distance,
                res.sessionDistanceLabel(session, format, energy.unbrokenText()),
                weight = WIDE_STAT,
            ),
        )
    } else {
        listOf(
            steps,
            StripStat(distance, res.sessionDistanceLabel(session, format)),
            StripStat(energy.annotated(unit), estimate),
        )
    }
    StatStrip(
        stats = stats,
        minShare = STAT_MIN_WIDTH,
        // A step under the card's headline: the reading's style is a page's.
        valueStyle = PassoTheme.type.readingValue.copy(
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Normal,
        ),
        modifier = Modifier
            .testTag(SessionCardTags.STATS)
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            lines.forEach {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private const val WIDE_STAT = 1.3f

/** A pace not measured yet: the first seconds of an outing. */
private const val NO_VALUE = "–"

/**
 * What the card says of the satellites: a quiet line while there is nothing to do about it
 * (finding them, a tunnel), and the same sentence with its button where there is. Said by
 * TalkBack when it comes: the reader who cannot see the card learns that GPS stopped as the one
 * who can.
 */
@Composable
private fun GpsNotice(line: GpsLine, onAction: (GpsLineAction) -> Unit) {
    val res = LocalResources.current
    val text = res.gpsLineText(line)
    val action = line.action
    if (action == null) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(SessionCardTags.GPS_LINE)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            Icon(
                PassoIcons.Gps,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                // On the first line's own height, so it sits beside the words, not above them.
                modifier = Modifier.padding(top = 1.dp).size(18.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
    } else {
        CardNotice(
            icon = PassoIcons.Gps,
            text = text,
            action = res.gpsLineAction(line).orEmpty(),
            onAction = { onAction(action) },
            modifier = Modifier.testTag(SessionCardTags.GPS_LINE),
            actionTag = SessionCardTags.GPS_ACTION,
        )
    }
}

/**
 * Something the card has to say that has a way out: a sentence on a ground of its own, a step
 * above the card's, and the button that answers it under the words, at the end, where the
 * card's own buttons are.
 */
@Composable
private fun CardNotice(
    icon: ImageVector,
    text: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionTag: String? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 1.dp).size(18.dp),
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onAction,
                    modifier = if (actionTag != null) Modifier.testTag(actionTag) else Modifier,
                ) {
                    Text(action)
                }
            }
        }
    }
}

@Composable
private fun ButtonIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    androidx.compose.foundation.layout.Spacer(Modifier.size(ButtonDefaults.IconSpacing))
}

/** «18:02–18:24 · 22 min». */
@Composable
private fun finishedWhen(session: Session): String {
    val end = session.endedAtMillis ?: session.lastStepAtMillis
    val range =
        stringResource(
            R.string.walk_time_range,
            clockTime(minuteOfDay(session.startedAtMillis)),
            clockTime(minuteOfDay(end)),
        )
    val minutes = ((end - session.startedAtMillis) / MILLIS_PER_MINUTE).toInt().coerceAtLeast(1)
    return stringResource(R.string.session_card_when, range, duration(minutes))
}

internal fun minuteOfDay(millis: Long): Int {
    val time = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()
    return time.hour * 60 + time.minute
}

/**
 * The mark of an outing: an interval walk is its slow and fast line, a run is a bolt, as in the
 * walk list; a walk with no goal (Phase 21) is the way that runs on with no flag; any other walk
 * is the way to a flag. On the Outings page the interval walk no longer wore the same mark as the
 * brisk walk above it (owner's review, 2 Nov 2026).
 */
fun sessionIcon(intensity: SessionIntensity, goalKind: SessionGoalKind? = null): ImageVector = when {
    goalKind == SessionGoalKind.INTERVALS -> PassoIcons.Intervals
    intensity == SessionIntensity.RUN -> PassoIcons.Bolt
    goalKind == SessionGoalKind.OPEN -> PassoIcons.OpenOuting
    else -> PassoIcons.Outing
}

/**
 * The way to the goal as a bar: the part walked in the accent, the reader's milestones as gaps
 * cut into it, so "halfway" is a place on it before it is a vibration. Grows to its value, or
 * jumps there under reduced motion.
 */
@Composable
fun SessionTrack(session: Session, color: Color, modifier: Modifier = Modifier) {
    val target = session.progress().toFloat().coerceIn(0f, 1f)
    val reduced = reducedMotion()
    val shown by animateFloatAsState(target, animationSpec = tween(if (reduced) 0 else 500), label = "track")
    val ground = MaterialTheme.colorScheme.surfaceContainerLow
    val rest = MaterialTheme.colorScheme.surfaceContainerHighest
    val milestones = session.milestones.map { it.fraction.toFloat() }
    Canvas(modifier = modifier.fillMaxWidth().height(10.dp)) {
        val height = size.height
        val radius = CornerRadius(height / 2)
        drawRoundRect(rest, Offset.Zero, Size(size.width, height), radius)
        drawRoundRect(color, Offset.Zero, Size(size.width * shown, height), radius)
        val gap = 3.dp.toPx()
        for (at in milestones) {
            drawRect(ground, Offset(size.width * at - gap / 2, 0f), Size(gap, height))
        }
    }
}

/**
 * An interval outing's way as a bar (Phase 13): each interval a block, the fast ones full height
 * and the slow ones thinner, cut apart at every change; the part walked in the accent. The shape
 * says which comes next before any word does.
 */
@Composable
fun IntervalTrack(session: Session, color: Color, nowMillis: Long, modifier: Modifier = Modifier) {
    val schedule = IntervalSchedule.of(session) ?: return
    val moving = session.intervalAt(nowMillis)?.let { schedule.startOf(it.index) + it.elapsedMillis }
        ?: session.totals.movingMillis
    val target = (moving.toFloat() / schedule.totalMillis).coerceIn(0f, 1f)
    val reduced = reducedMotion()
    val shown by animateFloatAsState(target, animationSpec = tween(if (reduced) 0 else 500), label = "intervals")
    IntervalBlocks(schedule.sets, shown, color, modifier.testTag(SessionCardTags.INTERVALS))
}

/**
 * The shape of an interval outing: its intervals as blocks, fast full height and slow thinner,
 * [progress] of it (a share of the whole) in [color]. A [plan] not yet walked is drawn whole, the
 * fast blocks in [color] and the slow ones in a lighter tint of it.
 */
@Composable
fun IntervalBlocks(
    sets: IntervalSets,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    plan: Boolean = false,
) {
    val schedule = IntervalSchedule(sets)
    val rest = MaterialTheme.colorScheme.surfaceContainerHighest
    Canvas(modifier = modifier.fillMaxWidth().height(14.dp)) {
        val gap = 3.dp.toPx()
        val total = schedule.totalMillis.toFloat()
        val walkedTo = size.width * progress
        for (index in 0 until schedule.count) {
            val start = size.width * schedule.startOf(index) / total + if (index > 0) gap / 2 else 0f
            val end = size.width * schedule.endOf(index) / total - if (index < schedule.count - 1) gap / 2 else 0f
            if (end <= start) continue
            val height = if (schedule.isFast(index)) size.height else size.height * SLOW_HEIGHT
            val top = (size.height - height) / 2
            val radius = CornerRadius(height / 2)
            val ground = when {
                !plan -> rest
                schedule.isFast(index) -> color
                else -> color.copy(alpha = PLAN_SLOW_ALPHA)
            }
            drawRoundRect(ground, Offset(start, top), Size(end - start, height), radius)
            val walked = minOf(end, walkedTo) - start
            if (walked > 0) drawRoundRect(color, Offset(start, top), Size(walked, height), radius)
        }
    }
}

/**
 * How each fast interval went (Phase 13): one bar a fast interval, its height its cadence, the
 * line across them the pace it was to be walked at. A bar at the pace or above is in the accent;
 * below it, in a quieter ink, counted and shown, never hidden.
 */
@Composable
fun IntervalBars(session: Session, color: Color, modifier: Modifier = Modifier) {
    val res = LocalResources.current
    val floor = session.intensity.cadenceFloor ?: return
    val cadences = session.splits.filter { it.fast }.mapNotNull { it.cadence() }
    if (cadences.isEmpty()) return
    val below = MaterialTheme.colorScheme.outline
    val line = MaterialTheme.colorScheme.onSurfaceVariant
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    val card = MaterialTheme.colorScheme.surfaceContainerLow
    val labels = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
    val measurer = rememberTextMeasurer()
    val description = res.getString(
        R.string.session_intervals_chart_description,
        cadences.joinToString(", "),
        floor,
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.testTag(SessionCardTags.INTERVAL_BARS).clearAndSetSemantics {
            contentDescription = description
        },
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
            val low = (minOf(cadences.min(), floor) - CHART_MARGIN).coerceAtLeast(0)
            val high = maxOf(cadences.max(), floor) + CHART_MARGIN
            val labelHeight = 14.dp.toPx()
            val chart = size.height - labelHeight
            fun y(cadence: Int) = labelHeight + chart * (1f - (cadence - low).toFloat() / (high - low))
            val slot = size.width / cadences.size
            val bar = minOf(slot * 0.5f, 28.dp.toPx())
            // The pace first, under the bars and their numbers: a number is never crossed out.
            val at = y(floor)
            drawLine(
                line,
                Offset(0f, at),
                Offset(size.width, at),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
            )
            cadences.forEachIndexed { index, cadence ->
                val left = slot * index + (slot - bar) / 2
                val top = y(cadence)
                drawRoundRect(
                    color = if (cadence >= floor) color else below,
                    topLeft = Offset(left, top),
                    size = Size(bar, size.height - top),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
                val text = measurer.measure(cadence.toString(), labels.copy(color = ink))
                val corner = Offset(left + (bar - text.size.width) / 2, top - text.size.height)
                // On the card's own ground, so the pace's line never runs through a number.
                drawRect(card, corner, Size(text.size.width.toFloat(), text.size.height.toFloat()))
                drawText(text, topLeft = corner)
            }
        }
        Text(
            text = res.getString(R.string.session_intervals_chart_legend, floor),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private const val MILLIS_PER_MINUTE = 60_000L
private const val CARD_MAP_RATIO = 1.6f
private const val COUNTDOWN_TICK_MILLIS = 1_000L

/** A plan's slow blocks: the accent, lighter, so fast and slow read apart before any walking. */
private const val PLAN_SLOW_ALPHA = 0.35f

/** A slow interval's block, against a fast one's full height. */
private const val SLOW_HEIGHT = 0.5f

/** Steps a minute of room above and below the bars, so the lowest still shows. */
private const val CHART_MARGIN = 12

/** Hooks for the UI tests. */
object SessionCardTags {
    const val CARD = "session_card"
    const val SENTENCE = "session_card_sentence"
    const val PAUSE = "session_card_pause"
    const val RESUME = "session_card_resume"
    const val STOP = "session_card_stop"
    const val KEEP_GOING = "session_card_keep_going"
    const val CLOSE = "session_card_close"
    const val OPEN = "session_card_open"
    const val OPEN_ROW = "session_card_open_row"
    const val SHARE = "session_card_share"
    const val MAP = "session_card_map"
    const val INTERVALS = "session_card_intervals"
    const val INTERVAL_BARS = "session_card_interval_bars"
    const val STATS = "session_card_stats"
    const val PACE = "session_card_pace"
    const val GPS_LINE = "session_card_gps_line"
    const val GPS_ACTION = "session_card_gps_action"
    const val CAP_QUESTION = "session_card_cap_question"
    const val CAP_KEEP_GOING = "session_card_cap_keep_going"
}
