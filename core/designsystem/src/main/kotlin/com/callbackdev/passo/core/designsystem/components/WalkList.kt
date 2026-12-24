package com.callbackdev.passo.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.callbackdev.passo.core.designsystem.R
import com.callbackdev.passo.core.designsystem.format.clockTime
import com.callbackdev.passo.core.designsystem.format.sessionGoalDescription
import com.callbackdev.passo.core.designsystem.format.sessionName
import com.callbackdev.passo.core.designsystem.format.sessionOutcome
import com.callbackdev.passo.core.designsystem.format.sessionZone
import com.callbackdev.passo.core.designsystem.format.text
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.domain.routes.DistanceKind
import com.callbackdev.passo.core.domain.routes.distanceKind
import com.callbackdev.passo.core.domain.sessions.Outing
import com.callbackdev.passo.core.domain.today.MINUTES_PER_DAY
import com.callbackdev.passo.core.domain.walks.Walk
import com.callbackdev.passo.core.domain.walks.WalkType
import kotlin.math.roundToInt

/**
 * The walks of a day, one row each (VISION.md, automatic walk detection): what it was and when,
 * how long it lasted, then its steps, distance, cadence and calories, the estimates as the rest
 * of the app computes them. Each row is one node for a screen reader. Rows only: the caller puts
 * them on their ground.
 */
@Composable
fun WalkList(walks: List<Walk>, format: MeasureFormatter, modifier: Modifier = Modifier) {
    Column(modifier) {
        walks.forEachIndexed { index, walk ->
            if (index > 0) GroupDivider()
            WalkRow(walk, format)
        }
    }
}

/**
 * A day's walks and outings in one list, by start (PLANNING.md §11 Phase 10): an outing stands in
 * for the walk found in its minutes, with its goal and what came of it.
 *
 * @param onOpen an outing's row opens its own page (Phase 16), by its id; null where there is
 *   no page to open it on. A walk found in the steps has none: its row says all there is.
 */
@Composable
fun OutingList(
    outings: List<Outing>,
    format: MeasureFormatter,
    modifier: Modifier = Modifier,
    onOpen: ((Long) -> Unit)? = null,
) {
    // Where a row is a door, with its chevron at its end, every row keeps that end free: the
    // lengths of the day's walks then stand in one column, the outing's with the rest.
    val doors = onOpen != null && outings.any { it is Outing.Planned }
    Column(modifier) {
        outings.forEachIndexed { index, outing ->
            if (index > 0) GroupDivider()
            when (outing) {
                is Outing.Detected -> WalkRow(outing.walk, format, keepEndFree = doors)
                is Outing.Planned -> SessionRow(outing, format, onOpen)
            }
        }
    }
}

@Composable
private fun SessionRow(outing: Outing.Planned, format: MeasureFormatter, onOpen: ((Long) -> Unit)?) {
    val session = outing.session
    val res = LocalResources.current
    val name = res.sessionName(session)
    val from = clockTime(outing.startMinute)
    val to = clockTime(outing.endMinute.coerceAtMost(MINUTES_PER_DAY - 1))
    val length = duration(outing.endMinute - outing.startMinute)
    val outcome = res.sessionOutcome(session, format)
    // An interval outing says how its fast intervals went with its sets (Phase 13).
    val goal = listOfNotNull(
        res.sessionGoalDescription(session, format),
        session.intervals?.let { res.sessionZone(session, format) },
    ).joinToString(" · ")
    val steps = pluralStringResource(R.plurals.walk_steps, session.totals.steps, format.steps(session.totals.steps))
    val distance = format.distance(session.totals.distanceMeters).text()
    val movingMinutes = session.totals.movingMillis / MILLIS_PER_MINUTE.toDouble()
    val cadence = if (movingMinutes >=
        1
    ) {
        format.cadence((session.totals.steps / movingMinutes).roundToInt()).text()
    } else {
        null
    }
    val energy = format.energy(session.totals.activeKcal).text()
    // An outing measured with GPS says so of its distance (docs/adr/0016-location.md, decision
    // 6): the one figure of the row that is not an estimate, with the satellites' mark before it.
    val measured = session.distanceKind() == DistanceKind.MEASURED
    val distanceSaid = if (measured) stringResource(R.string.session_row_measured, distance) else distance
    val figures = listOfNotNull(steps, distanceSaid, cadence, energy).joinToString("  ·  ")
    val spoken = stringResource(R.string.session_spoken, name, from, to, outcome, goal, figures)
    val counted = figureLine(steps, cadence)
    val estimated = if (measured) {
        figureLine(distanceSaid, stringResource(R.string.walk_estimates, energy))
    } else {
        stringResource(R.string.walk_estimates, figureLine(distance, energy))
    }
    val reached = session.reached
    val open = stringResource(R.string.session_card_open)
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onOpen != null) Modifier.clickable { onOpen(session.id) } else Modifier)
            .clearAndSetSemantics {
                contentDescription = spoken
                if (onOpen != null) {
                    role = Role.Button
                    onClick(label = open) {
                        onOpen(session.id)
                        true
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Surface(
            color = if (reached) PassoTheme.colors.goalContainer else MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = sessionIcon(session.intensity, session.goalKind),
                    contentDescription = null,
                    tint = if (reached) PassoTheme.colors.goal else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            // The length goes under the times when the two do not fit one line (large text),
            // rather than breaking a time in two.
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.walk_time_range, from.unbroken(), to.unbroken()),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                    text = length,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.primary,
            )
            // What came of it on a line of its own: beside the name, «Goal reached» broke in two
            // on a phone's width.
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (reached) {
                    Icon(
                        PassoIcons.Check,
                        contentDescription = null,
                        tint = PassoTheme.colors.goal,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = outcome,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (reached) PassoTheme.colors.goal else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = goal,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Figures(counted, estimated, measured)
        }
        // A row that opens a page wears the chevron every other door on these pages wears
        // (PLANNING.md §11 Phase 23); a walk found in the steps opens nothing, and wears none.
        if (onOpen != null) {
            Icon(
                PassoIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically).size(ChevronSize),
            )
        }
    }
}

/**
 * A walk found in the steps: its row says all there is, and opens nothing.
 *
 * @param keepEndFree leave the room an outing's chevron takes, beside an outing's row that has one.
 */
@Composable
private fun WalkRow(walk: Walk, format: MeasureFormatter, keepEndFree: Boolean = false) {
    val kind = walkTypeLabel(walk.type)
    val from = clockTime(walk.startMinute)
    val to = clockTime(walk.endMinute)
    val length = duration(walk.minutes)
    val steps = pluralStringResource(R.plurals.walk_steps, walk.steps, format.steps(walk.steps))
    val distance = format.distance(walk.distanceMeters).text()
    val cadence = format.cadence(walk.averageCadence).text()
    val energy = format.energy(walk.activeKcal).text()
    val spoken = stringResource(R.string.walk_spoken, kind, from, to, length, steps, distance, cadence, energy)
    val counted = figureLine(steps, cadence)
    val estimated = stringResource(R.string.walk_estimates, figureLine(distance, energy))
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = spoken }
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (walk.type == WalkType.WALK) PassoIcons.Walk else PassoIcons.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            // The length goes under the times when the two do not fit one line (large text),
            // rather than breaking a time in two.
            FlowRow(
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.walk_time_range, from.unbroken(), to.unbroken()),
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(
                    text = length,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // A plain walk goes unnamed: the list's title says what they are, and the mark; a run
            // or a mix is the news.
            if (walk.type != WalkType.WALK) {
                Text(
                    text = kind,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            Figures(counted, estimated)
        }
        if (keepEndFree) Spacer(Modifier.size(ChevronSize))
    }
}

/** Material's icon size: an outing's chevron, and the room a walk's row keeps beside it. */
private val ChevronSize = 24.dp

/**
 * A row's figures on two lines that never change places: what was counted (the steps, the
 * cadence), then what is estimated from it (the distance, the calories), with the sign Today
 * sets before its estimates. Four on one line broke wherever the width ran out, «108 steps/»
 * from its «min».
 *
 * @param measured the second line opens with a distance measured with GPS: the satellites' mark
 *   stands before it, quiet, in the line's own ink.
 */
@Composable
private fun Figures(counted: String, estimated: String, measured: Boolean = false) {
    val style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum")
    Text(counted, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (measured) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                PassoIcons.Gps,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                // On the first line's height: where the figures wrap, the mark stays with the distance.
                modifier = Modifier.padding(top = 3.dp).size(14.dp),
            )
            Text(estimated, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        Text(estimated, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Figures on a line, each one held together: a line too long breaks between two, never inside one. */
private fun figureLine(vararg figures: String?): String =
    figures.filterNotNull().joinToString("  ·  ") { it.unbroken().replace("/", "/\u2060") }

@Composable
fun walkTypeLabel(type: WalkType): String = stringResource(
    when (type) {
        WalkType.WALK -> R.string.walk_type_walk
        WalkType.RUN -> R.string.walk_type_run
        WalkType.MIXED -> R.string.walk_type_mixed
    },
)

private const val MILLIS_PER_MINUTE = 60_000L

/** A length of time: «35 minutes», «1 h 20 min», «2 h». */
@Composable
fun duration(minutes: Int): String = when {
    minutes < 60 -> pluralStringResource(R.plurals.duration_minutes, minutes, minutes)
    minutes % 60 == 0 -> stringResource(R.string.duration_hours, minutes / 60)
    else -> stringResource(R.string.duration_hours_minutes, minutes / 60, minutes % 60)
}

/** A time that never breaks between its number and its «PM»: a long line breaks after the dash. */
private fun String.unbroken(): String = replace(' ', '\u00A0').replace('\u202F', '\u00A0')
