package com.callbackdev.passo.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.passo.core.designsystem.R
import com.callbackdev.passo.core.designsystem.format.annotated
import com.callbackdev.passo.core.designsystem.format.text
import com.callbackdev.passo.core.designsystem.format.unorphaned
import com.callbackdev.passo.core.domain.format.MeasureFormatter

/**
 * A day's three answers to "how much" (distance, active calories, active minutes), under its
 * sentence, on Today and on a day of History alike: a day reads the same the morning after. One
 * line under the row says what the estimates rest on. Each amount is one node for a screen reader,
 * read with its own meaning, so the shared line is not read again. Three across while each third
 * holds the reader's text size, else one above the other.
 *
 * @param note the line under the row, on what the estimates rest on.
 * @param distanceMeaning the same of the distance alone, as a screen reader says it.
 */
@Composable
fun DayAmounts(
    distanceMeters: Double,
    activeKcal: Double,
    activeMinutes: Int,
    note: String,
    distanceMeaning: String,
    format: MeasureFormatter,
    modifier: Modifier = Modifier,
) {
    val unit = SpanStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal)
    val distance = format.distance(distanceMeters)
    val energy = format.energy(activeKcal)
    val active = format.minutes(activeMinutes)
    val stats = listOf(
        StripStat(
            value = distance.annotated(unit),
            label = stringResource(R.string.day_amount_distance),
            spoken = stringResource(
                R.string.day_amount_spoken,
                stringResource(R.string.day_amount_distance_name),
                distance.text(),
                distanceMeaning,
            ),
        ),
        StripStat(
            value = energy.annotated(unit),
            label = stringResource(R.string.day_amount_calories),
            spoken = stringResource(
                R.string.day_amount_spoken,
                stringResource(R.string.day_amount_calories_name),
                energy.text(),
                stringResource(R.string.day_amount_calories_meaning),
            ),
        ),
        StripStat(
            value = active.annotated(unit),
            label = stringResource(R.string.day_amount_active),
            spoken = stringResource(
                R.string.day_amount_spoken,
                stringResource(R.string.day_amount_active_name),
                active.text(),
                stringResource(R.string.day_amount_active_meaning),
            ),
        ),
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        StatStrip(stats, minShare = MIN_SHARE)
        Text(
            text = note.unorphaned(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).clearAndSetSemantics { },
        )
    }
}

/** A third narrower than this, at the reader's text size, stacks the three amounts. */
private val MIN_SHARE = 96.dp
