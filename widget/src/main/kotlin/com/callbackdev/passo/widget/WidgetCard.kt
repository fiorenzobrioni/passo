package com.callbackdev.passo.widget

import android.app.LocaleManager
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Paint
import android.graphics.text.LineBreaker
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.text.style.TextAppearanceSpan
import android.util.TypedValue
import android.view.View
import androidx.annotation.StyleRes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.LocalAppWidgetOptions
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.callbackdev.passo.core.designsystem.theme.WidgetDress
import com.callbackdev.passo.core.designsystem.theme.WidgetGround
import com.callbackdev.passo.core.designsystem.theme.oklchHue
import com.callbackdev.passo.core.designsystem.theme.widgetCardContainer
import com.callbackdev.passo.core.designsystem.theme.widgetDress
import com.callbackdev.passo.core.designsystem.theme.widgetGround
import com.callbackdev.passo.core.domain.widget.CountingState
import com.callbackdev.passo.core.model.UserSettings
import com.callbackdev.passo.core.tracking.AppDoors
import com.callbackdev.passo.core.tracking.SessionControl
import com.callbackdev.passo.core.tracking.TrackingControl
import com.callbackdev.passo.core.tracking.openingToday
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

/*
 * The widgets' side of the design system (`docs/adr/0005-widgets.md`): the launcher's corner, the same insets, the same grounds and the same inks, the same type scale; the
 * system face, because a launcher draws `RemoteViews` in it whatever the app's own setting is.
 */

/** The dress a card writes in: the reader's palette, or the wallpaper's schemes when they asked. */
fun widgetDressFor(context: Context, settings: UserSettings): WidgetDress = if (settings.dynamicColor) {
    widgetDress(settings.palette, dynamicLightColorScheme(context), dynamicDarkColorScheme(context))
} else {
    widgetDress(settings.palette)
}

/**
 * The inks and marks a card draws with, resolved once for the ground it really has.
 *
 * @property accent the ring's arc and the current hour's bar.
 * @property track the ring's track and the hours still to come: the ink, faint, so it reads on
 *   any ground, a see-through card over a wallpaper included.
 * @property goal a met goal, the pass ink for this ground.
 * @property opaque whether the card is its own ground (solid enough for its inks to trust it): a
 *   mark that crosses the arc cuts a gap the ground shows through; on a see-through card, whose
 *   ground is the wallpaper, it does not.
 */
data class WidgetPalette(
    val primary: Color,
    val secondary: Color,
    val attention: Color,
    val accent: Color,
    val track: Color,
    val goal: Color,
    val opaque: Boolean,
    val darkGround: Boolean,
) {
    val primaryInk: ColorProvider get() = ColorProvider(primary)
    val secondaryInk: ColorProvider get() = ColorProvider(secondary)
    val attentionInk: ColorProvider get() = ColorProvider(attention)
}

/** [widgetInk]'s answer, dressed in the colours it names. */
fun widgetPalette(context: Context, look: WidgetLook, dress: WidgetDress): WidgetPalette {
    val night = isNight(context)
    val delegates = look.background == WidgetBackground.SYSTEM || look.background == WidgetBackground.COLOR
    val bright = look.opacityPct < INK_TRUST_FLOOR_PCT && delegates && wallpaperWantsDarkInk(context)
    val ink = widgetInk(look.background, look.opacityPct, night, bright)
    val solid = look.opacityPct >= INK_TRUST_FLOOR_PCT
    val (primary, secondary, attention) = cardInks(ink, dress)
    return when (ink) {
        WidgetInk.OVER_COLOR -> WidgetPalette(
            primary = primary,
            secondary = secondary,
            attention = attention,
            accent = Color.White,
            track = Color.White.copy(alpha = TRACK_ALPHA),
            goal = dress.darkColors.goal,
            opaque = solid,
            darkGround = true,
        )

        WidgetInk.ON_LIGHT, WidgetInk.ON_DARK -> {
            val dark = ink.darkGround
            val scheme = dress.scheme(dark)
            WidgetPalette(
                primary = primary,
                secondary = secondary,
                attention = attention,
                accent = scheme.primary,
                track = scheme.onSurface.copy(alpha = TRACK_ALPHA),
                goal = dress.colors(dark).goal,
                opaque = solid,
                darkGround = dark,
            )
        }
    }
}

/** The three inks [ink] names, in the order a card reads them: the count, the quiet lines, the status. */
private fun cardInks(ink: WidgetInk, dress: WidgetDress): List<Color> = when (ink) {
    WidgetInk.OVER_COLOR -> listOf(
        Color.White,
        Color.White.copy(alpha = QUIET_ALPHA),
        Color.White.copy(alpha = ATTENTION_ALPHA),
    )

    WidgetInk.ON_LIGHT, WidgetInk.ON_DARK -> {
        val scheme = dress.scheme(ink.darkGround)
        listOf(scheme.onSurface, scheme.onSurfaceVariant, dress.colors(ink.darkGround).attention)
    }
}

/** The card's ground at full strength: what [widgetCardFill] thins by the reader's opacity. */
private fun cardGround(look: WidgetLook, dress: WidgetDress, night: Boolean): Color = when (look.background) {
    WidgetBackground.LIGHT -> dress.lightScheme.surface
    WidgetBackground.DARK -> dress.darkScheme.surface
    WidgetBackground.SYSTEM -> dress.scheme(night).surface
    WidgetBackground.COLOR -> widgetCardContainer(look.cardColor)
}

/** The card's fill at the reader's opacity: the ground thins, the ink never does. */
fun widgetCardFill(look: WidgetLook, dress: WidgetDress, night: Boolean): Color =
    cardGround(look, dress, night).copy(alpha = look.opacityPct.coerceIn(0, 100) / 100f)

/**
 * The card's ground with the reader's finish (`docs/adr/0005-widgets.md`, 30 Nov 2026), at full
 * strength, every colour it paints legible under the inks this ground carries when it is solid.
 * Those inks at any opacity: a see-through card may write in others (the wallpaper's say), which
 * no ground can answer for, and a finish computed for them would change its colours as the
 * opacity crosses [INK_TRUST_FLOOR_PCT], under the reader's finger and unlike its tile in the
 * settings. So a finish is one picture, and the opacity only thins it. The light and dark
 * surfaces take the dress's own hue for their tints.
 *
 * Null for a flat card, and for one with no ground left to finish: at no opacity a finish would
 * be bitmaps of nothing, sent at every repaint.
 */
fun widgetFinishedGround(look: WidgetLook, dress: WidgetDress, night: Boolean): WidgetGround? {
    if (look.opacityPct <= 0) return null
    val ink = widgetInk(look.background, FULL_OPACITY_PCT, night, wallpaperCarriesDarkInk = false)
    val appHue = oklchHue(dress.scheme(ink.darkGround).primary)
    return widgetGround(look.finish, cardGround(look, dress, night), cardInks(ink, dress), appHue)
}

/**
 * The phone's night mode at render time. Glance's day/night providers are resolved by the
 * launcher, and a host that flips the card without the words leaves dark ink on a dark card
 * (device report of 3 Sep 2026): every colour here is resolved against one answer.
 */
fun isNight(context: Context): Boolean =
    (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

/**
 * Whether the wallpaper behind a see-through card can carry dark text, by the system's own
 * account ([WallpaperColors.HINT_SUPPORTS_DARK_TEXT]). Read as the affirmative signal it is:
 * dark ink only when the system says the ground is bright, light ink whenever it says nothing.
 */
fun wallpaperWantsDarkInk(context: Context): Boolean {
    val manager = runCatching { WallpaperManager.getInstance(context) }.getOrNull() ?: return false
    val colors = runCatching { manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) }.getOrNull()
        ?: runCatching { manager.getWallpaperColors(WallpaperManager.FLAG_LOCK) }.getOrNull()
        ?: return false
    return colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
}

/**
 * What a tap does: open Today, which holds the day the card shows, wherever the app was left
 * ([AppDoors.EXTRA_OPEN_TODAY]); on a paused card, Today asking to resume, as the card says
 * ([TrackingControl.EXTRA_RESUME]), where its button is; on a card that shows an outing under way
 * ([outingId]), that outing's own page, which holds what the card shows of it and its buttons
 * (Phase 21). The launcher's own intent, so the tap brings back the app's task rather than
 * starting a second one; the extra is what brings the page forward (PLANNING.md §11 Phase 23).
 */
fun widgetTapIntent(context: Context, state: CountingState, outingId: Long? = null): Intent? {
    val resume = state == CountingState.PAUSED
    // As the tile: a paused count's touch is its resume, on Today, whatever else the card shows.
    val outing = outingId.takeIf { !resume }
    return context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        if (resume) putExtra(TrackingControl.EXTRA_RESUME, true)
        if (outing != null) putExtra(SessionControl.EXTRA_OPEN_OUTING, outing) else openingToday()
    }
}

/**
 * The card every widget lives in: the launcher's corner, the ground at the reader's opacity, the
 * insets for what sits against each edge, and one door into the app for the whole card.
 */
@Composable
internal fun WidgetCard(
    model: WidgetModel,
    dress: WidgetDress,
    paddingHorizontal: Dp = WidgetCardPadding,
    paddingVertical: Dp = WidgetCardPadding,
    content: @Composable (WidgetPalette) -> Unit,
) {
    val context = LocalContext.current
    // With the ground, on the theme as it is now: a card drawn across its change would keep the
    // inks of the one before.
    val night = isNight(context)
    val palette = remember(model.look, dress, night) { widgetPalette(context, model.look, dress) }
    val tap = widgetTapIntent(context, model.state, model.session?.id)
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .cornerRadius(WidgetCornerRes)
            .then(if (tap != null) GlanceModifier.clickable(actionStartActivity(tap)) else GlanceModifier),
    ) {
        val ground = remember(model.look, dress, night) { widgetFinishedGround(model.look, dress, night) }
        if (ground == null) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(widgetCardFill(model.look, dress, night))),
            ) {}
        } else {
            FinishedGround(ground, model.look.opacityPct.coerceIn(0, 100) / 100f)
        }
        Box(
            modifier = GlanceModifier.fillMaxSize().padding(horizontal = paddingHorizontal, vertical = paddingVertical),
        ) {
            content(palette)
        }
    }
}

/**
 * A finished ground under the card's content: the ground painted for the size the launcher
 * granted ([GroundPainter]), and the glass's thread on its edge, its two ends as painted and the
 * run between them stretched across the card. The card's corner clips both, as it clips a flat
 * card's colour.
 */
@Composable
private fun FinishedGround(ground: WidgetGround, alpha: Float) {
    val context = LocalContext.current
    val size = LocalSize.current
    val density = context.resources.displayMetrics.density
    val widthPx = (size.width.value * density).roundToInt()
    val heightPx = (size.height.value * density).roundToInt()
    val scale = groundScale(widthPx, heightPx, cardSizesPx(LocalAppWidgetOptions.current, density))
    val bitmap = remember(ground, widthPx, heightPx, alpha, scale) {
        GroundPainter.paintGround(ground, widthPx, heightPx, alpha, scale)
    }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        modifier = GlanceModifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds,
    )
    val edge = ground.edge ?: return
    val radiusPx = context.resources.getDimension(WidgetCornerRes)
    val strokePx = WidgetEdgeStroke.value * density
    val corner = if (edge.top) Alignment.TopStart else Alignment.BottomStart
    if (cardReadsRightToLeft(context)) {
        // A row runs from the right there and would set each end of the thread in the other's
        // corner, turned the wrong way: the whole strip, which reads the same from either side.
        val strip = remember(edge, widthPx, radiusPx, strokePx, alpha) {
            GroundPainter.paintEdge(edge, widthPx, radiusPx, strokePx, alpha)
        }
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = corner) {
            Image(
                provider = ImageProvider(strip),
                contentDescription = null,
                modifier = GlanceModifier.fillMaxWidth().height((strip.height / density).dp),
                contentScale = ContentScale.FillBounds,
            )
        }
        return
    }
    val thread = remember(edge, widthPx, radiusPx, strokePx, alpha) {
        GroundPainter.paintThread(edge, widthPx, radiusPx, strokePx, alpha)
    }
    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = corner) {
        // Each end at its own pixels, so the thread stays as sharp as it was painted.
        val end = GlanceModifier.width((thread.start.width / density).dp).fillMaxHeight()
        Row(modifier = GlanceModifier.fillMaxWidth().height((thread.start.height / density).dp)) {
            Image(
                ImageProvider(thread.start),
                contentDescription = null,
                modifier = end,
                contentScale = ContentScale.FillBounds,
            )
            Image(
                provider = ImageProvider(thread.run),
                contentDescription = null,
                modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                contentScale = ContentScale.FillBounds,
            )
            Image(
                ImageProvider(thread.end),
                contentDescription = null,
                modifier = end,
                contentScale = ContentScale.FillBounds,
            )
        }
    }
}

/**
 * Whether a card may be laid out from the right. Glance composes it in the direction of the
 * app's own language and the launcher inflates it under the phone's: either one reading right
 * to left is enough to carry what reads the same from both sides.
 */
internal fun cardReadsRightToLeft(context: Context): Boolean {
    val phone = runCatching { context.getSystemService(LocaleManager::class.java)?.systemLocales }.getOrNull()
    val rightToLeft = phone?.takeIf { !it.isEmpty }?.get(0)?.let(TextUtils::getLayoutDirectionFromLocale)
    return context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL ||
        rightToLeft == View.LAYOUT_DIRECTION_RTL
}

/**
 * The model this widget draws, re-read inside the composition whenever [WidgetRefresh] ticks.
 * [initial] is what `provideGlance` loaded at revision [loadedAt], so the first frame costs
 * nothing more and only a real change reloads.
 */
@Composable
internal fun rememberWidgetModel(initial: WidgetModel, loadedAt: Long, reload: suspend () -> WidgetModel): WidgetModel {
    val revision by WidgetRefresh.revision.collectAsState()
    val model by produceState(initial, revision) {
        if (revision != loadedAt) value = reload()
    }
    return model
}

/**
 * The card with nothing to count yet, or nowhere to count it: one message, centred on the card,
 * with the tap that fixes it where there is one.
 */
@Composable
internal fun MessageContent(title: String, hint: String?, palette: WidgetPalette) {
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.Start,
    ) {
        Text(
            text = title,
            style = TextStyle(
                color = palette.primaryInk,
                fontSize = WidgetType.BODY.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 2,
        )
        if (hint != null) {
            Text(
                text = hint,
                style = TextStyle(color = palette.secondaryInk, fontSize = WidgetType.LABEL.sp),
                maxLines = 2,
            )
        }
    }
}

/**
 * The footnote that says the count is not moving, on a card with no place for a sentence: the
 * whole phrase where [room] holds it, the word alone where it does not, and the word a little
 * smaller where even it does not (in the freshness ink, on a line no budget may drop, and so
 * never cut either).
 */
@Composable
internal fun StatusFootnote(state: CountingState, palette: WidgetPalette, room: Dp) {
    val context = LocalContext.current
    val long = statusText(context, state) ?: return
    val fits = measureWidgetText(context, long, STATUS_SP, TextWeight.MEDIUM).withSlack() <= room
    val text = if (fits) long else statusText(context, state, short = true) ?: return
    val size = minOf(STATUS_SP, spThatFits(room, textEm(context, text, TextWeight.MEDIUM), fontScale(context)))
    Text(
        text = text,
        style = TextStyle(
            color = palette.attentionInk,
            fontSize = quarterPoint(size).sp,
            fontWeight = FontWeight.Medium,
        ),
        maxLines = 1,
    )
}

/** The locale a card formats in, off the context Glance composes with. */
internal fun Context.widgetLocale(): Locale = resources.configuration.locales[0]

internal fun fontScale(context: Context): Float = context.resources.configuration.fontScale

/**
 * The width one line of text really takes, measured with the face, size and weight the launcher
 * will draw it in: Glance cannot measure, this process can.
 */
internal fun measureWidgetText(
    context: Context,
    text: String,
    sizeSp: Float,
    weight: TextWeight = TextWeight.REGULAR,
): Dp {
    val metrics = context.resources.displayMetrics
    val paint = widgetPaint(context, weight, TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics))
    return (paint.measureText(text) * FACE_MARGIN / metrics.density).dp
}

/**
 * How many lines [text] takes at [width], laid out as a `TextView` would lay it out: measured,
 * where a budget would reserve the most a sentence could take and leave the rest as air.
 */
internal fun measureWidgetLines(context: Context, text: String, sizeSp: Float, width: Dp, weight: TextWeight): Int {
    val metrics = context.resources.displayMetrics
    val widthPx = (width.value * metrics.density / FACE_MARGIN).toInt()
    if (widthPx <= 0 || text.isEmpty()) return if (text.isEmpty()) 0 else Int.MAX_VALUE
    val paint = widgetPaint(context, weight, TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics))
    // A TextView's own breaking: the high-quality strategy, no hyphens.
    return StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
        .setIncludePad(true)
        .setBreakStrategy(LineBreaker.BREAK_STRATEGY_HIGH_QUALITY)
        .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
        .build()
        .lineCount
}

/**
 * The three weights a card sets text in, each with the appearance Glance sets it in
 * (`text_faces.xml`): its weight, in the theme's device-default family.
 */
internal enum class TextWeight(@StyleRes val appearance: Int) {
    REGULAR(R.style.WidgetTextFace_Regular),
    MEDIUM(R.style.WidgetTextFace_Medium),
    BOLD(R.style.WidgetTextFace_Bold),
}

/**
 * A paint in the face the launcher will draw [weight] in, at [sizePx]: the very span Glance
 * puts on a weighted `Text`, applied here. Measured in plain sans-serif instead, a Samsung's
 * SamsungOne came out a tenth wider than budgeted, and the count and the sentence were cut
 * (5 Oct 2026).
 */
internal fun widgetPaint(context: Context, weight: TextWeight, sizePx: Float): TextPaint =
    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        TextAppearanceSpan(context, weight.appearance).updateMeasureState(this)
        textSize = sizePx
    }

/**
 * The largest size at which a figure [em] wide fits [width] whole, the slack a launcher's
 * rounding takes kept out of it. Every hero size takes it last, under its floor too: a smaller
 * number still reads, a cut one does not.
 */
internal fun spThatFits(width: Dp, em: Float, fontScale: Float): Float =
    (width - RowFitSlack).value.coerceAtLeast(0f) / (em * fontScale.coerceAtLeast(0.1f))

/**
 * How much wider than measured a card budgets every line: measured in the launcher's own face
 * now, but a launcher may still set a line a little wider (its hinting, a face substituted for
 * a digit), and a figure cut by a few dp is a figure lost. `WidgetFitTest` draws every form at
 * 5% wider than measured and finds nothing cut.
 */
internal const val FACE_MARGIN = 1.06f

/** A measured width, given the few dp a launcher on another face may want more of. */
internal fun Dp.withSlack(): Dp = this + RowFitSlack

/**
 * The height one line of text occupies in a Glance `Text` (font padding on): about 1.32 em for
 * the system font, times the reader's font scale. An estimate, named as one.
 */
internal fun textLineHeight(fontSizeSp: Float, fontScale: Float): Dp = (fontSizeSp * LINE_BOX_EM * fontScale).dp

/** [textLineHeight] read backwards: the largest size whose line fits [room]. Never negative. */
internal fun textSizeForLine(room: Dp, fontScale: Float): Float =
    (room.value / (LINE_BOX_EM * fontScale.coerceAtLeast(0.1f))).coerceAtLeast(0f)

/** Lines of [sizeSp] that fit in [room], at least 0. */
internal fun linesThatFit(room: Dp, sizeSp: Float, fontScale: Float): Int =
    (room / textLineHeight(sizeSp, fontScale)).toInt().coerceAtLeast(0)

/** Rounds a size down to a quarter of a point, so a number that grows with the card does not jitter. */
internal fun quarterPoint(sp: Float): Float = floor(sp * 4f) / 4f

internal const val LINE_BOX_EM = 1.32f

/**
 * The card's corner: the launcher's own (13 Oct 2026, the family's widget review). It was a fixed
 * 24 dp, and beside the launcher's other widgets (24 dp on stock Android 16, other values where a
 * phone's launcher sets its own) the card could wear a corner of its own. The platform names the
 * radius the home screen gives its widgets, and every card of the family takes it.
 */
internal val WidgetCornerRes = android.R.dimen.system_app_widget_background_radius

/** The glass's thread: one dp, the finest line a launcher draws the same on every density. */
internal val WidgetEdgeStroke = 1.dp

/** The words' inset, and the snug inset of a one-row card. */
internal val WidgetCardPadding = 14.dp
internal val WidgetCardPaddingSnug = 6.dp

/** The air a measured width is given before it is used as one. */
internal val RowFitSlack = 4.dp

/** The household's type: the hero is Bold and sized per form; a fact is 16 sp. */
internal const val FACT_SP = WidgetType.BODY

/** A stale marker is 11 sp; this one carries an action («tap to resume»), so a step up, Medium:
 * the scale's [WidgetType.LABEL] (13 Oct 2026, from 12). */
internal const val STATUS_SP = WidgetType.LABEL

/** A card that is all its own ground: the opacity [widgetFinishedGround] reads a ground's inks at. */
private const val FULL_OPACITY_PCT = 100
private const val QUIET_ALPHA = 0.75f
private const val ATTENTION_ALPHA = 0.85f
private const val TRACK_ALPHA = 0.2f

/**
 * The width of [text] in ems of the system face at [weight]: independent of the density and of
 * the reader's font scale, which the layouts apply themselves.
 */
internal fun textEm(context: Context, text: String, weight: TextWeight): Float =
    widgetPaint(context, weight, EM_PROBE_PX).measureText(text) * FACE_MARGIN / EM_PROBE_PX

private const val EM_PROBE_PX = 100f

/**
 * The band of empty leading a block of words carries above its capitals, so the ring beside it
 * can balance the same band underneath (centre a block against a drawing and the drawing reads
 * high by half that band).
 */
internal fun textInkBalance(fontSizeSp: Float, fontScale: Float): Dp = (fontSizeSp * LEADING_ABOVE_CAPS * fontScale).dp

private const val LEADING_ABOVE_CAPS = 0.24f

/**
 * The narrowest width at which [text] still takes the lines it takes at [width]: a sentence set
 * at that width breaks into lines of even length rather than a full line and an orphan
 * («1,484 steps ahead of / usual»). What `TextView`'s balanced break strategy would do, which a
 * `RemoteViews` cannot ask for. [width] itself when the text fits one line or is cut anyway.
 */
internal fun balancedWidth(
    context: Context,
    text: String,
    sizeSp: Float,
    width: Dp,
    weight: TextWeight,
    maxLines: Int,
): Dp {
    val lines = measureWidgetLines(context, text, sizeSp, width, weight)
    if (lines < 2 || lines > maxLines) return width
    var low = width / 2
    var high = width
    while (high - low > 1.dp) {
        val mid = (low + high) / 2
        if (measureWidgetLines(context, text, sizeSp, mid, weight) == lines) high = mid else low = mid
    }
    return minOf(width, high + RowFitSlack)
}
