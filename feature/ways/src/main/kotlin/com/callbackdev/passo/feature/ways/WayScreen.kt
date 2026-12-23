package com.callbackdev.passo.feature.ways

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.passo.core.designsystem.components.PlaceText
import com.callbackdev.passo.core.designsystem.components.SessionCardActions
import com.callbackdev.passo.core.designsystem.components.SettingsGroup
import com.callbackdev.passo.core.designsystem.components.WayMapView
import com.callbackdev.passo.core.designsystem.components.WayStamp
import com.callbackdev.passo.core.designsystem.components.stampSeed
import com.callbackdev.passo.core.designsystem.format.elided
import com.callbackdev.passo.core.designsystem.format.rememberMeasureFormatter
import com.callbackdev.passo.core.designsystem.format.shortDate
import com.callbackdev.passo.core.designsystem.format.shortDateWithYear
import com.callbackdev.passo.core.designsystem.format.unbrokenText
import com.callbackdev.passo.core.designsystem.format.wayDetail
import com.callbackdev.passo.core.designsystem.format.wayDuration
import com.callbackdev.passo.core.designsystem.format.wayHeadline
import com.callbackdev.passo.core.designsystem.format.wayMapSpoken
import com.callbackdev.passo.core.designsystem.format.wayProgressText
import com.callbackdev.passo.core.designsystem.format.wayStages
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.designsystem.theme.ScreenMargin
import com.callbackdev.passo.core.designsystem.theme.pageGutter
import com.callbackdev.passo.core.designsystem.ways.placeNameRes
import com.callbackdev.passo.core.designsystem.ways.placeNoteRes
import com.callbackdev.passo.core.designsystem.ways.wayNameRes
import com.callbackdev.passo.core.designsystem.ways.wayRouteRes
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.domain.ways.StopReached
import com.callbackdev.passo.core.domain.ways.Way
import com.callbackdev.passo.core.domain.ways.WayForecast
import com.callbackdev.passo.core.domain.ways.WayProgress
import com.callbackdev.passo.core.domain.ways.WayStartChoice
import com.callbackdev.passo.core.domain.ways.WayStop
import com.callbackdev.passo.core.domain.ways.Ways
import com.callbackdev.passo.core.model.WayId
import com.callbackdev.passo.core.model.WayJourneyState
import com.callbackdev.passo.core.tracking.SessionSpeech
import java.time.LocalDate

/** One way's page, or one city walk's, with its state from [WaysViewModel]. */
@Composable
fun WayRoute(
    way: WayId,
    journeyId: Long?,
    onBack: () -> Unit,
    onOpenOuting: (Long) -> Unit = {},
    viewModel: WaysViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(Unit) {
        viewModel.refreshReadiness()
        onPauseOrDispose {}
    }
    // Asked the first time a walk starts without it: its places are told as notifications'
    // vibrations. The walk starts either way.
    var pendingAgain by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        pendingAgain?.let { viewModel.startWalk(way, it) }
        pendingAgain = null
    }
    WayScreen(
        state = state,
        way = way,
        journeyId = journeyId,
        onBack = onBack,
        actions = WayActions(
            start = { choice, chosen -> viewModel.start(way, choice, chosen) },
            leave = viewModel::leave,
            // The page was the journey's: with it gone, back to the list.
            delete = { id ->
                viewModel.delete(id)
                onBack()
            },
            walk = WalkActions(
                start = { again ->
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        viewModel.startWalk(way, again)
                    } else {
                        pendingAgain = again
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                voice = viewModel::setWalkVoice,
                prepareVoice = viewModel::prepareVoice,
                releaseVoice = viewModel::releaseVoice,
                tryVoice = { viewModel.tryWalkVoice(way) },
                openVoiceSettings = { runCatching { context.startActivity(SessionSpeech.settingsIntent()) } },
                delete = { id ->
                    viewModel.delete(id)
                    onBack()
                },
                // The page stays: with its journey put down, it shows the walk ready to begin.
                leave = viewModel::leave,
                card = SessionCardActions(
                    onPause = viewModel::pauseWalk,
                    onResume = viewModel::resumeWalk,
                    onStop = viewModel::stopWalk,
                    onKeepGoing = viewModel::keepGoing,
                    // The walk's outing has a page of its own too, which follows it (Phase 21).
                    onOpen = { state?.live?.session?.id?.let(onOpenOuting) },
                ),
            ),
        ),
    )
}

/** What the page can ask for, as functions: the screen is a plain composable a test can draw. */
class WayActions(
    val start: (WayStartChoice, LocalDate?) -> Unit = { _, _ -> },
    val leave: (Long) -> Unit = {},
    val delete: (Long) -> Unit = {},
    val walk: WalkActions = WalkActions(),
)

/**
 * Deletes a journey finished or left from Your ways, after asking: for good, and it says so.
 * Only the journey goes; the days and the outings that moved it are History's.
 */
@Composable
internal fun DeleteJourney(walk: Boolean, onDelete: () -> Unit) {
    var asking by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(
        onClick = { asking = true },
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(WaysTags.DELETE),
    ) { Text(stringResource(R.string.way_delete)) }
    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text(stringResource(if (walk) R.string.walk_delete_title else R.string.way_delete_title)) },
            text = { Text(stringResource(if (walk) R.string.walk_delete_body else R.string.way_delete_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        asking = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.way_delete_confirm)) }
            },
            dismissButton = { TextButton(onClick = { asking = false }) { Text(stringResource(R.string.way_cancel)) } },
        )
    }
}

/**
 * One way (PLANNING.md §11 Phase 11). Its map first, then one sentence of where the reader
 * stands (or, for a way not started, what it would take), the stamps, one for
 * each stage reached, and the stages in words: the map's equivalent for TalkBack, each place
 * said once it is near. A journey opened from "Your ways" shows that journey; the way opened
 * from the list shows the journey under way on it, or the way itself, ready to start.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WayScreen(
    state: WaysUiState?,
    way: WayId,
    journeyId: Long?,
    onBack: () -> Unit,
    actions: WayActions,
    modifier: Modifier = Modifier,
) {
    val scroll = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(wayNameRes(way))) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(PassoIcons.Back, contentDescription = stringResource(R.string.ways_back))
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets.add(pageGutter(sideInsets = false).asInsets()),
                scrollBehavior = scroll,
            )
        },
    ) { padding ->
        val walk = state?.walk(way)
        when {
            state == null -> Unit

            walk != null -> WalkPage(
                state = state,
                walk = walk,
                opened = journeyId?.let(state::journey),
                actions = actions.walk,
                modifier = Modifier.fillMaxSize().padding(padding),
            )

            else -> {
                val view = journeyId?.let(state::journey) ?: state.active?.takeIf { it.journey.way == way }
                WayPage(state, Ways.of(way), view, actions, Modifier.fillMaxSize().padding(padding))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WayPage(state: WaysUiState, way: Way, view: JourneyView?, actions: WayActions, modifier: Modifier) {
    val format = rememberMeasureFormatter(state.units)
    val progress = view?.progress
    var starting by rememberSaveable { mutableStateOf(false) }
    var leaving by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        modifier = modifier.testTag(WaysTags.PAGE),
        contentPadding = pageGutter(sideInsets = false).contentPadding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "route") {
            PlaceText(
                text = stringResource(wayRouteRes(way.id)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
        item(key = "map") {
            WayMapView(
                way = way,
                walkedMeters = progress?.walkedMeters,
                reached = progress?.reached?.size ?: 0,
                contentDescription = wayMapSpoken(way, progress, format),
                modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin),
            )
        }
        item(key = "status") {
            if (view == null) {
                NotStarted(state, way, format, onStart = { starting = true })
            } else {
                Standing(state, view, format)
            }
        }
        if (progress != null) {
            item(key = "stamps-header") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Header(stringResource(R.string.way_group_stamps))
                    Text(
                        text = stringResource(R.string.way_stamps_caption),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
            item(key = "stamps") {
                Stamps(state, way, progress)
            }
        }
        item(key = "stages-header") { Header(stringResource(R.string.way_group_stages)) }
        item(key = "stages") { Stages(state, way, progress, format) }
        if (view != null && view.journey.state == WayJourneyState.ACTIVE && !view.progress.finished) {
            item(key = "leave") {
                OutlinedButton(
                    onClick = { leaving = true },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(WaysTags.LEAVE),
                ) { Text(stringResource(R.string.way_leave)) }
            }
        }
        if (view != null && view.journey.state != WayJourneyState.ACTIVE) {
            item(key = "delete") { DeleteJourney(walk = false, onDelete = { actions.delete(view.journey.id) }) }
        }
        item(key = "footer") { Footer() }
    }
    if (starting) {
        StartDialog(
            state = state,
            way = way,
            onStart = { choice, chosen ->
                starting = false
                actions.start(choice, chosen)
            },
            onDismiss = { starting = false },
        )
    }
    if (leaving && view != null) {
        AlertDialog(
            onDismissRequest = { leaving = false },
            title = { Text(stringResource(R.string.way_leave_title)) },
            // Nothing walked, nothing kept: the page says so before the way goes.
            text = {
                Text(
                    stringResource(
                        if (view.progress.walkedMeters <
                            1.0
                        ) {
                            R.string.way_leave_body_empty
                        } else {
                            R.string.way_leave_body
                        },
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    leaving = false
                    actions.leave(view.journey.id)
                }) { Text(stringResource(R.string.way_leave_confirm)) }
            },
            dismissButton = { TextButton(onClick = { leaving = false }) { Text(stringResource(R.string.way_cancel)) } },
        )
    }
}

/** A way not started: its length, its time at the reader's pace, and Start (or why not now). */
@Composable
private fun NotStarted(state: WaysUiState, way: Way, format: MeasureFormatter, onStart: () -> Unit) {
    val busy = state.active
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = ScreenMargin),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 4.dp).semantics(mergeDescendants = true) { },
        ) {
            Text(
                text = stringResource(
                    R.string.ways_row_facts,
                    format.distance(way.lengthMeters.toDouble()).unbrokenText(),
                    wayStages(way),
                ),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = state.pace?.let {
                    stringResource(R.string.way_pace, wayDuration(WayForecast.daysFor(way.lengthMeters.toDouble(), it)))
                } ?: stringResource(R.string.way_no_pace),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (busy != null) {
            Text(
                text = stringResource(R.string.way_busy, stringResource(wayNameRes(busy.journey.way))),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Button(
            onClick = onStart,
            enabled = busy == null,
            modifier = Modifier.fillMaxWidth().testTag(WaysTags.START),
        ) {
            Icon(PassoIcons.Way, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.way_start))
        }
    }
}

/** A journey: where the reader stands, how far, since when, and when they would arrive. */
@Composable
private fun Standing(state: WaysUiState, view: JourneyView, format: MeasureFormatter) {
    val progress = view.progress
    val journey = view.journey
    val start = dayText(journey.startEpochDay, state.today)
    val detail = when {
        progress.finished -> {
            val end = progress.finishedEpochDay ?: state.today.toEpochDay()
            val days = (end - journey.startEpochDay + 1).toInt()
            pluralStringResource(
                R.plurals.way_finished_detail,
                days,
                format.distance(progress.way.lengthMeters.toDouble()).unbrokenText(),
                days,
                start,
                dayText(end, state.today),
            ).elided()
        }

        journey.state == WayJourneyState.LEFT -> stringResource(
            R.string.way_left_detail,
            wayProgressText(progress, format),
            start,
            dayText(journey.endedEpochDay ?: state.today.toEpochDay(), state.today),
        ).elided()

        else -> wayDetail(progress, format)
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(horizontal = ScreenMargin + 4.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.semantics(mergeDescendants = true) { },
        ) {
            PlaceText(wayHeadline(progress), style = MaterialTheme.typography.titleLarge)
            detail?.let {
                PlaceText(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (journey.state == WayJourneyState.ACTIVE && !progress.finished) {
            WayProgressBar(view, format)
            val days = (state.today.toEpochDay() - journey.startEpochDay + 1).toInt()
            Text(
                text =
                stringResource(R.string.way_since, start).elided() + ", " +
                    pluralStringResource(R.plurals.way_day, days, days),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            view.forecast?.let { forecast ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.semantics(mergeDescendants = true) { },
                ) {
                    Text(
                        text = stringResource(R.string.way_forecast, dateText(forecast.arrival, state.today)).elided(),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = stringResource(R.string.way_forecast_caption),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The stamps: one for each stage reached, then the stages ahead as their places. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Stamps(state: WaysUiState, way: Way, progress: WayProgress) {
    val reached = progress.reached.associateBy { it.stop.key }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(WaysTags.STAMPS),
    ) {
        way.stages.forEach { stage ->
            val name = stringResource(placeNameRes(stage.key))
            val at = reached[stage.key]
            val date = at?.let { dayText(it.epochDay, state.today) }
            WayStamp(
                name = name,
                date = date,
                seed = stampSeed(stage.key),
                spoken = if (date != null) {
                    stringResource(R.string.way_stamp_reached, name, date).elided()
                } else {
                    stringResource(R.string.way_stamp_ahead, name)
                },
            )
        }
    }
}

/**
 * The stops in words: each with where it falls, and when it was reached or how far it is. A
 * stop's sentence is said once it is reached, or when it is the next: the way is discovered
 * as it is walked.
 *
 * One line runs down through their points, in the goal's colour as far as the reader has come:
 * the stops are a way, in order, and a rule between every two of them cut it into a list.
 */
@Composable
internal fun Stages(state: WaysUiState, way: Way, progress: WayProgress?, format: MeasureFormatter) {
    val reached = progress?.reached.orEmpty().associateBy { it.stop.key }
    val next = progress?.next
    SettingsGroup(modifier = Modifier.testTag(WaysTags.STAGES)) {
        way.stops.forEachIndexed { index, stop ->
            StopRow(
                stop = stop,
                reached = reached[stop.key],
                isNext = stop == next,
                first = index == 0,
                last = index == way.stops.lastIndex,
                // The line below a stop is walked once the stop after it is reached.
                walkedOn = way.stops.getOrNull(index + 1)?.key in reached,
                // Before a start every sentence is there to read: nothing is being discovered yet.
                showNote = progress == null || stop.key in reached || stop == next,
                progress = progress,
                today = state.today,
                format = format,
            )
        }
    }
}

@Composable
private fun StopRow(
    stop: WayStop,
    reached: StopReached?,
    isNext: Boolean,
    first: Boolean,
    last: Boolean,
    walkedOn: Boolean,
    showNote: Boolean,
    progress: WayProgress?,
    today: LocalDate,
    format: MeasureFormatter,
) {
    val goal = PassoTheme.colors.goal
    val scheme = MaterialTheme.colorScheme
    val status = when {
        reached != null -> stringResource(R.string.way_stop_reached, dayText(reached.epochDay, today)).elided()

        isNext && progress != null -> stringResource(
            R.string.way_stop_ahead,
            format.distance(progress.metersTo(stop)).unbrokenText(),
        )

        stop.distanceMeters == 0 -> stringResource(R.string.way_stop_start)

        else -> stringResource(R.string.way_stop_mark, format.distance(stop.distanceMeters.toDouble()).unbrokenText())
    }
    // The stop ahead is the one the page is about: its name and how far it is stand out.
    val ahead = isNext && progress != null
    val nameStyle = (if (stop.stage) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium)
        .let { if (ahead) it.copy(fontWeight = FontWeight.SemiBold) else it }
    // The point sits on the name's first line, at any text size, and the line runs through it.
    val nameLine = with(LocalDensity.current) { nameStyle.lineHeight.toDp() }
    val rest = scheme.outlineVariant
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { }
            .drawBehind {
                val x = (ScreenMargin + STOP_MARK / 2).toPx()
                val y = (STOP_PADDING + nameLine / 2).toPx()
                val width = STOP_RAIL.toPx()
                if (!first) drawLine(if (reached != null) goal else rest, Offset(x, 0f), Offset(x, y), width)
                if (!last) drawLine(if (walkedOn) goal else rest, Offset(x, y), Offset(x, size.height), width)
            }
            .padding(horizontal = ScreenMargin, vertical = STOP_PADDING),
    ) {
        Box(Modifier.size(STOP_MARK, nameLine), contentAlignment = Alignment.Center) {
            val size = if (stop.stage) 12.dp else 8.dp
            val dot = Modifier.size(size).clip(CircleShape)
            Box(
                if (reached != null) {
                    dot.background(goal)
                } else {
                    // A ring on the group's own ground, so the line stops at it.
                    dot.background(scheme.surfaceContainerLow)
                        .border(if (ahead) 2.dp else 1.5.dp, if (isNext) goal else scheme.outline, CircleShape)
                },
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            PlaceText(text = stringResource(placeNameRes(stop.key)), style = nameStyle)
            Text(
                text = if (stop.stage) status else stringResource(R.string.way_stop_place) + " · " + status,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = if (ahead) FontWeight.Medium else null,
                ),
                color = if (ahead) goal else scheme.onSurfaceVariant,
            )
            val note = placeNoteRes(stop.key)
            if (showNote && note != null) {
                Text(
                    text = stringResource(note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

/** The column a stop's point stands in, the room above and below a stop, and the line through the points. */
private val STOP_MARK = 24.dp
private val STOP_PADDING = 12.dp
private val STOP_RAIL = 2.dp

/** A day of this year without its year, another year's with it. */
@Composable
internal fun dayText(epochDay: Long, today: LocalDate): String = dateText(LocalDate.ofEpochDay(epochDay), today)

@Composable
internal fun dateText(date: LocalDate, today: LocalDate): String =
    if (date.year == today.year) shortDate(date) else shortDateWithYear(date)
