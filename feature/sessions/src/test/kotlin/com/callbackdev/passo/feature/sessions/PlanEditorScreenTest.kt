package com.callbackdev.passo.feature.sessions

import android.graphics.Bitmap
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.designsystem.theme.PassoTheme
import com.callbackdev.passo.core.domain.metrics.StepLengths
import com.callbackdev.passo.core.domain.routes.GpsAnswer
import com.callbackdev.passo.core.domain.routes.GpsReadiness
import com.callbackdev.passo.core.domain.routes.GpsSwitchNote
import com.callbackdev.passo.core.domain.sessions.SessionPlans
import com.callbackdev.passo.core.model.IntervalSets
import com.callbackdev.passo.core.model.SessionGoalKind
import com.callbackdev.passo.core.model.SessionIntensity
import com.callbackdev.passo.core.model.SessionMarks
import com.callbackdev.passo.core.model.SessionMilestone
import com.callbackdev.passo.core.model.SessionPlan
import com.callbackdev.passo.core.model.SessionVoice
import com.callbackdev.passo.core.model.UnitPreference
import com.callbackdev.passo.core.testing.assertAccessible
import com.callbackdev.passo.core.testing.walkPage
import com.callbackdev.passo.core.tracking.VoiceAvailability
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w411dp-h891dp-xxhdpi")
class PlanEditorScreenTest {
    @get:Rule val compose = createComposeRule()

    private val lengths = StepLengths(walkingMeters = 0.73, runningMeters = 0.95)

    private fun state(plan: SessionPlan = SessionPlans.NEW, isNew: Boolean = true) = PlanEditorState(
        original = plan,
        draft = plan,
        isNew = isNew,
        units = UnitPreference.METRIC,
        imperial = false,
        lengths = lengths,
        restOfDaySteps = 2_400,
        canVibrate = true,
    )

    @Test
    fun `a new outing opens as a brisk half hour, with what it comes to`() {
        compose.setContent { PassoTheme { PlanEditorScreen(state(), onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithText("New outing").assertIsDisplayed()
        compose.onNodeWithText("30 min").assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.ESTIMATE))
        compose.onNodeWithText("About 3,000 steps and 2.19 km, with your step of\u00A073\u00A0cm.").assertIsDisplayed()
        snapshot("editor_new")
    }

    @Test
    fun `the editor follows the draft and saves it`() {
        var editor by mutableStateOf(state())
        var saved = false
        val actions = PlanEditorActions(
            goalKind = { kind ->
                editor =
                    editor.copy(
                        draft = editor.draft.copy(
                            goalKind = kind,
                            goalValue = SessionPlans.convert(editor.draft, kind, lengths, 2_400),
                        ),
                    )
            },
            intensity = { editor = editor.copy(draft = editor.draft.copy(intensity = it)) },
            milestone = { m, on ->
                editor =
                    editor.copy(
                        draft = editor.draft.copy(
                            milestones = if (on) {
                                editor.draft.milestones + m
                            } else {
                                editor.draft.milestones -
                                    m
                            },
                        ),
                    )
            },
            save = { saved = true },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithText("Steps").performClick()
        compose.onNodeWithText("3,000 steps").assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag("${EditorTags.PACE}-RUN"))
        compose.onNodeWithTag("${EditorTags.PACE}-RUN").performClick()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag("${EditorTags.MILESTONE}-25"))
        compose.onNodeWithTag("${EditorTags.MILESTONE}-25").performClick()
        compose.onNodeWithTag(EditorTags.SAVE).performClick()

        assertThat(editor.draft.goalKind).isEqualTo(SessionGoalKind.STEPS)
        assertThat(editor.draft.intensity).isEqualTo(SessionIntensity.RUN)
        assertThat(editor.draft.milestones).containsExactly(SessionMilestone.QUARTER, SessionMilestone.HALF)
        assertThat(saved).isTrue()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VIBRATE))
        snapshot("editor_signals")
    }

    @Test
    fun `every vibration can be felt first, the end by a long stop too`() {
        val felt = mutableListOf<String>()
        val actions = PlanEditorActions(
            tryVibration = { felt += it.name },
            tryEndedStill = { felt += "STILL" },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(state(), onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.TRY_ENDED_STILL))
        compose.onNodeWithTag("${EditorTags.TRY}-100").performClick()
        compose.onNodeWithTag(EditorTags.TRY_ENDED_STILL).assertIsDisplayed()
        compose.onNodeWithText("Ended after a long stop").performClick()
        assertThat(felt).containsExactly("GOAL", "STILL").inOrder()
    }

    @Test
    fun `the voice is chosen, heard first, and says where it speaks`() {
        var editor by mutableStateOf(state().copy(voiceAvailability = VoiceAvailability.READY))
        var heard = false
        val actions = PlanEditorActions(
            voice = { editor = editor.copy(draft = editor.draft.copy(voice = it)) },
            tryVoice = { heard = true },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VOICE))
        compose.onNodeWithText("The signals are vibrations only.").assertIsDisplayed()
        compose.onNodeWithTag("${EditorTags.VOICE}-HEADPHONES").performClick()
        assertThat(editor.draft.voice).isEqualTo(SessionVoice.HEADPHONES)
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.TRY_VOICE))
        compose.onNodeWithText("Through headphones only", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.TRY_VOICE).performClick()
        assertThat(heard).isTrue()
        snapshot("editor_voice")
    }

    @Test
    fun `without an offline voice it says how to get one`() {
        var opened = false
        val missing = state().let {
            it.copy(
                draft = it.draft.copy(voice = SessionVoice.ALWAYS),
                voiceAvailability = VoiceAvailability.NO_OFFLINE_VOICE,
            )
        }
        compose.setContent {
            PassoTheme(darkTheme = true) {
                PlanEditorScreen(missing, onBack = {
                }, actions = PlanEditorActions(openVoiceSettings = { opened = true }))
            }
        }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasText("Install a voice"))
        compose.onNodeWithText("no offline voice in this language", substring = true).assertIsDisplayed()
        snapshot("editor_voice_missing_dark")
        compose.onNodeWithText("Install a voice").performClick()
        assertThat(opened).isTrue()
    }

    @Test
    fun `leaving with changes asks first`() {
        val changed = state().let { it.copy(draft = it.draft.copy(goalValue = 45)) }
        var left = false
        compose.setContent {
            PassoTheme { PlanEditorScreen(changed, onBack = { left = true }, actions = PlanEditorActions()) }
        }

        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Discard your changes?").assertIsDisplayed()
        assertThat(left).isFalse()
        compose.onNodeWithText("Discard").performClick()
        assertThat(left).isTrue()
    }

    // --- The open outing (Phase 21) ---------------------------------------------------------

    @Test
    fun `none says what an open outing is, and asks for no goal, estimate or share`() {
        var editor by mutableStateOf(state())
        val actions = PlanEditorActions(
            kind = { kind ->
                if (kind == EditorKind.OPEN) {
                    editor = editor.copy(draft = editor.draft.copy(goalKind = SessionGoalKind.OPEN, goalValue = 0))
                }
            },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag("${EditorTags.KIND}-OPEN").performClick()
        compose.onNodeWithTag(EditorTags.OPEN_ABOUT).assertIsDisplayed()
        compose.onNodeWithText("No goal: it counts until you stop it", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.GOAL_KIND).assertDoesNotExist()
        compose.onNodeWithTag(EditorTags.VALUE).assertDoesNotExist()
        compose.onNodeWithTag(EditorTags.ESTIMATE).assertDoesNotExist()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VIBRATE))
        compose.onNodeWithText("One signal on the way, if you want it", substring = true).assertIsDisplayed()
        compose.onNodeWithTag("${EditorTags.MILESTONE}-50").assertDoesNotExist()
        // Its signal on the way is its mark (21.2): ten minutes, the plan not measuring with GPS.
        compose.onNodeWithTag("${EditorTags.MARKS}-TIME").assertIsSelected()
        // Its legend keeps the two long pulses it does use: its end by itself, the cap's question.
        compose.onNodeWithTag("${EditorTags.TRY}-50").assertDoesNotExist()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.TRY_ENDED_STILL))
        compose.onNodeWithTag(EditorTags.TRY_ENDED_STILL).assertIsDisplayed()
        compose.assertAccessible()
        snapshot("editor_open")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h640dp-xhdpi")
    fun `in Italian on a small phone the three kinds fit their row`() {
        compose.setContent {
            PassoTheme { PlanEditorScreen(state(SessionPlans.OPEN_WALK), onBack = {}, actions = PlanEditorActions()) }
        }
        compose.onNodeWithText("Nessuno").assertIsDisplayed()
        compose.onNodeWithText("Un obiettivo").assertIsDisplayed()
        compose.onNodeWithText("Intervalli").assertIsDisplayed()
        compose.onNodeWithText("Nessun obiettivo: conta finché non la fermi", substring = true).assertIsDisplayed()
        compose.assertAccessible()
        snapshot("editor_open_it")
    }

    @Test
    @Config(qualifiers = "en-rUS-w411dp-h891dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size none still reads whole`() {
        compose.setContent {
            PassoTheme { PlanEditorScreen(state(SessionPlans.OPEN_WALK), onBack = {}, actions = PlanEditorActions()) }
        }
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_open_large")
    }

    // --- The open outing's marks (Phase 21.2) -----------------------------------------------

    /** An editor of an open plan whose actions change its draft as the view model does. */
    private fun openEditor(plan: SessionPlan = SessionPlans.OPEN_WALK, imperial: Boolean = false): PlanEditorState =
        state(plan).copy(canMeasureWithGps = true, imperial = imperial)

    @Test
    fun `an open plan's marks follow the GPS switch until the reader picks one, then stay`() {
        var editor by mutableStateOf(openEditor())
        val actions = PlanEditorActions(
            gps = { editor = editor.withGps(it) },
            marks = { editor = editor.copy(draft = editor.draft.copy(marks = it)) },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS))
        // No GPS, no choice made: ten minutes, which are the steps' own.
        compose.onNodeWithTag("${EditorTags.MARKS}-TIME").assertIsSelected()
        compose.onNodeWithText("Ten minutes on your feet", substring = true).assertIsDisplayed()

        // «Measure with GPS» on: the kilometre, measured.
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        compose.onNodeWithTag(EditorTags.GPS).performClick()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS))
        compose.onNodeWithTag("${EditorTags.MARKS}-DISTANCE").assertIsSelected()
        compose.onNodeWithText("Each kilometre is measured with GPS", substring = true).assertIsDisplayed()
        snapshot("editor_open_marks_km")

        // The reader picks ten minutes: kept, whatever the switch does after it.
        compose.onNodeWithTag("${EditorTags.MARKS}-TIME").performClick()
        assertThat(editor.draft.marks).isEqualTo(SessionMarks.TIME)
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        compose.onNodeWithTag(EditorTags.GPS).performClick()
        compose.onNodeWithTag(EditorTags.GPS).performClick()
        assertThat(editor.draft.gps).isTrue()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS))
        compose.onNodeWithTag("${EditorTags.MARKS}-TIME").assertIsSelected()
        compose.onNodeWithTag("${EditorTags.MARKS}-DISTANCE").assertIsNotSelected()
    }

    @Test
    fun `the mark can be felt first, and none has no pulse, no note and no row to feel`() {
        var editor by mutableStateOf(openEditor())
        var felt = 0
        val actions = PlanEditorActions(
            marks = { editor = editor.copy(draft = editor.draft.copy(marks = it)) },
            tryMark = { felt++ },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.TRY_MARK))
        compose.onNodeWithText("Every 10 minutes").assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.TRY_MARK).performClick()
        assertThat(felt).isEqualTo(1)
        compose.assertAccessible()

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS))
        compose.onNodeWithTag("${EditorTags.MARKS}-NONE").performClick()
        compose.onNodeWithTag("${EditorTags.MARKS}-NONE").assertIsSelected()
        compose.onNodeWithTag(EditorTags.MARKS_NOTE).assertDoesNotExist()
        compose.onNodeWithTag(EditorTags.TRY_MARK).assertDoesNotExist()
        // The end by itself and the cap's question are still felt: they are not marks.
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.TRY_ENDED_STILL))
        compose.onNodeWithTag(EditorTags.TRY_ENDED_STILL).assertIsDisplayed()
    }

    @Test
    fun `for a reader who walks in miles, the mark is a mile`() {
        compose.setContent {
            PassoTheme(darkTheme = true) {
                PlanEditorScreen(
                    openEditor(SessionPlans.OPEN_WALK.copy(gps = true), imperial = true),
                    onBack = {},
                    actions = PlanEditorActions(),
                )
            }
        }
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS))
        compose.onNodeWithText("Each mile").assertIsDisplayed()
        compose.onNodeWithTag("${EditorTags.MARKS}-DISTANCE").assertIsSelected()
        compose.onNodeWithText("Each mile is measured with GPS", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.TRY_MARK))
        compose.onNodeWithText("At each mile").assertIsDisplayed()
        snapshot("editor_open_marks_miles_dark")
    }

    @Test
    fun `on a phone its counter cannot wake, an open plan with marks says it keeps it awake, with none it does not`() {
        var editor by mutableStateOf(openEditor().copy(wakeUpCounter = false))
        val actions = PlanEditorActions(marks = { editor = editor.copy(draft = editor.draft.copy(marks = it)) })
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.AWAKE))
        compose.onNodeWithText("so the signals arrive on time", substring = true).assertIsDisplayed()

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS))
        compose.onNodeWithTag("${EditorTags.MARKS}-NONE").performClick()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VOICE))
        compose.onNodeWithTag(EditorTags.AWAKE).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h640dp-xhdpi")
    fun `in Italian on a small phone the three marks fit their row`() {
        compose.setContent {
            PassoTheme {
                PlanEditorScreen(openEditor(SessionPlans.OPEN_WALK.copy(gps = true)), onBack = {
                }, actions = PlanEditorActions())
            }
        }
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.MARKS_NOTE))
        compose.onNodeWithText("A ogni km").assertIsDisplayed()
        compose.onNodeWithText("Ogni 10 min").assertIsDisplayed()
        compose.onNodeWithTag("${EditorTags.MARKS}-NONE").assertIsDisplayed()
        compose.onNodeWithText("Ogni chilometro è misurato con il GPS", substring = true).assertIsDisplayed()
        snapshot("editor_open_marks_it")
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, the marks still read`() {
        compose.setContent {
            PassoTheme {
                PlanEditorScreen(openEditor(SessionPlans.OPEN_WALK.copy(gps = true)), onBack = {
                }, actions = PlanEditorActions())
            }
        }
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_open_marks_large", maxScreens = 20)
    }

    @Test
    fun `a kept outing can be deleted, after asking`() {
        var deleted = false
        val kept = state(SessionPlans.REST_OF_DAY.copy(id = 3), isNew = false)
        compose.setContent {
            PassoTheme(darkTheme = true) {
                PlanEditorScreen(kept, onBack = {}, actions = PlanEditorActions(delete = { deleted = true }))
            }
        }

        compose.onNodeWithText("Edit outing").assertIsDisplayed()
        compose.onNodeWithText("Right now: 2,400 steps.").assertIsDisplayed()
        snapshot("editor_day_dark")
        compose.onNodeWithTag(EditorTags.DELETE).performClick()
        compose.onNodeWithTag(EditorTags.CONFIRM_DELETE).performClick()
        assertThat(deleted).isTrue()
    }

    @Test
    fun `with the keyboard up, save rides on it and the last settings are still within reach`() {
        lateinit var view: View
        compose.setContent {
            view = LocalView.current
            PassoTheme { PlanEditorScreen(state(), onBack = {}, actions = PlanEditorActions()) }
        }
        val keyboardPx = 900
        compose.runOnIdle {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, keyboardPx))
                .setVisible(WindowInsetsCompat.Type.ime(), true)
                .build()
            ViewCompat.dispatchApplyWindowInsets(view, insets)
        }
        compose.waitForIdle()
        val screen = compose.onRoot().getBoundsInRoot().bottom
        val keyboardTop = screen - with(compose.density) { keyboardPx.toDp() }
        val save = compose.onNodeWithTag(EditorTags.SAVE).getBoundsInRoot()
        assertThat(save.bottom.value).isAtMost(keyboardTop.value + 0.5f)
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VOICE))
        compose.onNodeWithTag(EditorTags.VOICE).assertIsDisplayed()
        assertThat(compose.onNodeWithTag(EditorTags.VOICE).getBoundsInRoot().bottom.value)
            .isAtMost(save.top.value)
        snapshot("editor_keyboard")
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size on a small phone, the editor still reads`() {
        compose.setContent { PassoTheme { PlanEditorScreen(state(), onBack = {}, actions = PlanEditorActions()) } }
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_large_text", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "en-rUS-w841dp-h701dp-xhdpi")
    fun `on an open foldable the editor is a column in the middle`() {
        compose.setContent { PassoTheme { PlanEditorScreen(state(), onBack = {}, actions = PlanEditorActions()) } }
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_foldable")
    }

    // --- The interval walk (Phase 13) -------------------------------------------------------

    @Test
    fun `intervals say what the Japanese walk is, and pick its sets`() {
        var editor by mutableStateOf(state())
        val actions = PlanEditorActions(
            kind = { kind ->
                if (kind == EditorKind.INTERVALS) {
                    editor = editor.copy(draft = SessionPlans.withIntervals(editor.draft, editor.draft.intervals))
                }
            },
            sets = { change ->
                editor = editor.copy(draft = SessionPlans.withIntervals(editor.draft, change(editor.draft.intervals)))
            },
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag("${EditorTags.KIND}-INTERVALS").performClick()
        compose.onNodeWithText("The Japanese interval walk").assertIsDisplayed()
        // In two lines where it is chosen, the sets on the same screen; the whole of it a touch away.
        compose.onNodeWithText("Three slow minutes and three brisk ones", substring = true).assertIsDisplayed()
        snapshot("editor_intervals")
        compose.onNodeWithTag(EditorTags.INTERVALS_MORE).performClick()
        compose.onNodeWithText("Slow and fast walking in turns", substring = true).assertIsDisplayed()
        compose.onNodeWithText("A study at Shinshu University", substring = true).assertIsDisplayed()
        snapshot("editor_intervals_whole")
        compose.onNodeWithTag(EditorTags.INTERVALS_MORE).performClick()
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.SETS))
        compose.onNodeWithTag("${EditorTags.SETS}-more").performClick()
        compose.onNodeWithTag("${EditorTags.FAST}-less").performClick()
        assertThat(editor.draft.intervals).isEqualTo(IntervalSets(slowMinutes = 3, fastMinutes = 2, sets = 6))
        assertThat(editor.draft.goalValue).isEqualTo(30)
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.PROTOCOL))
        compose.onNodeWithText("30 min in all", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(EditorTags.PROTOCOL).performClick()
        assertThat(editor.draft.intervals).isEqualTo(IntervalSets())
        // The fast pace is never free, and the shares of the goal are not offered.
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag("${EditorTags.PACE}-BRISK"))
        compose.onNodeWithTag("${EditorTags.PACE}-FREE").assertDoesNotExist()
        compose.onNodeWithTag("${EditorTags.MILESTONE}-50").assertDoesNotExist()
    }

    @Test
    fun `faster and slower can be felt first`() {
        val felt = mutableListOf<Boolean>()
        val japanese = state(SessionPlans.JAPANESE_WALKING.copy(id = 4), isNew = false)
        compose.setContent {
            PassoTheme {
                PlanEditorScreen(japanese, onBack = {}, actions = PlanEditorActions(tryInterval = { felt += it }))
            }
        }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag("${EditorTags.TRY_INTERVAL}-false"))
        compose.onNodeWithText("Faster").performClick()
        compose.onNodeWithText("Slower").performClick()
        assertThat(felt).containsExactly(true, false).inOrder()
        compose.onNodeWithTag("${EditorTags.TRY}-50").assertDoesNotExist()
        snapshot("editor_intervals_signals")
    }

    @Test
    fun `on a phone its counter cannot wake, it says once that the outing keeps it awake`() {
        val japanese = state(SessionPlans.JAPANESE_WALKING.copy(id = 4), isNew = false).copy(wakeUpCounter = false)
        compose.setContent {
            PassoTheme(darkTheme = true) { PlanEditorScreen(japanese, onBack = {}, actions = PlanEditorActions()) }
        }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.AWAKE))
        compose.onNodeWithText("Passo keeps it awake during the outing", substring = true).assertIsDisplayed()
        snapshot("editor_awake_dark")
    }

    @Test
    fun `with no signal, or a counter that wakes the phone, nothing is said`() {
        val silent = SessionPlans.JAPANESE_WALKING.copy(id = 4, vibrate = false)
        compose.setContent {
            PassoTheme {
                PlanEditorScreen(
                    state(silent, isNew = false).copy(wakeUpCounter = false),
                    onBack = {},
                    actions = PlanEditorActions(),
                )
            }
        }
        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VOICE))
        compose.onNodeWithTag(EditorTags.AWAKE).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size, the interval editor still reads`() {
        val japanese = state(SessionPlans.JAPANESE_WALKING.copy(id = 4), isNew = false)
        compose.setContent { PassoTheme { PlanEditorScreen(japanese, onBack = {}, actions = PlanEditorActions()) } }
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_intervals_large_text", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h740dp-xxhdpi")
    fun `in Italian, the interval editor fits a small phone`() {
        val japanese = state(SessionPlans.JAPANESE_WALKING.copy(id = 4), isNew = false)
        compose.setContent { PassoTheme { PlanEditorScreen(japanese, onBack = {}, actions = PlanEditorActions()) } }
        compose.onNodeWithText("La camminata giapponese a intervalli").assertIsDisplayed()
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_intervals_it", maxScreens = 12)
    }

    // --- Measure with GPS (Phase 15) ---------------------------------------------------------

    @Test
    fun `on a phone with no satellite receiver, measuring with GPS is not offered`() {
        compose.setContent { PassoTheme { PlanEditorScreen(state(), onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VIBRATE))
        compose.onNodeWithTag(EditorTags.GPS).assertDoesNotExist()
        compose.onNodeWithText("Measure with GPS").assertDoesNotExist()
    }

    @Test
    fun `with a receiver, the switch says what it gives and what it costs, and is off until asked`() {
        var editor by mutableStateOf(state().copy(canMeasureWithGps = true))
        val actions = PlanEditorActions(gps = { on -> editor = editor.copy(draft = editor.draft.copy(gps = on)) })
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        compose.onNodeWithText("Measure with GPS").assertIsDisplayed()
        compose.onNodeWithText("A measured distance, your pace", substring = true).assertIsDisplayed()
        compose.onNodeWithText("About 1 to 2% of the battery an hour", substring = true).assertIsDisplayed()
        assertThat(editor.draft.gps).isFalse()

        compose.onNodeWithTag(EditorTags.GPS).performClick()

        assertThat(editor.draft.gps).isTrue()
        assertThat(editor.changed).isTrue()
        snapshot("editor_gps")
    }

    @Test
    fun `where Passo will ask for the permission, the switch says it asks when the outing starts`() {
        val editor = state(SessionPlans.NEW.copy(gps = true))
            .copy(canMeasureWithGps = true, gpsReadiness = GpsReadiness.PERMISSION_NEEDED)
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        compose.onNodeWithText("A measured distance, your pace", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Passo asks for your location", substring = true).assertIsDisplayed()
        snapshot("editor_gps_asks")
    }

    @Test
    fun `on since a refusal, the switch says the steps count, and asks again once off and on`() {
        var editor by mutableStateOf(
            state(SessionPlans.NEW.copy(gps = true), isNew = false).copy(
                canMeasureWithGps = true,
                gpsReadiness = GpsReadiness.PERMISSION_NEEDED,
                gpsAnswer = GpsAnswer.REFUSED,
            ),
        )
        val actions = PlanEditorActions(gps = { on -> editor = editor.withGps(on) })
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = actions) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        // Not what it gives: it gives nothing as things stand, and the note does not pretend.
        compose.onNodeWithText("Passo is not allowed to read", substring = true).assertIsDisplayed()
        compose.onNodeWithText("A measured distance, your pace", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Passo asks for your location", substring = true).assertDoesNotExist()
        // Nor does the estimate's own note say the outing is measured with GPS.
        compose.onNodeWithText("measured with GPS", substring = true).assertDoesNotExist()
        assertThat(editor.measuresWithGps).isFalse()
        snapshot("editor_gps_not_allowed")

        // Off: the switch as anyone finds it.
        compose.onNodeWithTag(EditorTags.GPS).performClick()
        compose.onNodeWithText("Passo is not allowed to read", substring = true).assertDoesNotExist()
        compose.onNodeWithText("A measured distance, your pace", substring = true).assertIsDisplayed()

        // And on again: the reader's own asking, so Passo will ask at the start.
        compose.onNodeWithTag(EditorTags.GPS).performClick()
        assertThat(editor.gpsTurnedOn).isTrue()
        assertThat(editor.gpsNote).isEqualTo(GpsSwitchNote.ASKS_AT_START)
        compose.onNodeWithText("Passo asks for your location", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Passo is not allowed to read", substring = true).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h740dp-xxhdpi")
    fun `in Italian, the refusal's note fits a small phone`() {
        val editor = state(SessionPlans.NEW.copy(gps = true), isNew = false).copy(
            canMeasureWithGps = true,
            gpsReadiness = GpsReadiness.APPROXIMATE_ONLY,
            gpsAnswer = GpsAnswer.REFUSED,
        )
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        compose.onNodeWithText("Passo non ha il permesso", substring = true).assertIsDisplayed()
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_gps_not_allowed_it", maxScreens = 12)
    }

    @Test
    fun `none of the outings a first visit finds measures with GPS`() {
        assertThat(SessionPlans.PRESETS.none { it.gps }).isTrue()
        assertThat(SessionPlans.NEW.gps).isFalse()
    }

    @Test
    fun `on a phone its counter cannot wake, a silent outing with GPS says why it is kept awake`() {
        val silent = SessionPlans.NEW.copy(gps = true, vibrate = false, voice = SessionVoice.OFF)
        val editor = state(silent).copy(canMeasureWithGps = true, wakeUpCounter = false)
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.AWAKE))
        compose.onNodeWithText("so the GPS rests when you stop", substring = true).assertIsDisplayed()
        compose.onNodeWithText("so the signals arrive on time", substring = true).assertDoesNotExist()
    }

    @Test
    fun `with signals too, the note stays the signals' own`() {
        val editor = state(SessionPlans.NEW.copy(gps = true)).copy(canMeasureWithGps = true, wakeUpCounter = false)
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.AWAKE))
        compose.onNodeWithText("so the signals arrive on time", substring = true).assertIsDisplayed()
    }

    @Test
    fun `a phone with a wake-up counter keeps nothing awake for GPS, and says nothing`() {
        val silent = SessionPlans.NEW.copy(gps = true, vibrate = false, voice = SessionVoice.OFF)
        val editor = state(silent).copy(canMeasureWithGps = true, wakeUpCounter = true)
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.VOICE))
        compose.onNodeWithTag(EditorTags.AWAKE).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h740dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size, the editor with the GPS switch still reads`() {
        val editor = state(SessionPlans.NEW.copy(gps = true)).copy(canMeasureWithGps = true, wakeUpCounter = false)
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_gps_large_text", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h740dp-xxhdpi")
    fun `in Italian, the GPS switch fits a small phone`() {
        val editor = state(SessionPlans.NEW.copy(gps = true)).copy(canMeasureWithGps = true)
        compose.setContent { PassoTheme { PlanEditorScreen(editor, onBack = {}, actions = PlanEditorActions()) } }

        compose.onNodeWithTag(EditorTags.LIST).performScrollToNode(hasTestTag(EditorTags.GPS))
        compose.onNodeWithText("Misura con il GPS").assertIsDisplayed()
        compose.walkPage(hasTestTag(EditorTags.LIST), "editor_gps_it", maxScreens = 12)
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
