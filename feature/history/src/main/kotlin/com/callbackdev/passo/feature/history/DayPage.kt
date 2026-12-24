package com.callbackdev.passo.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.passo.core.designsystem.components.BarChart
import com.callbackdev.passo.core.designsystem.components.ChartBar
import com.callbackdev.passo.core.designsystem.components.ChartSpan
import com.callbackdev.passo.core.designsystem.components.DayAmounts
import com.callbackdev.passo.core.designsystem.components.MetricTrack
import com.callbackdev.passo.core.designsystem.components.OutingList
import com.callbackdev.passo.core.designsystem.format.annotated
import com.callbackdev.passo.core.designsystem.format.axisHour
import com.callbackdev.passo.core.designsystem.format.clockRange
import com.callbackdev.passo.core.designsystem.format.text
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.GroupShape
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.designsystem.theme.ScreenMargin
import com.callbackdev.passo.core.designsystem.theme.pageGutter
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.domain.metrics.MetricsConstants
import com.callbackdev.passo.core.domain.sessions.Outing
import com.callbackdev.passo.core.domain.today.HourlySteps

/**
 * One day (PLANNING.md §11 Phase 5): its sentence, its hours as bars with the walks marked on
 * them, its measures, and the walks themselves. With walk detection off there is no walk in
 * the chart, the sentence or the list: the switch means none of it.
 */
@Composable
internal fun DayPage(
    detail: DayDetail?,
    minWalkMinutes: Int,
    format: MeasureFormatter,
    bottomPadding: Dp,
    onOpenOuting: (Long) -> Unit = {},
) {
    // Until the day's minutes are read, a bare page: a chart of zeros would be a day nobody walked.
    if (detail == null) {
        Box(Modifier.fillMaxSize())
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag(HistoryTags.PAGE),
        contentPadding = pageGutter().contentPadding(top = 8.dp, bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "headline") { PageHeadline(dayHeadline(detail, format), dayDetailLine(detail, minWalkMinutes)) }
        // Set as Today sets them, in Today's order: a day reads the same the morning after.
        item(key = "amounts") {
            DayAmounts(
                distanceMeters = detail.distanceMeters,
                activeKcal = detail.activeKcal,
                activeMinutes = detail.activeMinutes,
                note = stringResource(R.string.history_day_amounts_note),
                distanceMeaning = stringResource(R.string.history_metric_distance_day_meaning),
                format = format,
                modifier = Modifier.padding(horizontal = ScreenMargin).testTag(HistoryTags.AMOUNTS),
            )
        }
        item(key = "hours") { HoursCard(detail, format) }
        if (detail.outings.isNotEmpty()) {
            item(key = "walks") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = GroupShape,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(HistoryTags.WALKS),
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.history_walks_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp).semantics {
                                heading()
                            },
                        )
                        OutingList(detail.outings, format, onOpen = onOpenOuting)
                    }
                }
            }
        }
        item(key = "brisk") { DayBrisk(detail, format) }
    }
}

@Composable
private fun HoursCard(detail: DayDetail, format: MeasureFormatter) {
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val hourly = detail.hourly
    val bars = (0 until HourlySteps.HOURS).map { hour ->
        val future = detail.currentHour != null && hour > detail.currentHour
        ChartBar(value = if (future) null else hourly[hour], current = hour == detail.currentHour)
    }
    val outings = detail.outings
    val stepsOf = @Composable { steps: Int ->
        pluralStringResource(R.plurals.history_steps, steps, format.steps(steps))
    }
    val hourRange = @Composable { hour: Int ->
        clockRange(hour * MINUTES_PER_HOUR, ((hour + 1) % 24) * MINUTES_PER_HOUR)
    }
    val barTexts = (0 until HourlySteps.HOURS).map { hour ->
        val value = bars[hour].value
        stringResource(
            R.string.history_bar,
            hourRange(hour),
            if (value == null) stringResource(R.string.history_not_counted) else stepsOf(value),
        )
    }
    val busiest = (0 until HourlySteps.HOURS).maxByOrNull { hourly[it] }?.takeIf { hourly[it] > 0 }
    val title = stringResource(R.string.history_chart_hours)
    val description = stringResource(R.string.history_chart_description, title, dayHeadline(detail, format))
    ChartCard(
        title = title,
        caption = stringResource(R.string.history_caption_hours),
        legend = { if (outings.isNotEmpty()) ChartLegend(goal = false, walks = true) },
        readout = {
            val hour = selected
            when {
                hour != null -> ChartReadout(readoutText(hourRange(hour), bars[hour].value?.let { stepsOf(it) }))

                // With no bar touched, the hour worth reading: named on the line under it.
                busiest != null -> ChartReadout(
                    text = readoutText(hourRange(busiest), stepsOf(hourly[busiest])),
                    detail = stringResource(R.string.history_readout_busiest),
                )

                else -> ChartReadout(AnnotatedString(stringResource(R.string.history_readout_hint)))
            }
        },
    ) {
        BarChart(
            bars = bars,
            axisLabels = listOf(0, 6, 12, 18).map { it to axisHour(it) },
            description = description,
            barDescription = { barTexts[it] },
            selected = selected,
            onSelect = { selected = it },
            scaleLabel = format::steps,
            spans = outings.map { ChartSpan(it.startMinute / 60f, it.endMinute / 60f) },
            scaleFloor = HOUR_SCALE_FLOOR,
            modifier = Modifier.testTag(HistoryTags.CHART),
        )
    }
}

/** The day's brisk minutes against a day's share of the WHO's week, as the week's tile has the week's. */
@Composable
private fun DayBrisk(detail: DayDetail, format: MeasureFormatter) {
    val brisk = format.minutes(detail.briskMinutes)
    val share = MetricsConstants.DAILY_BRISK_SHARE_MINUTES
    HistoryTile(
        icon = PassoIcons.Bolt,
        label = stringResource(R.string.history_metric_brisk),
        value = brisk.annotated(UnitStyle),
        spokenValue = brisk.text(),
        meaning = pluralStringResource(R.plurals.history_metric_brisk_day, share, share),
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin),
        track = {
            MetricTrack(
                value = detail.briskMinutes.toFloat(),
                range = 0f..share.toFloat(),
                colors = listOf(
                    if (detail.briskMinutes >= share) PassoTheme.colors.goal else MaterialTheme.colorScheme.primary,
                ),
            )
        },
    )
}

private const val MINUTES_PER_HOUR = 60

private val Outing.endMinute: Int get() = when (this) {
    is Outing.Detected -> walk.endMinute
    is Outing.Planned -> endMinute
}

/**
 * The hours' scale reaches 1,000 steps at least: about ten minutes of walking. The world's
 * anchor, not the data's, so an hour of 200 steps looks like the little it was.
 */
private const val HOUR_SCALE_FLOOR = 1_000
