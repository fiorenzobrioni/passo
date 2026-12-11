package com.callbackdev.passo.widget.config

import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import com.callbackdev.passo.core.designsystem.components.GroupDivider
import com.callbackdev.passo.core.designsystem.components.GroupHeader
import com.callbackdev.passo.core.designsystem.components.SettingsGroup
import com.callbackdev.passo.core.designsystem.components.SwitchRow
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.WidgetCardColor
import com.callbackdev.passo.core.designsystem.theme.WidgetFinish
import com.callbackdev.passo.core.designsystem.theme.WidgetGround
import com.callbackdev.passo.core.designsystem.theme.padding
import com.callbackdev.passo.core.designsystem.theme.pageGutter
import com.callbackdev.passo.core.designsystem.theme.widgetCardContainer
import com.callbackdev.passo.widget.GroundPainter
import com.callbackdev.passo.widget.R
import com.callbackdev.passo.widget.WidgetArrangement
import com.callbackdev.passo.widget.WidgetBackground
import com.callbackdev.passo.widget.WidgetEdgeStroke
import com.callbackdev.passo.widget.WidgetKind
import com.callbackdev.passo.widget.WidgetLook
import com.callbackdev.passo.widget.WidgetModel
import com.callbackdev.passo.widget.WidgetPanel
import com.callbackdev.passo.widget.isNight
import com.callbackdev.passo.widget.widgetCardFill
import com.callbackdev.passo.widget.widgetDressFor
import com.callbackdev.passo.widget.widgetFinishedGround
import kotlin.math.roundToInt

/** Tags for the tests. */
object WidgetConfigTags {
    const val LIST = "widget_config_list"
}

/**
 * One widget's settings, reached from the launcher's reconfigure flow: the card at the top, at the sizes
 * it can be given; then what it is painted on and how solid; then what it carries. Every choice
 * is saved as it is made and repaints this one card; «Reset this widget» puts the card back as it
 * was placed, «Done» only closes the door.
 *
 * Only the switches that change something on [kind] are offered: a switch that changes nothing
 * is the screen lying about the card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetConfigScreen(
    kind: WidgetKind,
    look: WidgetLook,
    model: WidgetModel?,
    placed: DpSize?,
    onLook: (WidgetLook) -> Unit,
    onOpacityDrag: (Int) -> Unit,
    onOpacityDone: () -> Unit,
    onDone: () -> Unit,
) {
    val gutter = pageGutter(sideInsets = false)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.widget_config_title)) },
                windowInsets = TopAppBarDefaults.windowInsets.add(gutter.asInsets()),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(gutter)
                .padding(bottom = 24.dp)
                .testTag(WidgetConfigTags.LIST),
        ) {
            WidgetPreviewSection(kind, model?.copy(look = look), placed)

            GroupHeader(stringResource(R.string.widget_config_background))
            SettingsGroup {
                BackgroundChoices(look, model, onLook)
                GroupDivider()
                OpacityRow(look.opacityPct, onOpacityDrag, onOpacityDone)
            }

            GroupHeader(stringResource(R.string.widget_config_finish))
            SettingsGroup {
                FinishChoices(look, model, onLook)
            }

            GroupHeader(stringResource(R.string.widget_config_content))
            SettingsGroup {
                SwitchRow(
                    label = stringResource(R.string.widget_config_show_sentence),
                    note = stringResource(R.string.widget_config_show_sentence_note),
                    checked = look.showSentence,
                    onChange = { onLook(look.copy(showSentence = it)) },
                )
                when (kind) {
                    WidgetKind.GLANCE -> {
                        GroupDivider()
                        SwitchRow(
                            label = stringResource(R.string.widget_config_show_hours),
                            note = stringResource(R.string.widget_config_show_hours_note),
                            checked = look.showHours,
                            onChange = { onLook(look.copy(showHours = it)) },
                        )
                    }

                    WidgetKind.WORDS -> {
                        GroupDivider()
                        SwitchRow(
                            label = stringResource(R.string.widget_config_show_goal),
                            note = stringResource(R.string.widget_config_show_goal_note),
                            checked = look.showGoal,
                            onChange = { onLook(look.copy(showGoal = it)) },
                        )
                        GroupDivider()
                        SwitchRow(
                            label = stringResource(R.string.widget_config_show_metrics),
                            note = stringResource(R.string.widget_config_show_metrics_note),
                            checked = look.showMetrics,
                            onChange = { onLook(look.copy(showMetrics = it)) },
                        )
                        GroupDivider()
                        SwitchRow(
                            label = stringResource(R.string.widget_config_show_details),
                            note = stringResource(R.string.widget_config_show_details_note),
                            checked = look.showDetails,
                            onChange = { onLook(look.copy(showDetails = it)) },
                        )
                    }
                }
            }

            // What the bars show, once there are bars: today hour by hour, or the last seven days.
            if (kind == WidgetKind.GLANCE && look.showHours) {
                GroupHeader(stringResource(R.string.widget_config_panel))
                SettingsGroup {
                    Column(Modifier.selectableGroup()) {
                        listOf(
                            WidgetPanel.HOURS to R.string.widget_panel_hours,
                            WidgetPanel.WEEK to R.string.widget_panel_week,
                        ).forEach { (panel, label) ->
                            ChoiceRow(
                                label = stringResource(label),
                                selected = look.panel == panel,
                                onPick = { onLook(look.copy(panel = panel)) },
                            )
                        }
                    }
                }
            }

            if (kind == WidgetKind.GLANCE) {
                GroupHeader(stringResource(R.string.widget_config_arrangement))
                SettingsGroup {
                    Column(Modifier.selectableGroup()) {
                        listOf(
                            WidgetArrangement.RING_START to R.string.widget_arrangement_ring_start,
                            WidgetArrangement.RING_END to R.string.widget_arrangement_ring_end,
                        ).forEach { (arrangement, label) ->
                            ChoiceRow(
                                label = stringResource(label),
                                selected = look.arrangement == arrangement,
                                onPick = { onLook(look.copy(arrangement = arrangement)) },
                            )
                        }
                    }
                }
            }

            // The one control that undoes the others: outlined, in the error colour, at the foot.
            OutlinedButton(
                onClick = { onLook(WidgetLook()) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 24.dp),
            ) {
                Text(stringResource(R.string.widget_config_reset))
            }
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
            ) {
                Text(stringResource(R.string.widget_config_done))
            }
        }
    }
}

/** What the background question offers, in order. Every [WidgetBackground] has its row. */
internal val WidgetBackgroundChoices: List<Pair<WidgetBackground, Int>> = listOf(
    WidgetBackground.LIGHT to R.string.widget_bg_light,
    WidgetBackground.DARK to R.string.widget_bg_dark,
    WidgetBackground.SYSTEM to R.string.widget_bg_system,
    WidgetBackground.COLOR to R.string.widget_bg_color,
)

/** The finishes, from the quietest to the liveliest. Every [WidgetFinish] has its row. */
internal val WidgetFinishChoices: List<Pair<WidgetFinish, Int>> = listOf(
    WidgetFinish.FLAT to R.string.widget_finish_flat,
    WidgetFinish.GLOW to R.string.widget_finish_glow,
    WidgetFinish.GLASS to R.string.widget_finish_glass,
    WidgetFinish.AURORA to R.string.widget_finish_aurora,
)

/** The seven, in their order. Every [WidgetCardColor] has its swatch. */
internal val WidgetCardColorChoices: List<Pair<WidgetCardColor, Int>> = listOf(
    WidgetCardColor.BLUE to R.string.widget_color_blue,
    WidgetCardColor.AZURE to R.string.widget_color_azure,
    WidgetCardColor.GREEN to R.string.widget_color_green,
    WidgetCardColor.TEAL to R.string.widget_color_teal,
    WidgetCardColor.PLUM to R.string.widget_color_plum,
    WidgetCardColor.CLAY to R.string.widget_color_clay,
    WidgetCardColor.OCHRE to R.string.widget_color_ochre,
)

/**
 * What kind of card, each row with a swatch of the ground it paints; and, once «A colour» is
 * picked, which colour, as a strip of swatches with the chosen one's name under it (a swatch is
 * never the only label).
 */
@Composable
private fun BackgroundChoices(look: WidgetLook, model: WidgetModel?, onLook: (WidgetLook) -> Unit) {
    val context = LocalContext.current
    val settings = model?.settings ?: com.callbackdev.passo.core.model.UserSettings()
    val dress = widgetDressFor(context, settings)
    val night = isNight(context)
    Column(Modifier.selectableGroup()) {
        WidgetBackgroundChoices.forEach { (background, label) ->
            ChoiceRow(
                label = stringResource(label),
                selected = look.background == background,
                onPick = { onLook(look.copy(background = background)) },
            ) {
                val swatch = Modifier
                    .size(width = 44.dp, height = 30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                val full = look.copy(background = background, opacityPct = 100)
                if (background == WidgetBackground.SYSTEM) {
                    // The phone's choice, drawn as both of its answers on a diagonal.
                    Canvas(swatch) {
                        drawRect(dress.lightScheme.surface)
                        drawPath(
                            Path().apply {
                                moveTo(size.width, 0f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            },
                            dress.darkScheme.surface,
                        )
                    }
                } else {
                    Box(swatch.background(widgetCardFill(full, dress, night)))
                }
            }
        }
    }
    if (look.background == WidgetBackground.COLOR) {
        ColorSwatches(look.cardColor, start = 10.dp, end = 2.dp) { onLook(look.copy(cardColor = it)) }
    }
}

/**
 * Flat, or one of the three lights over whichever ground was picked (`docs/adr/0005-widgets.md`,
 * decision 16), as four tiles side by side, each this card's own ground so finished and large
 * enough to show it (owner, 1 Dec 2026: at a swatch's size the four "seem almost the same"), the
 * name under each. Four to a row where a tile keeps its width at the reader's text size, else two
 * over two.
 */
@Composable
private fun FinishChoices(look: WidgetLook, model: WidgetModel?, onLook: (WidgetLook) -> Unit) {
    val context = LocalContext.current
    val settings = model?.settings ?: com.callbackdev.passo.core.model.UserSettings()
    val dress = widgetDressFor(context, settings)
    val night = isNight(context)
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.padding(horizontal = FinishGroupInset, vertical = FinishGroupInset)) {
        val perRow = finishTilesPerRow(WidgetFinishChoices.size, maxWidth, density.fontScale)
        val tileWidth = (maxWidth - FinishTileGap * (perRow - 1)) / perRow
        val pictureSize = DpSize(tileWidth - FinishTileRing * 2, FinishTileHeight)
        // Rows of equal weights, so rounding can never push the last tile onto a line of its own.
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(FinishTileGap)) {
            WidgetFinishChoices.chunked(perRow).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(FinishTileGap)) {
                    row.forEach { (finish, label) ->
                        val chosen = look.finish == finish
                        // The finish itself, whole: a tile does not thin with the card's opacity.
                        val shown = look.copy(finish = finish, opacityPct = 100)
                        // Keyed by what is painted, not by the dress: the wallpaper's schemes are
                        // new objects at every composition, and would repaint all four each time.
                        val ground = widgetFinishedGround(shown, dress, night)
                        val fill = widgetCardFill(shown, dress, night)
                        val picture = remember(ground, fill, density.density, pictureSize) {
                            finishSwatch(ground, fill, density.density, pictureSize)
                        }
                        FinishTile(picture, stringResource(label), chosen, Modifier.weight(1f)) {
                            onLook(look.copy(finish = finish))
                        }
                    }
                }
            }
        }
    }
}

/** One finish: its picture in a ring (the chosen one's in the accent) and its name under it. */
@Composable
private fun FinishTile(picture: ImageBitmap, label: String, chosen: Boolean, modifier: Modifier, onPick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(FinishTileCorner + FinishTileRing))
            .selectable(selected = chosen, onClick = onPick, role = Role.RadioButton)
            .padding(bottom = 4.dp),
    ) {
        Image(
            bitmap = picture,
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (chosen) 2.dp else 1.dp,
                    color = if (chosen) scheme.primary else scheme.outlineVariant,
                    shape = RoundedCornerShape(FinishTileCorner + FinishTileRing),
                )
                .padding(FinishTileRing)
                .height(FinishTileHeight)
                .clip(RoundedCornerShape(FinishTileCorner)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (chosen) FontWeight.Medium else FontWeight.Normal,
            color = if (chosen) scheme.primary else scheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

/**
 * A tile's picture at [size]: [ground], painted by the same painter as the card's, thread
 * included; or [fill] alone, the flat card.
 */
private fun finishSwatch(ground: WidgetGround?, fill: Color, density: Float, size: DpSize): ImageBitmap {
    val w = (size.width.value * density).roundToInt().coerceAtLeast(1)
    val h = (size.height.value * density).roundToInt().coerceAtLeast(1)
    val bitmap = createBitmap(w, h)
    val canvas = android.graphics.Canvas(bitmap)
    if (ground == null) {
        canvas.drawColor(fill.toArgb())
    } else {
        val painted = GroundPainter.paintGround(ground, w, h, 1f)
        canvas.drawBitmap(painted, null, Rect(0, 0, w, h), Paint(Paint.FILTER_BITMAP_FLAG))
        ground.edge?.let { edge ->
            val strip = GroundPainter.paintEdge(
                edge,
                w,
                FinishTileCorner.value * density,
                WidgetEdgeStroke.value * density,
                1f,
            )
            canvas.drawBitmap(strip, 0f, if (edge.top) 0f else (h - strip.height).toFloat(), null)
        }
    }
    return bitmap.asImageBitmap()
}

private val FinishTileHeight = 52.dp
private val FinishTileCorner = 12.dp

/** The ring a tile wears: the chosen one's border, and the air between it and the picture. */
private val FinishTileRing = 3.dp
private val FinishTileGap = 8.dp

/** The air between the group's edge and its tiles, on every side. */
private val FinishGroupInset = 12.dp

/**
 * The narrowest a tile may be at the default text size before the four go two over two: room for
 * the longest name with air on both sides, and the 70 dp a 360 dp phone, the narrowest in use,
 * leaves each of four.
 */
private val FinishTileMinWidth = 64.dp

/**
 * How many of [count] finishes stand in a row [width] wide: all of them where each keeps
 * [FinishTileMinWidth] at the reader's text size ([fontScale]), else two, so that four are two
 * over two and never three and one.
 */
internal fun finishTilesPerRow(count: Int, width: Dp, fontScale: Float): Int {
    val each = (width - FinishTileGap * (count - 1)) / count
    return if (each >= FinishTileMinWidth * fontScale) count else 2
}

@Composable
private fun ColorSwatches(selected: WidgetCardColor, start: Dp, end: Dp, onPick: (WidgetCardColor) -> Unit) {
    Column(modifier = Modifier.padding(start = start, end = end, bottom = 12.dp)) {
        // Each colour is a 48dp target around its 36dp disc (the chosen one's included), side by
        // side: the gaps between the discs are the targets' own. The strip starts under the radio
        // buttons, so the first disc lines up with them and seven fit one row from a 384dp phone;
        // where they do not (a 360dp phone, a larger display size), the rows are balanced, four
        // over three, never one alone.
        BoxWithConstraints {
            FlowRow(
                maxItemsInEachRow = swatchesPerRow(WidgetCardColorChoices.size, maxWidth),
                modifier = Modifier.selectableGroup(),
            ) {
                WidgetCardColorChoices.forEach { (color, label) ->
                    val chosen = color == selected
                    val name = stringResource(label)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .selectable(selected = chosen, onClick = { onPick(color) }, role = Role.RadioButton)
                            .semantics { contentDescription = name },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (chosen) 2.dp else 0.dp,
                                    color = if (chosen) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .padding(if (chosen) 4.dp else 0.dp)
                                .clip(CircleShape)
                                .background(widgetCardContainer(color)),
                        ) {
                            if (chosen) {
                                // Every card colour is a dark ground under white ink.
                                Icon(
                                    PassoIcons.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        Text(
            text = stringResource(WidgetCardColorChoices.first { it.first == selected }.second),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun ChoiceRow(
    label: String,
    selected: Boolean,
    onPick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            // A finger's 48dp even for a label on one line, which the padding alone left at 46.
            .heightIn(min = 48.dp)
            .selectable(selected = selected, onClick = onPick, role = Role.RadioButton)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        trailing?.invoke()
    }
}

/** How solid the card is: the name and the value on one line, the slider under them, in steps of 5%. */
@Composable
private fun OpacityRow(pct: Int, onChange: (Int) -> Unit, onDone: () -> Unit) {
    // The thumb stands where the settings say: the state is told the value at every composition.
    val slider = remember { SliderState(steps = 19, trackRange = 0f..100f) }
    slider.value = pct.toFloat()
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.widget_config_opacity),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = when (pct) {
                    100 -> stringResource(R.string.widget_opacity_full)
                    0 -> stringResource(R.string.widget_opacity_transparent)
                    else -> stringResource(R.string.widget_opacity_percent, pct)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            state = slider,
            onValueChange = { raw -> onChange((raw / 5f).roundToInt() * 5) },
            onValueChangeFinished = onDone,
        )
    }
}

/** A swatch's touch target: the 48dp a finger needs, never less to fit one more. */
private val SwatchTarget = 48.dp

/**
 * How many swatches a row of the colour strip holds: all of them where they fit, and where they
 * do not, as few rows as they need, balanced, so the strip never leaves one colour alone under
 * the rest.
 */
internal fun swatchesPerRow(count: Int, width: Dp): Int {
    val fits = (width / SwatchTarget).toInt().coerceIn(1, count.coerceAtLeast(1))
    val rows = (count + fits - 1) / fits
    return (count + rows - 1) / rows
}
