package com.callbackdev.passo.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.PassoTheme

/**
 * A number with a range, picked, never typed (the rule for a value with a range): the value
 * large, a step down and a step up on either side for precision, and a slider under it for
 * distance. The caller owns the unit, the step and the rounding; [text] is the value as shown.
 */
@Composable
fun ValueStepper(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    text: String,
    onValueChange: (Float) -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseLabel: String,
    increaseLabel: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StepButton(PassoIcons.Minus, decreaseLabel, onClick = onDecrease, enabled = value > range.start)
            Text(
                text = text,
                style = PassoTheme.type.heroNumber.copy(fontSize = 40.sp, lineHeight = 48.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            StepButton(PassoIcons.Plus, increaseLabel, onClick = onIncrease, enabled = value < range.endInclusive)
        }
        if (caption != null) {
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        // The thumb stands where the caller says, not where the finger left it: the state is told
        // the value at every composition.
        val slider = remember(range) { SliderState(trackRange = range) }
        slider.value = value.coerceIn(range)
        Slider(
            state = slider,
            onValueChange = onValueChange,
            // The accent for the value, a neutral for the rest: Material's default paints the rest
            // in the secondary container, which in the vivid dress is amber beside a blue thumb.
            colors = SliderDefaults.colors(inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest),
            modifier = Modifier.semantics {
                stateDescription = text
                if (caption != null) contentDescription = caption
            },
        )
    }
}

/**
 * A step down or a step up: the one button every stepper of the app steps with, here and where
 * a count is picked in a row of its own. [label] is what it does, for TalkBack.
 */
@Composable
fun StepButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    FilledTonalIconButton(onClick = onClick, enabled = enabled, colors = buttonColors(), modifier = modifier) {
        Icon(icon, contentDescription = label)
    }
}

@Composable
private fun buttonColors() = IconButtonDefaults.filledTonalIconButtonColors(
    containerColor = MaterialTheme.colorScheme.primaryContainer,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
)
