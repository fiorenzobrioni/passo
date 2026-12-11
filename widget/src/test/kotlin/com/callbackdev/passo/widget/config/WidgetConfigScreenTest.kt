package com.callbackdev.passo.widget.config

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.designsystem.theme.WidgetCardColor
import com.callbackdev.passo.core.designsystem.theme.WidgetFinish
import com.callbackdev.passo.core.testing.assertAccessible
import com.callbackdev.passo.widget.WidgetArrangement
import com.callbackdev.passo.widget.WidgetBackground
import com.callbackdev.passo.widget.WidgetKind
import com.callbackdev.passo.widget.WidgetLook
import com.callbackdev.passo.widget.WidgetPanel
import com.callbackdev.passo.widget.WidgetSamples
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h1400dp-xhdpi")
class WidgetConfigScreenTest {
    @get:Rule val compose = createComposeRule()

    private var look by mutableStateOf(WidgetLook())

    private fun show(kind: WidgetKind, dark: Boolean = false) {
        compose.setContent {
            PassoTheme(darkTheme = dark) {
                WidgetConfigScreen(
                    kind = kind,
                    look = look,
                    model = WidgetSamples.model(),
                    placed = null,
                    onLook = { look = it },
                    onOpacityDrag = { look = look.copy(opacityPct = it) },
                    onOpacityDone = {},
                    onDone = {},
                )
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `at a glance offers its own switches and the arrangement, and nothing it would ignore`() {
        show(WidgetKind.GLANCE)
        scrollTo("Bars under the count")
        compose.onNodeWithText("Bars under the count").assertExists()
        compose.onNodeWithText("Distance and calories").assertDoesNotExist()
        // What the bars show: today hour by hour, or the last seven days.
        scrollTo("The last 7 days, against the goal")
        compose.onNodeWithText("The last 7 days, against the goal").performClick()
        assertThat(look.panel).isEqualTo(WidgetPanel.WEEK)
        compose.onNodeWithText("The day in figures").assertDoesNotExist()
        scrollTo("Ring on the right, sentence beside the number")
        compose.onNodeWithText("Ring on the right, sentence beside the number").performClick()
        assertThat(look.arrangement).isEqualTo(WidgetArrangement.RING_END)
        save("widget-config-glance")
    }

    @Test
    fun `in words offers the goal, the estimates and the figures, and no arrangement`() {
        show(WidgetKind.WORDS)
        scrollTo("The day in figures")
        compose.onNodeWithText("The goal").assertExists()
        compose.onNodeWithText("Distance and calories").assertExists()
        compose.onNodeWithText("Bars under the count").assertDoesNotExist()
        compose.onNodeWithText("The bars").assertDoesNotExist()
        compose.onNodeWithText("Arrangement").assertDoesNotExist()
        compose.onNodeWithText("The day in figures").performClick()
        assertThat(look.showDetails).isFalse()
    }

    @Test
    fun `the colours appear once a colour is the ground, and a pick is kept`() {
        look = WidgetLook(background = WidgetBackground.LIGHT)
        show(WidgetKind.WORDS)
        compose.onNodeWithContentDescription("Terracotta").assertDoesNotExist()
        compose.onNodeWithText("A colour").performClick()
        compose.onNodeWithContentDescription("Terracotta").performClick()
        assertThat(look.background).isEqualTo(WidgetBackground.COLOR)
        assertThat(look.cardColor).isEqualTo(WidgetCardColor.CLAY)
        compose.onNodeWithText("Terracotta").assertExists()
        save("widget-config-words")
    }

    @Test
    fun `every ground, every colour and every finish has its row`() {
        assertThat(WidgetBackgroundChoices.map { it.first }).containsExactlyElementsIn(WidgetBackground.entries)
        assertThat(WidgetCardColorChoices.map { it.first }).containsExactlyElementsIn(WidgetCardColor.entries)
        assertThat(WidgetFinishChoices.map { it.first }).containsExactlyElementsIn(WidgetFinish.entries).inOrder()
    }

    @Test
    fun `a finish is picked from its tile, on whichever ground, and kept`() {
        look = WidgetLook(background = WidgetBackground.DARK, opacityPct = 40)
        show(WidgetKind.GLANCE)
        scrollTo("Aurora")
        compose.onNodeWithText("Flat").assertIsSelected()
        compose.onNodeWithText("Aurora").performClick()
        assertThat(look.finish).isEqualTo(WidgetFinish.AURORA)
        compose.onNodeWithText("Aurora").assertIsSelected()
        compose.onNodeWithText("Flat").assertIsNotSelected()
        // The finish is the ground's, not the background's: another ground keeps it.
        assertThat(look.background).isEqualTo(WidgetBackground.DARK)
        assertThat(look.opacityPct).isEqualTo(40)
        compose.onNodeWithText("Glass").performClick()
        assertThat(look.finish).isEqualTo(WidgetFinish.GLASS)
        save("widget-config-finish")
    }

    /** The four tiles side by side, from the narrowest phone in use up. */
    @Test
    @Config(qualifiers = "en-rUS-w360dp-h1400dp-xhdpi")
    fun `the four finishes stand in one row on a 360dp phone`() {
        show(WidgetKind.GLANCE)
        scrollTo("Aurora")
        val tops = finishNames.map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertThat(tops.toSet()).hasSize(1)
        save("widget-config-finish-360")
    }

    @Test
    @Config(qualifiers = "en-rUS-w411dp-h1400dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the four finishes are two over two, never three and one`() {
        show(WidgetKind.GLANCE)
        scrollTo("Aurora")
        val tops = finishNames.map { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        assertThat(tops[0]).isEqualTo(tops[1])
        assertThat(tops[2]).isEqualTo(tops[3])
        assertThat(tops[2]).isGreaterThan(tops[0])
        save("widget-config-finish-large-text")
    }

    @Test
    fun `the finishes keep one row while each tile keeps its width at the text size`() {
        // The group on a 411dp and a 360dp phone: the screen less the group's margins and its own.
        assertThat(finishTilesPerRow(4, 411.dp - 32.dp - 24.dp, fontScale = 1f)).isEqualTo(4)
        assertThat(finishTilesPerRow(4, 360.dp - 32.dp - 24.dp, fontScale = 1f)).isEqualTo(4)
        assertThat(finishTilesPerRow(4, 411.dp - 32.dp - 24.dp, fontScale = 1.3f)).isEqualTo(2)
        assertThat(finishTilesPerRow(4, 360.dp - 32.dp - 24.dp, fontScale = 1.15f)).isEqualTo(2)
        assertThat(finishTilesPerRow(4, 100.dp, fontScale = 1f)).isEqualTo(2)
    }

    private val finishNames = listOf("Flat", "Glow", "Glass", "Aurora")

    /**
     * The seventh colour (owner, 15 Nov 2026): from a 384dp phone the seven swatches stand in one
     * row; on a 360dp phone, the narrowest in use, they break into four over three, never one alone.
     */
    @Test
    @Config(qualifiers = "en-rUS-w384dp-h1400dp-xhdpi")
    fun `the seven colours stand in one row from a 384dp phone`() {
        show(WidgetKind.GLANCE)
        val names = listOf("Blue", "Light blue", "Green", "Sea green", "Violet", "Terracotta", "Ochre")
        val tops = names.map { compose.onNodeWithContentDescription(it).getUnclippedBoundsInRoot().top }
        assertThat(tops.toSet()).hasSize(1)
        save("widget-config-colours-384")
    }

    @Test
    fun `a strip too narrow for seven is balanced, never one colour alone`() {
        // The strip on a 384dp and a 360dp phone: the screen less the group's margins and its own.
        assertThat(swatchesPerRow(7, 384.dp - 32.dp - 12.dp)).isEqualTo(7)
        assertThat(swatchesPerRow(7, 360.dp - 32.dp - 12.dp)).isEqualTo(4)
        assertThat(swatchesPerRow(7, 150.dp)).isEqualTo(3)
        assertThat(swatchesPerRow(7, 10.dp)).isEqualTo(1)
    }

    private fun scrollTo(text: String) {
        compose.onNodeWithTag(WidgetConfigTags.LIST).performScrollToNode(hasText(text))
    }

    private fun save(name: String) {
        compose.assertAccessible()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
