package com.callbackdev.passo.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.callbackdev.passo.core.designsystem.theme.WidgetCardColor
import com.callbackdev.passo.core.designsystem.theme.WidgetFinish
import com.callbackdev.passo.core.designsystem.theme.contrastRatio
import com.callbackdev.passo.core.designsystem.theme.oklchHue
import com.callbackdev.passo.core.designsystem.theme.paletteFor
import com.callbackdev.passo.core.designsystem.theme.widgetCardContainer
import com.callbackdev.passo.core.designsystem.theme.widgetGround
import com.callbackdev.passo.core.model.AppPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * The widget card's finishes (`docs/adr/0005-widgets.md`, 30 Nov 2026): a light drawn from the
 * card's own colour may move it anywhere except under its inks' contrast, it must be seen (the
 * first draft of the light, 30 Nov 2026, could not be told from the flat card), and its turns of
 * hue stay off yellow-olive, which goes muddy when dark.
 */
class WidgetFinishTest {
    private val finishes = WidgetFinish.entries - WidgetFinish.FLAT

    /** The white inks a card colour carries: the count, the quiet lines at 75%, the status at 85%. */
    private val whiteInks = listOf(Color.White, Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.85f))

    private class Ground(val name: String, val base: Color, val inks: List<Color>, val appHue: Float)

    private val colourGrounds = WidgetCardColor.entries.map { color ->
        Ground(
            "$color",
            widgetCardContainer(color),
            whiteInks,
            oklchHue(paletteFor(AppPalette.VIVID).darkScheme.primary),
        )
    }

    private val surfaceGrounds = AppPalette.entries.flatMap { palette ->
        listOf(false, true).map { dark ->
            val dress = paletteFor(palette)
            val scheme = dress.scheme(dark)
            Ground(
                "$palette ${if (dark) "dark" else "light"} surface",
                scheme.surface,
                listOf(scheme.onSurface, scheme.onSurfaceVariant, dress.colors(dark).attention),
                oklchHue(scheme.primary),
            )
        }
    }

    @Test
    fun `a flat card is painted as it always was`() {
        assertNull(widgetGround(WidgetFinish.FLAT, widgetCardContainer(WidgetCardColor.GREEN), whiteInks, 260f))
    }

    @Test
    fun `every ink reads on every colour a finish paints, on every ground`() {
        for (ground in colourGrounds + surfaceGrounds) {
            for (finish in finishes) {
                val painted = requireNotNull(widgetGround(finish, ground.base, ground.inks, ground.appHue))
                for (color in painted.colors) {
                    for (ink in ground.inks) {
                        val ratio = contrastRatio(ink.compositeOver(color), color)
                        assertTrue("$finish on ${ground.name}: $ink on $color is $ratio:1", ratio >= 4.5f)
                    }
                }
            }
        }
    }

    @Test
    fun `the light and the glass are seen on every colour`() {
        for (ground in colourGrounds) {
            for (finish in listOf(WidgetFinish.GLOW, WidgetFinish.GLASS)) {
                val stops = requireNotNull(widgetGround(finish, ground.base, ground.inks, ground.appHue)).colors
                val lightest = stops.maxOf { it.luminance() }
                val darkest = stops.minOf { it.luminance() }
                val span = (lightest + 0.05f) / (darkest + 0.05f)
                assertTrue("$finish on ${ground.name} spans only $span:1", span >= 1.5f)
            }
        }
    }

    @Test
    fun `the aurora's hues stay off yellow-olive`() {
        for (ground in colourGrounds) {
            val corners =
                requireNotNull(widgetGround(WidgetFinish.AURORA, ground.base, ground.inks, ground.appHue)?.corners)
            for (corner in listOf(corners.topStart, corners.bottomEnd)) {
                val hue = oklchHue(corner)
                assertTrue("the aurora on ${ground.name} turns to $hue°", hue !in 100f..130f)
            }
        }
    }

    @Test
    fun `a white or dark surface takes the app's hue, never grey`() {
        for (ground in surfaceGrounds) {
            val corners =
                requireNotNull(widgetGround(WidgetFinish.AURORA, ground.base, ground.inks, ground.appHue)?.corners)
            assertEquals(ground.name, ground.appHue - 25f, oklchHue(corners.topStart), 6f)
            val glow = requireNotNull(widgetGround(WidgetFinish.GLOW, ground.base, ground.inks, ground.appHue)?.linear)
            val deep = glow.stops.last().second
            assertTrue("the light on ${ground.name} deepens to grey: $deep", abs(oklchHue(deep) - ground.appHue) < 8f)
        }
    }
}
