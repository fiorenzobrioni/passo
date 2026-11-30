package com.callbackdev.passo.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * How a widget card's ground is finished (`docs/adr/0005-widgets.md`, owner, 30 Nov 2026): [FLAT],
 * the colour alone, as every card was before and every new card still is; or one of three lights
 * drawn from that colour, on any background the reader picked:
 *
 * - [GLOW], lighter at the upper left and deeper at the lower right: the rule the launcher
 *   icon's ground follows, so the card agrees with the app's icon on the same home screen;
 * - [GLASS], light from above and a thread of light along the top edge, a pane;
 * - [AURORA], two neighbouring hues in the corners at the colour's own lightness, the liveliest:
 *   its colour comes from hue, not light, so the inks keep almost all of their contrast.
 */
enum class WidgetFinish { FLAT, GLOW, GLASS, AURORA }

/**
 * What a finish paints over a card, in the order it is painted: the [base], then a [linear]
 * gradient (its angle read as a page reads one: 180 is top to bottom, 135 upper left to lower
 * right), then a tint in each of two [corners] (an ellipse 95% of the card wide and 130% high,
 * centred on the corner, fading out), then a hairline along one [edge].
 */
data class WidgetGround(
    val base: Color,
    val linear: Linear? = null,
    val corners: Corners? = null,
    val edge: Edge? = null,
) {
    data class Linear(val angleDegrees: Float, val stops: List<Pair<Float, Color>>)

    data class Corners(val topStart: Color, val bottomEnd: Color)

    /** A hairline along the top edge (light, on a dark ground) or the bottom one (dark, on a light ground). */
    data class Edge(val color: Color, val top: Boolean)

    /** Every colour the ground is painted in: what the inks must read on, everywhere. */
    val colors: List<Color>
        get() = listOf(base) + linear?.stops.orEmpty().map { it.second } +
            listOfNotNull(corners?.topStart, corners?.bottomEnd)
}

/**
 * [finish] over [base], the card's ground at full strength, for text set in [inks] as they are
 * drawn (alpha included); null for [WidgetFinish.FLAT], whose card is painted as it always was.
 *
 * Every colour painted keeps every ink at [MIN_INK_CONTRAST] or more: a shade that would go past
 * it is brought back to the last lightness that keeps it. That binds the light side of a finish
 * on a dark card (white on the seven colours has 1 to 6 points of OKLCH lightness to give); the
 * dark side costs a light ink nothing, so the depth is taken there. An empty [inks] binds nothing:
 * a see-through card's ground is the wallpaper, which no rule here can read.
 *
 * Shades move in OKLCH, where a step of lightness looks the same size on every hue, and come back
 * into sRGB by losing chroma, never by changing hue. The light and dark surfaces have almost no
 * hue of their own, so their tints take [appHue], the app's own colour (an OKLCH hue, see
 * [oklchHue]): a white card deepening to grey reads as a shadow, to the app's blue as light.
 */
fun widgetGround(finish: WidgetFinish, base: Color, inks: List<Color>, appHue: Float): WidgetGround? {
    if (finish == WidgetFinish.FLAT) return null
    val shades = Shades(base, inks)
    val neutral = shades.chroma < NEUTRAL_CHROMA
    val lightGround = shades.lightness > 0.5
    val tint = if (lightGround) LIGHT_TINT else DARK_TINT
    return when (finish) {
        WidgetFinish.FLAT -> null

        WidgetFinish.GLOW -> {
            val (light, dark) = if (neutral) {
                shades.at(0.06, appHue, shades.chroma) to shades.at(-0.06, appHue, tint * 0.4)
            } else {
                // A warm colour darkened in place goes brown: it turns a little toward red instead.
                val warm = shades.hue in WARM_HUES
                shades.moved(0.08, chromaTimes = 1.15) to shades.moved(-0.08, if (warm) -10.0 else 0.0, 1.1)
            }
            WidgetGround(base, linear = WidgetGround.Linear(135f, listOf(0f to light, 0.4f to base, 1f to dark)))
        }

        WidgetFinish.GLASS -> WidgetGround(
            base,
            linear = WidgetGround.Linear(
                180f,
                listOf(
                    0f to shades.moved(0.09, chromaTimes = 1.1),
                    0.32f to shades.moved(0.02),
                    0.5f to base,
                    1f to shades.moved(-0.1),
                ),
            ),
            edge = when {
                !neutral -> WidgetGround.Edge(Color.White.copy(alpha = 0.26f), top = true)

                // On a white card a light thread at the top would not show: a dark one at the foot.
                lightGround -> WidgetGround.Edge(Color.Black.copy(alpha = 0.08f), top = false)

                else -> WidgetGround.Edge(Color.White.copy(alpha = 0.14f), top = true)
            },
        )

        WidgetFinish.AURORA -> {
            val (topStart, bottomEnd) = when {
                neutral && lightGround -> shades.at(-0.015, appHue - 25, tint) to shades.at(-0.03, appHue + 35, tint)

                neutral -> shades.at(0.03, appHue - 25, tint) to shades.at(0.0, appHue + 35, tint)

                shades.hue in TURNS_TOWARD_OLIVE -> {
                    // A turn from orange or green could land on yellow-olive, which goes muddy when
                    // dark: these turn away from it, on both sides (green toward teal, ochre toward
                    // amber, terracotta toward crimson).
                    val away = if (shades.hue >= OLIVE) 1.0 else -1.0
                    shades.moved(0.01, away * 14, 1.2) to shades.moved(-0.01, away * 36, 1.2)
                }

                else -> shades.moved(0.01, -24.0, 1.1) to shades.moved(-0.01, 30.0, 1.1)
            }
            WidgetGround(base, corners = WidgetGround.Corners(topStart, bottomEnd))
        }
    }
}

/** The hue of [color] in OKLCH, in degrees from 0 to 360: the app's hue a finish lends a neutral ground. */
fun oklchHue(color: Color): Float = Oklch.of(color).h.toFloat()

/**
 * 4.5:1, WCAG's bar for text and the family's (`ContrastTest`), with room for the 8-bit rounding
 * and the dither of a painted gradient.
 */
const val MIN_INK_CONTRAST: Float = 4.6f

/** WCAG's contrast ratio between two opaque colours. */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

/** Below this OKLCH chroma a ground has no hue worth turning: the light and dark surfaces. The seven colours start at 0.068. */
private const val NEUTRAL_CHROMA = 0.04

/** How much of the app's hue a neutral ground's tints carry, light and dark. */
private const val LIGHT_TINT = 0.06
private const val DARK_TINT = 0.075

private val WARM_HUES = 20.0..130.0
private val TURNS_TOWARD_OLIVE = 7.0..187.0
private const val OLIVE = 97.0

/** The shades of one ground, each kept legible for its inks. */
private class Shades(base: Color, private val inks: List<Color>) {
    private val lch = Oklch.of(base)
    val lightness: Double get() = lch.l
    val chroma: Double get() = lch.c
    val hue: Double get() = lch.h

    // A base that does not carry its own inks (not a case any dress has) binds nothing either.
    private val bound = inks.isNotEmpty() && legible(base)
    private val lightInks = inks.isNotEmpty() && inks.first().compositeOver(base).luminance() > base.luminance()

    fun moved(dL: Double, dH: Double = 0.0, chromaTimes: Double = 1.0): Color = at(dL, hue + dH, chroma * chromaTimes)

    fun at(dL: Double, h: Number, c: Number): Color {
        val hue = h.toDouble()
        val chroma = c.toDouble()
        val target = (lch.l + dL).coerceIn(0.0, 1.0)
        val wanted = Oklch(target, chroma, hue).toColor()
        if (!bound || legible(wanted)) return wanted
        // The nearest lightness that keeps every ink, between the target and the far end where
        // they read for sure (black under light inks, white under dark ones).
        var good = if (lightInks) 0.0 else 1.0
        var bad = target
        repeat(SEARCH_STEPS) {
            val mid = (good + bad) / 2
            if (legible(Oklch(mid, chroma, hue).toColor())) good = mid else bad = mid
        }
        return Oklch(good, chroma, hue).toColor()
    }

    private fun legible(ground: Color): Boolean =
        inks.all { contrastRatio(it.compositeOver(ground), ground) >= MIN_INK_CONTRAST }
}

private const val SEARCH_STEPS = 24

/** A colour in OKLCH (Björn Ottosson, 2020): lightness 0 to 1, chroma, hue in degrees. */
private data class Oklch(val l: Double, val c: Double, val h: Double) {
    /** Back to sRGB at this lightness and hue, chroma lowered until the colour exists there. */
    fun toColor(): Color {
        var rgb = linear(c)
        if (!inGamut(rgb)) {
            var lo = 0.0
            var hi = c
            repeat(SEARCH_STEPS) {
                val mid = (lo + hi) / 2
                if (inGamut(linear(mid))) lo = mid else hi = mid
            }
            rgb = linear(lo)
        }
        return Color(encode(rgb[0]), encode(rgb[1]), encode(rgb[2]))
    }

    private fun linear(chroma: Double): DoubleArray {
        val a = chroma * cos(h * PI / 180)
        val b = chroma * sin(h * PI / 180)
        val long = (l + 0.3963377774 * a + 0.2158037573 * b).pow(3)
        val medium = (l - 0.1055613458 * a - 0.0638541728 * b).pow(3)
        val short = (l - 0.0894841775 * a - 1.2914855480 * b).pow(3)
        return doubleArrayOf(
            4.0767416621 * long - 3.3077115913 * medium + 0.2309699292 * short,
            -1.2684380046 * long + 2.6097574011 * medium - 0.3413193965 * short,
            -0.0041960863 * long - 0.7034186147 * medium + 1.7076147010 * short,
        )
    }

    companion object {
        fun of(color: Color): Oklch {
            val r = decode(color.red)
            val g = decode(color.green)
            val b = decode(color.blue)
            val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
            val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
            val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
            val okL = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s
            val okA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s
            val okB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
            val hue = (atan2(okB, okA) * 180 / PI + 360) % 360
            return Oklch(okL, sqrt(okA * okA + okB * okB), hue)
        }

        private const val GAMUT_SLACK = 1e-6

        private fun inGamut(rgb: DoubleArray): Boolean = rgb.all { it in -GAMUT_SLACK..1 + GAMUT_SLACK }

        private fun decode(v: Float): Double = if (v <= 0.04045f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)

        private fun encode(v: Double): Float {
            val x = v.coerceIn(0.0, 1.0)
            return (if (x <= 0.0031308) 12.92 * x else 1.055 * x.pow(1 / 2.4) - 0.055).toFloat()
        }
    }
}
