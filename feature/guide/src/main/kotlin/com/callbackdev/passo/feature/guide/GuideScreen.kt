package com.callbackdev.passo.feature.guide

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.passo.core.designsystem.components.BarChart
import com.callbackdev.passo.core.designsystem.components.ChartBar
import com.callbackdev.passo.core.designsystem.components.DayAmounts
import com.callbackdev.passo.core.designsystem.components.ProgressRing
import com.callbackdev.passo.core.designsystem.format.rememberMeasureFormatter
import com.callbackdev.passo.core.designsystem.format.text
import com.callbackdev.passo.core.designsystem.format.weekdayShort
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.GroupShape
import com.callbackdev.passo.core.designsystem.theme.PassoMotion
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.designsystem.theme.ScreenMargin
import com.callbackdev.passo.core.designsystem.theme.padding
import com.callbackdev.passo.core.designsystem.theme.pageGutter
import com.callbackdev.passo.core.designsystem.theme.reducedMotion
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.domain.settings.firstDayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
fun GuideRoute(onBack: () -> Unit, viewModel: GuideViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GuideScreen(state = state, onBack = onBack)
}

/** The guide's chapters, in its order. */
enum class GuideChapter {
    COUNTING,
    TODAY,
    OUTINGS,
    HISTORY,
    INSIGHTS,
    WAYS,
    WIDGETS,
    DATA,
}

/**
 * The guide: a tour of the three screens and the outings,
 * what each one answers, and the things a screen cannot say out loud (that steps arrive in
 * batches, that a day keeps its goal, that Passo wakes the phone only for an outing), closing
 * on where the numbers come from. Re-openable forever from Settings: a definition offered
 * before the reader has met the thing does not stick.
 *
 * Two rules hold it in shape. It **never teaches a control**: it says what a screen is
 * for, never which button to press, because a control that needs explaining is a bug. And it
 * **never justifies an absence**: it says what Passo does, not what it is not. It teaches by
 * showing the app's own components (the ring, two metric tiles, History's bars), each with a
 * caption saying it is an example, in the reader's units, so no sample reads as their data.
 *
 * It opens on the map of the screens and its chapters' titles, each a touch from what it says
 * ([Chapter]).
 *
 * @param opened the chapters open as it opens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(
    state: GuideUiState?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    opened: Set<GuideChapter> = emptySet(),
) {
    val scroll = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.guide_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(PassoIcons.Back, contentDescription = stringResource(R.string.guide_back))
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets.add(pageGutter(sideInsets = false).asInsets()),
                scrollBehavior = scroll,
            )
        },
    ) { padding ->
        // Until the settings are read the examples would be in the wrong units for a frame.
        if (state != null) GuideContent(state, opened, Modifier.fillMaxSize().padding(padding))
    }
}

@Composable
private fun GuideContent(state: GuideUiState, opened: Set<GuideChapter>, modifier: Modifier) {
    val format = rememberMeasureFormatter(state.units)
    Column(
        modifier = modifier
            .testTag(GuideTags.CONTENT)
            .verticalScroll(rememberScrollState())
            .padding(pageGutter(sideInsets = false))
            .padding(start = ScreenMargin, end = ScreenMargin, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Paragraph(stringResource(R.string.guide_intro))

        // The map first: the three glyphs of the bottom bar, so every chapter is placed before
        // it starts.
        MapTitle(R.string.guide_map_title)
        TabMap()
        Paragraph(stringResource(R.string.guide_map_note))

        Spacer(Modifier.height(8.dp))
        Chapter(PassoIcons.Steps, R.string.guide_counting_title, GuideChapter.COUNTING in opened) {
            Paragraph(stringResource(R.string.guide_counting_p1))
            Feature(R.string.guide_counting_notification_title, R.string.guide_counting_notification_body)
            Feature(R.string.guide_counting_late_title, R.string.guide_counting_late_body)
            Feature(R.string.guide_counting_restart_title, R.string.guide_counting_restart_body)
            Feature(R.string.guide_counting_stops_title, R.string.guide_counting_stops_body)
        }

        Chapter(PassoIcons.Today, R.string.guide_today_title, GuideChapter.TODAY in opened) {
            Paragraph(stringResource(R.string.guide_today_p1))
            RingSample(format)
            Caption(stringResource(R.string.guide_today_ring_caption))
            Feature(R.string.guide_today_sentence_title, R.string.guide_today_sentence_body)
            Feature(R.string.guide_today_streak_title, R.string.guide_today_streak_body)
            Feature(R.string.guide_today_day_title, R.string.guide_today_day_body)
            Feature(R.string.guide_today_walks_title, R.string.guide_today_walks_body)
            Feature(R.string.guide_today_intensity_title, R.string.guide_today_intensity_body)
            Feature(R.string.guide_today_estimates_title, R.string.guide_today_estimates_body)
            AmountsSample(format)
            Caption(stringResource(R.string.guide_today_estimates_caption))
            Feature(R.string.guide_today_notices_title, R.string.guide_today_notices_body)
        }

        Chapter(PassoIcons.Outing, R.string.guide_outings_title, GuideChapter.OUTINGS in opened) {
            Paragraph(stringResource(R.string.guide_outings_p1))
            Feature(R.string.guide_outings_open_title, R.string.guide_outings_open_body)
            Feature(R.string.guide_outings_signals_title, R.string.guide_outings_signals_body)
            Feature(R.string.guide_outings_end_title, R.string.guide_outings_end_body)
            Feature(R.string.guide_outings_gps_title, R.string.guide_outings_gps_body)
            Feature(R.string.guide_outings_page_title, R.string.guide_outings_page_body)
            Feature(R.string.guide_outings_route_title, R.string.guide_outings_route_body)
            Feature(R.string.guide_intervals_title, R.string.guide_intervals_body)
            Feature(R.string.guide_outings_battery_title, R.string.guide_outings_battery_body)
        }

        Chapter(PassoIcons.History, R.string.guide_history_title, GuideChapter.HISTORY in opened) {
            Paragraph(stringResource(R.string.guide_history_p1))
            WeekSample(state, format)
            Caption(stringResource(R.string.guide_history_week_caption))
            Feature(R.string.guide_history_reading_title, R.string.guide_history_reading_body)
            Feature(R.string.guide_history_goal_title, R.string.guide_history_goal_body)
            Feature(R.string.guide_history_frozen_title, R.string.guide_history_frozen_body)
            Feature(R.string.guide_history_uncounted_title, R.string.guide_history_uncounted_body)
        }

        Chapter(PassoIcons.Trophy, R.string.guide_insights_title, GuideChapter.INSIGHTS in opened) {
            Paragraph(stringResource(R.string.guide_insights_p1))
            Feature(R.string.guide_insights_streak_title, R.string.guide_insights_streak_body)
            Feature(R.string.guide_insights_averages_title, R.string.guide_insights_averages_body)
            Feature(R.string.guide_insights_year_title, R.string.guide_insights_year_body)
        }

        Chapter(PassoIcons.Way, R.string.guide_ways_title, GuideChapter.WAYS in opened) {
            Paragraph(stringResource(R.string.guide_ways_p1))
            Feature(R.string.guide_ways_distance_title, R.string.guide_ways_distance_body)
            Feature(R.string.guide_ways_start_title, R.string.guide_ways_start_body)
            Feature(R.string.guide_ways_stages_title, R.string.guide_ways_stages_body)
            Feature(R.string.guide_ways_walks_title, R.string.guide_ways_walks_body)
            Caption(stringResource(R.string.guide_ways_credit))
        }

        Chapter(PassoIcons.Widgets, R.string.guide_widgets_title, GuideChapter.WIDGETS in opened) {
            Feature(R.string.guide_widgets_two_title, R.string.guide_widgets_two_body)
            Feature(R.string.guide_widgets_wait_title, R.string.guide_widgets_wait_body)
        }

        Chapter(PassoIcons.Shield, R.string.guide_data_title, GuideChapter.DATA in opened) {
            Paragraph(stringResource(R.string.guide_data_p1))
            Paragraph(stringResource(R.string.guide_data_p2))
            Paragraph(stringResource(R.string.guide_data_copies))
            Paragraph(stringResource(R.string.guide_data_p3))
        }
    }
}

// The prose kit.

/**
 * A chapter: its title, which a touch opens and closes, and under it, while open, what it says. The
 * guide is some two thousand words: with every chapter open, a question's answer was screens of
 * scrolling away. Several may be open at a time, so opening one never moves the page under another.
 *
 * On the ground of the settings' groups, the page the guide opens from. A screen reader hears a
 * heading, whether it is open, and the way to open or close it.
 *
 * @param open whether it is open as the guide opens; from then on the reader's to say.
 */
@Composable
private fun Chapter(icon: ImageVector, @StringRes title: Int, open: Boolean, content: @Composable () -> Unit) {
    var opened by rememberSaveable { mutableStateOf(open) }
    val reduced = reducedMotion()
    val turn by animateFloatAsState(
        targetValue = if (opened) CHEVRON_UP else CHEVRON_DOWN,
        animationSpec = if (reduced) snap() else PassoMotion.spatialFast(),
        label = "chevron",
    )
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = GroupShape) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { opened = !opened }
                    .semantics {
                        heading()
                        if (opened) {
                            collapse {
                                opened = false
                                true
                            }
                        } else {
                            expand {
                                opened = true
                                true
                            }
                        }
                    }
                    .heightIn(min = 56.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                // Decoration: the title beside it says it all.
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    PassoIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(turn),
                )
            }
            AnimatedVisibility(opened, enter = PassoMotion.enter(reduced), exit = PassoMotion.exit(reduced)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
                ) { content() }
            }
        }
    }
}

/** The chevron's turns: down on a closed chapter, up on an open one. */
private const val CHEVRON_DOWN = 90f
private const val CHEVRON_UP = 270f

/** The map's title: always open, it places the chapters under it. */
@Composable
private fun MapTitle(@StringRes text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
}

/** Prose to be read, not scanned: bodyLarge. */
@Composable
private fun Paragraph(text: String) {
    Text(text, style = MaterialTheme.typography.bodyLarge)
}

/**
 * One thing a screen does: its name, then what it is for. No icon of its own: the chapter's
 * glyph already says which screen this is.
 */
@Composable
private fun Feature(@StringRes title: Int, @StringRes body: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
    }
}

/** What the sample above it stands for: always said, so no example reads as the reader's data. */
@Composable
private fun Caption(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// The samples: the app's own components, shown as themselves.

/** The bottom bar spelled out: the same three glyphs, in the same order. */
@Composable
private fun TabMap() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TabRow(PassoIcons.Today, R.string.guide_map_today_name, R.string.guide_map_today)
        TabRow(PassoIcons.History, R.string.guide_map_history_name, R.string.guide_map_history)
        TabRow(PassoIcons.Trophy, R.string.guide_map_insights_name, R.string.guide_map_insights)
    }
}

@Composable
private fun TabRow(icon: ImageVector, @StringRes name: Int, @StringRes body: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(26.dp),
        )
        Column {
            Text(stringResource(name), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Today's ring, smaller: a day a little ahead of the notch where a usual day stands by now. */
@Composable
private fun RingSample(format: MeasureFormatter) {
    // The ring grows with the reader's text size, as far as the page allows, so the count
    // inside it never spills over the arc (Phase 7's large-text pass).
    val grow = LocalDensity.current.fontScale.coerceAtLeast(1f)
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        ProgressRing(
            progress = SAMPLE_STEPS.toFloat() / SAMPLE_GOAL,
            usualProgress = SAMPLE_USUAL.toFloat() / SAMPLE_GOAL,
            reached = false,
            // Never the bloom: that is the reader's own goal's, not an example's.
            celebrate = false,
            onCelebrated = {},
            strokeWidth = 12.dp,
            modifier = Modifier.widthIn(max = 168.dp * grow).fillMaxWidth().aspectRatio(1f).testTag(GuideTags.RING),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    format.steps(SAMPLE_STEPS),
                    style = PassoTheme.type.heroNumber.copy(fontSize = 36.sp, lineHeight = 39.sp),
                )
                Text(
                    stringResource(R.string.guide_sample_of_goal, format.steps(SAMPLE_GOAL)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Today's three amounts, with the line that says what they rest on. */
@Composable
private fun AmountsSample(format: MeasureFormatter) {
    val step = format.stepLength(SAMPLE_STEP_LENGTH_M).text()
    DayAmounts(
        distanceMeters = SAMPLE_STEPS * SAMPLE_STEP_LENGTH_M,
        activeKcal = SAMPLE_KCAL,
        activeMinutes = SAMPLE_ACTIVE,
        note = stringResource(R.string.guide_sample_note, step),
        distanceMeaning = stringResource(R.string.guide_sample_distance_meaning, step),
        format = format,
    )
}

/**
 * A week of History's bars, drawn by History's chart: the goal a line that steps where it
 * changed, the days at their goal in its color. The weekdays are the reader's, from their first
 * day of the week; only the counts are the example. A touch reads a bar, as in History.
 */
@Composable
private fun WeekSample(state: GuideUiState, format: MeasureFormatter) {
    // The region's, as History reads it, not the language the app is shown in.
    val locale = Resources.getSystem().configuration.locales[0]
    val start = LocalDate.now()
        .minusWeeks(1)
        .with(TemporalAdjusters.previousOrSame(firstDayOfWeek(state.firstDayOfWeek, locale)))
    val days = (0 until DAYS_IN_WEEK).map { start.plusDays(it.toLong()) }
    val bars = SAMPLE_WEEK.map { (steps, goal) -> ChartBar(value = steps, goal = goal, met = steps >= goal) }
    val labels = days.map { weekdayShort(it) }
    val met = stringResource(R.string.guide_sample_goal_met)
    val short = stringResource(R.string.guide_sample_goal_short)
    val readings = SAMPLE_WEEK.mapIndexed { i, (steps, goal) ->
        stringResource(R.string.guide_sample_bar, labels[i], format.steps(steps), if (steps >= goal) met else short)
    }
    var selected by remember { mutableStateOf<Int?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = selected?.let { readings[it] } ?: stringResource(R.string.guide_sample_touch),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BarChart(
            bars = bars,
            axisLabels = labels.withIndex().map { (i, label) -> i to label },
            description = stringResource(R.string.guide_history_week_description),
            barDescription = { readings[it] },
            selected = selected,
            onSelect = { selected = it },
            scaleLabel = format::steps,
            plotHeight = 132.dp,
            modifier = Modifier.testTag(GuideTags.WEEK),
        )
    }
}

object GuideTags {
    const val CONTENT = "guide_content"
    const val RING = "guide_ring"
    const val WEEK = "guide_week"
}

private const val SAMPLE_GOAL = 8_000
private const val SAMPLE_STEPS = 4_960
private const val SAMPLE_USUAL = 4_400
private const val SAMPLE_STEP_LENGTH_M = 0.70
private const val SAMPLE_KCAL = 138.0
private const val SAMPLE_ACTIVE = 41
private const val DAYS_IN_WEEK = 7

/** A week's steps and goals: the goal raised midweek, so the line has a step to show. */
private val SAMPLE_WEEK = listOf(
    9_120 to 8_000,
    6_480 to 8_000,
    8_350 to 8_000,
    10_240 to 10_000,
    5_210 to 10_000,
    11_870 to 10_000,
    7_400 to 10_000,
)
