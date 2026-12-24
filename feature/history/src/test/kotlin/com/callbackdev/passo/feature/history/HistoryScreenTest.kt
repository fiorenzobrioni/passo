package com.callbackdev.passo.feature.history

import android.graphics.Bitmap
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.domain.history.PeriodScale
import com.callbackdev.passo.core.testing.assertAccessible
import com.callbackdev.passo.core.testing.walkPage
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** History's pages, drawn from sample months rather than a database (PLANNING.md §11 Phase 5). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h891dp-xxhdpi")
class HistoryScreenTest {
    @get:Rule val compose = createComposeRule()

    private val today = HistorySamples.today

    private fun show(
        state: HistoryUiState? = HistorySamples.state(),
        dark: Boolean = false,
        target: HistoryTarget? = null,
        walkDetection: Boolean = true,
        outing: Boolean = false,
        measured: Boolean = false,
        onOpenOuting: (Long) -> Unit = {},
    ) {
        compose.setContent {
            PassoTheme(darkTheme = dark) {
                HistoryScreen(
                    state = state,
                    dayDetail = { HistorySamples.detail(it, walkDetection, outing, measured) },
                    onOpenSettings = {},
                    target = target,
                    onOpenOuting = onOpenOuting,
                )
            }
        }
        compose.waitForIdle()
    }

    private fun page() = compose.onAllNodesWithTag(HistoryTags.PAGE).onFirst()

    @Test
    fun `a week opens on this week with its sentence and its bars`() {
        show()
        compose.onNodeWithText("This week").assertIsDisplayed()
        compose.onNodeWithText("far", substring = true).assertIsDisplayed()
        compose.onNode(hasContentDescription("Thursday, September 24", substring = true)).assertExists()
        // Days still to come are drawn as nothing, and said as not counted.
        compose.onNode(hasContentDescription("Friday, September 25: not counted")).assertExists()
        snapshot("history_week")
    }

    @Test
    fun `the arrows page back, and Latest comes home`() {
        show()
        compose.onNodeWithContentDescription("Earlier").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Last week").assertIsDisplayed()
        compose.onNodeWithTag(HistoryTags.LATEST).performClick()
        compose.waitForIdle()
        compose.onNodeWithText("This week").assertIsDisplayed()
    }

    // --- A midnight under the page (owner, 23 Dec 2026) ------------------------------------------

    /** The page at [scale], opened on the latest, with the day it is read on in the returned state. */
    private fun showOn(scale: String): MutableState<LocalDate> {
        val day = mutableStateOf(today)
        compose.setContent {
            PassoTheme {
                HistoryScreen(
                    state = HistorySamples.state().copy(today = day.value),
                    dayDetail = { HistorySamples.detail(it) },
                    onOpenSettings = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText(scale).performClick()
        compose.waitForIdle()
        return day
    }

    @Test
    fun `left on today, the page is the new day's after midnight`() {
        val day = showOn("Day")
        compose.onNodeWithText("Today").assertIsDisplayed()

        day.value = today.plusDays(1)
        compose.waitForIdle()

        compose.onNodeWithText("Today").assertIsDisplayed()
        compose.onNodeWithText("Yesterday").assertDoesNotExist()
    }

    @Test
    fun `left on this week, the page is the new week's once it begins, and not before`() {
        val day = showOn("Week")
        day.value = today.plusDays(1)
        compose.waitForIdle()
        compose.onNodeWithText("This week").assertIsDisplayed()

        day.value = today.plusWeeks(1)
        compose.waitForIdle()

        compose.onNodeWithText("This week").assertIsDisplayed()
        compose.onNodeWithText("Last week").assertDoesNotExist()
    }

    @Test
    fun `left on an earlier day, the page stays on it`() {
        val day = showOn("Day")
        compose.onNodeWithContentDescription("Earlier").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Earlier").performClick()
        compose.waitForIdle()

        day.value = today.plusDays(1)
        compose.waitForIdle()

        compose.onNodeWithText("Today").assertDoesNotExist()
        compose.onNode(hasText("22", substring = true) and hasText("Sep", substring = true)).assertIsDisplayed()
    }

    @Test
    fun `come back to the next day, a page left on today is on the new one`() {
        val restoration = StateRestorationTester(compose)
        var day = today
        restoration.setContent {
            PassoTheme {
                HistoryScreen(
                    state = HistorySamples.state().copy(today = day),
                    dayDetail = { HistorySamples.detail(it) },
                    onOpenSettings = {},
                    target = null,
                )
            }
        }
        compose.onNodeWithText("Day").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Today").assertIsDisplayed()

        day = today.plusDays(1)
        restoration.emulateSavedInstanceStateRestore()
        compose.waitForIdle()

        compose.onNodeWithText("Today").assertIsDisplayed()
    }

    @Test
    fun `a week inside one month says the month once`() {
        show(target = HistoryTarget(PeriodScale.WEEK, today.minusWeeks(2)))
        compose.onNodeWithText("Sep 7\u00A0– 13").assertIsDisplayed()
        compose.onNodeWithContentDescription("Earlier").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Aug 31\u00A0– Sep 6").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h740dp-xxhdpi")
    fun `in Italian on a small phone the four scales are whole words`() {
        show()
        // «Settimana» in a quarter of the width was «Settim…»: its text is laid out uncut.
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText("Settimana").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertFalse(layouts.single().hasVisualOverflow)
        snapshot("history_week_it")
    }

    @Test
    fun `a bar reads its day and opens it`() {
        show()
        compose.onNode(hasContentDescription("Tuesday, September 22", substring = true))
            .performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        // The reading is two lines that stay two: the day and its steps, what came of it under them.
        compose.onNodeWithText("10,536", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Goal met").assertIsDisplayed()
        compose.onNodeWithText("Open").assertIsDisplayed()
        compose.onNodeWithContentDescription("Open day").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Tuesday, September 22").assertIsDisplayed()
        compose.onNodeWithText("Steps by hour").assertExists()
    }

    @Test
    fun `a month has its calendar, and a day of it opens`() {
        show(target = HistoryTarget(PeriodScale.MONTH, today))
        compose.onNodeWithText("September 2026").assertIsDisplayed()
        page().performScrollToNode(hasTestTag(HistoryTags.CALENDAR))
        snapshot("history_month_calendar")
        compose.onNode(
            hasContentDescription("Monday, September 14", substring = true) and
                hasAnyAncestor(hasTestTag(HistoryTags.CALENDAR)),
        )
            .performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Monday, September 14").assertIsDisplayed()
    }

    @Test
    fun `a year draws its months`() {
        show(target = HistoryTarget(PeriodScale.YEAR, today))
        compose.onNodeWithText("This year").assertIsDisplayed()
        compose.onNodeWithText("Daily average by month").assertExists()
        // Before counting began, a month is not counted.
        compose.onNode(hasContentDescription("January 2026: not counted")).assertExists()
        // A year with thirty days counted opens as Your year on foot (Phase 12).
        compose.onNodeWithText("Your 2026\u00A0on\u00A0foot").assertExists()
        snapshot("history_year")
    }

    @Test
    fun `with no bar touched, a week reads its best day and a year its best month`() {
        show(target = HistoryTarget(PeriodScale.WEEK, today.minusWeeks(1)))
        compose.onNodeWithText("The best day").assertIsDisplayed()
        compose.onNodeWithText("Year").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("The best month").assertIsDisplayed()
    }

    @Test
    fun `a day's three amounts stand under its sentence, as on Today`() {
        show(target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)))
        val amounts = compose.onNodeWithTag(HistoryTags.AMOUNTS).assertIsDisplayed().getBoundsInRoot()
        assertTrue(compose.onNodeWithTag(HistoryTags.CHART).getBoundsInRoot().top > amounts.bottom)
        compose.onNode(hasContentDescription("Estimate, from your step", substring = true)).assertExists()
    }

    @Test
    fun `a day shows its walks on the chart and in a list`() {
        show(target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)))
        compose.onNodeWithText("Yesterday").assertIsDisplayed()
        compose.onNodeWithText("3 walks", substring = true).assertIsDisplayed()
        snapshot("history_day")
        page().performScrollToNode(hasTestTag(HistoryTags.WALKS))
        compose.onAllNodes(hasContentDescription("Walk from", substring = true)).assertCountEquals(3)
        snapshot("history_day_walks")
    }

    @Test
    fun `an outing stands in the list in its walk's place, with its goal`() {
        show(target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)), outing = true)
        page().performScrollToNode(hasTestTag(HistoryTags.WALKS))
        compose.onAllNodes(hasContentDescription("Walk from", substring = true)).assertCountEquals(2)
        compose.onNode(hasContentDescription("Brisk walk from", substring = true)).assertExists()
        compose.onNode(hasContentDescription("Goal reached: 20 min at a brisk pace", substring = true)).assertExists()
        snapshot("history_day_outing")
    }

    @Test
    fun `an outing measured with GPS says so of its distance, and of nothing else`() {
        show(target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)), outing = true, measured = true)
        page().performScrollToNode(hasTestTag(HistoryTags.WALKS))
        // The row's one measure; its calories stay an estimate, and the day's own walks too.
        compose.onNode(
            hasContentDescription("Brisk walk from", substring = true) and
                hasContentDescription("km measured", substring = true),
        ).assertExists()
        compose.onAllNodes(
            hasContentDescription(
                "Walk from",
                substring = true,
            ) and hasContentDescription("measured", substring = true),
        ).assertCountEquals(0)
        snapshot("history_day_outing_measured")
    }

    @Test
    fun `an outing's row opens its own page, and a walk found in the steps opens nothing`() {
        val opened = mutableListOf<Long>()
        show(target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)), outing = true, onOpenOuting = {
            opened += it
        })
        page().performScrollToNode(hasTestTag(HistoryTags.WALKS))

        compose.onAllNodes(hasContentDescription("Walk from", substring = true)).onFirst().assertHasNoClickAction()
        val row = compose.onNode(hasContentDescription("Brisk walk from", substring = true))
        // A door, said as one (it wears the chevron every door on the page wears: the screenshot).
        row.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        assertThat(row.fetchSemanticsNode().config[SemanticsActions.OnClick].label).isEqualTo("See the outing")
        compose.assertAccessible()
        row.assertHasClickAction().performClick()

        assertThat(opened).containsExactly(1L)
        snapshot("history_day_outing_door")
    }

    @Test
    fun `an outing without GPS is an estimate, as ever`() {
        show(target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)), outing = true)
        page().performScrollToNode(hasTestTag(HistoryTags.WALKS))
        compose.onAllNodes(hasContentDescription("measured", substring = true)).assertCountEquals(0)
    }

    @Test
    fun `with walk detection off no walk appears`() {
        show(
            state = HistorySamples.state(walkDetection = false),
            target = HistoryTarget(PeriodScale.DAY, today.minusDays(1)),
            walkDetection = false,
        )
        compose.onNodeWithText("walks,", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Walks").assertDoesNotExist()
        compose.onNodeWithTag(HistoryTags.WALKS).assertDoesNotExist()
    }

    @Test
    fun `nothing recorded yet is said, with no empty chart`() {
        show(state = HistorySamples.state(days = emptyMap()))
        compose.onNodeWithTag(HistoryTags.EMPTY).assertIsDisplayed()
        compose.onNodeWithTag(HistoryTags.CHART).assertDoesNotExist()
    }

    @Test
    fun `a week in the dark`() {
        show(dark = true)
        compose.onNodeWithText("This week").assertIsDisplayed()
        snapshot("history_week_dark")
    }

    @Test
    fun `the page stops at the first recorded week`() {
        show(state = HistorySamples.state(days = HistorySamples.days(weeks = 1)))
        compose.onNodeWithContentDescription("Earlier").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Last week").assertIsDisplayed()
        compose.onNodeWithContentDescription("Earlier").assertIsNotEnabled()
    }

    /**
     * Writes what the screen looks like to `build/screenshots`, for a person to look at: not an
     * assertion, and skipped where the graphics runtime cannot draw.
     */
    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, a week, a month and a day still read`() {
        show()
        compose.walkPage(hasTestTag(HistoryTags.PAGE), "history_large_text_week")
        compose.onNodeWithText("Month").performClick()
        compose.walkPage(hasTestTag(HistoryTags.PAGE), "history_large_text_month")
        compose.onNodeWithText("Day").performClick()
        compose.walkPage(hasTestTag(HistoryTags.PAGE), "history_large_text_day")
    }

    @Test
    @Config(qualifiers = "en-rUS-w841dp-h701dp-xhdpi")
    fun `on an open foldable the period is a column in the middle, and swipes from the edge`() {
        show()
        compose.onNodeWithTag(HistoryTags.SCALES).assertLeftPositionInRootIsEqualTo(116.5.dp)
        compose.onNodeWithTag(HistoryTags.PAGER).assertLeftPositionInRootIsEqualTo(0.dp).assertWidthIsEqualTo(841.dp)
        compose.walkPage(hasTestTag(HistoryTags.PAGE), "history_foldable_week")
    }

    private fun snapshot(name: String) {
        compose.waitForIdle()
        compose.assertAccessible()
        runCatching {
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            val dir = File("build/screenshots").apply { mkdirs() }
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
