package com.callbackdev.passo.feature.sessions

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.passo.core.designsystem.components.GroupDivider
import com.callbackdev.passo.core.designsystem.components.GroupHeader
import com.callbackdev.passo.core.designsystem.components.IntervalBlocks
import com.callbackdev.passo.core.designsystem.components.SegmentLabel
import com.callbackdev.passo.core.designsystem.components.SettingsGroup
import com.callbackdev.passo.core.designsystem.components.StatusCard
import com.callbackdev.passo.core.designsystem.components.StatusTone
import com.callbackdev.passo.core.designsystem.components.StepButton
import com.callbackdev.passo.core.designsystem.components.SwitchRow
import com.callbackdev.passo.core.designsystem.components.ValueStepper
import com.callbackdev.passo.core.designsystem.format.format
import com.callbackdev.passo.core.designsystem.format.intensityDetail
import com.callbackdev.passo.core.designsystem.format.intensityLabel
import com.callbackdev.passo.core.designsystem.format.rememberMeasureFormatter
import com.callbackdev.passo.core.designsystem.format.sessionAmount
import com.callbackdev.passo.core.designsystem.format.sessionName
import com.callbackdev.passo.core.designsystem.format.unbrokenText
import com.callbackdev.passo.core.designsystem.format.unorphaned
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.GroupShape
import com.callbackdev.passo.core.designsystem.theme.ScreenMargin
import com.callbackdev.passo.core.designsystem.theme.padding
import com.callbackdev.passo.core.designsystem.theme.pageGutter
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.domain.routes.GpsSwitchNote
import com.callbackdev.passo.core.domain.sessions.SessionAmount
import com.callbackdev.passo.core.domain.sessions.SessionConstants
import com.callbackdev.passo.core.domain.sessions.SessionPlans
import com.callbackdev.passo.core.domain.sessions.SignalWake
import com.callbackdev.passo.core.domain.sessions.typicalCadence
import com.callbackdev.passo.core.model.IntervalSets
import com.callbackdev.passo.core.model.SessionGoalKind
import com.callbackdev.passo.core.model.SessionIntensity
import com.callbackdev.passo.core.model.SessionMarks
import com.callbackdev.passo.core.model.SessionMilestone
import com.callbackdev.passo.core.model.SessionVoice
import com.callbackdev.passo.core.tracking.SessionSpeech
import com.callbackdev.passo.core.tracking.VoiceAvailability

/** The outing editor for plan [planId] (null: a new one), with its draft in [viewModel]. */
@Composable
fun PlanEditorRoute(planId: Long?, onDone: () -> Unit, viewModel: PlanEditorViewModel = hiltViewModel()) {
    // Kept with this visit to the page: a rotation finds the draft where it was, a new visit starts
    // from the stored plan.
    var opened by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(planId) {
        viewModel.open(planId, again = opened)
        opened = true
    }
    DisposableEffect(Unit) { onDispose { viewModel.close() } }
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state?.takeIf { it.edits(planId) }
    PlanEditorScreen(
        state = current,
        onBack = onDone,
        actions = PlanEditorActions(
            rename = viewModel::rename,
            goalKind = viewModel::goalKind,
            kind = viewModel::kind,
            sets = viewModel::sets,
            tryInterval = viewModel::tryInterval,
            goalValue = viewModel::goalValue,
            nudge = viewModel::nudge,
            intensity = viewModel::intensity,
            milestone = viewModel::milestone,
            gps = viewModel::gps,
            vibrate = viewModel::vibrate,
            tryVibration = viewModel::tryVibration,
            tryEndedStill = viewModel::tryEndedStill,
            marks = viewModel::marks,
            tryMark = viewModel::tryMark,
            voice = viewModel::voice,
            tryVoice = viewModel::tryVoice,
            openVoiceSettings = { runCatching { context.startActivity(SessionSpeech.settingsIntent()) } },
            save = { viewModel.save(onDone) },
            delete = { viewModel.delete(onDone) },
        ),
    )
}

/** What the editor can ask for. */
class PlanEditorActions(
    val rename: (String) -> Unit = {},
    val goalKind: (SessionGoalKind) -> Unit = {},
    val kind: (EditorKind) -> Unit = {},
    val sets: ((IntervalSets) -> IntervalSets) -> Unit = {},
    val tryInterval: (Boolean) -> Unit = {},
    val goalValue: (Double) -> Unit = {},
    val nudge: (Boolean) -> Unit = {},
    val intensity: (SessionIntensity) -> Unit = {},
    val milestone: (SessionMilestone, Boolean) -> Unit = { _, _ -> },
    val gps: (Boolean) -> Unit = {},
    val vibrate: (Boolean) -> Unit = {},
    val tryVibration: (SessionMilestone) -> Unit = {},
    val tryEndedStill: () -> Unit = {},
    val marks: (SessionMarks) -> Unit = {},
    val tryMark: () -> Unit = {},
    val voice: (SessionVoice) -> Unit = {},
    val tryVoice: () -> Unit = {},
    val openVoiceSettings: () -> Unit = {},
    val save: () -> Unit = {},
    val delete: () -> Unit = {},
)

/**
 * One outing, made or changed (PLANNING.md §11 Phase 10), in the order it is thought of: its
 * name, its goal (one quantity, picked, never typed), its pace, what it comes to with the
 * reader's own step, then its signals, which can be felt here before they are chosen. Nothing is
 * written until Save; leaving with changes asks first.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanEditorScreen(
    state: PlanEditorState?,
    onBack: () -> Unit,
    actions: PlanEditorActions,
    modifier: Modifier = Modifier,
) {
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val leave = { if (state?.changed == true) confirmDiscard = true else onBack() }
    BackHandler(onBack = leave)
    // The bar takes its scrolled tone once the settings run under it, as on the Outings page: on
    // the page's own ground a line of text cut in half by the bar read as a fault.
    val scroll = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state?.isNew != false) R.string.editor_title_new else R.string.editor_title_edit,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = leave) {
                        Icon(PassoIcons.Back, contentDescription = stringResource(R.string.sessions_back))
                    }
                },
                actions = {
                    if (state != null && !state.isNew) {
                        IconButton(onClick = { confirmDelete = true }, modifier = Modifier.testTag(EditorTags.DELETE)) {
                            Icon(PassoIcons.Trash, contentDescription = stringResource(R.string.editor_delete))
                        }
                    }
                },
                windowInsets = TopAppBarDefaults.windowInsets.add(pageGutter(sideInsets = false).asInsets()),
                scrollBehavior = scroll,
            )
        },
        bottomBar = {
            if (state != null) {
                // The settings always run under Save: its bar wears the tone of a bar scrolled under.
                Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                    Button(
                        onClick = actions.save,
                        modifier = Modifier
                            .fillMaxWidth()
                            // Drawn edge to edge, the window no longer shrinks for the keyboard:
                            // the button rides on it, and the list above ends where it begins,
                            // so the last settings stay within reach while the name is typed.
                            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                            .padding(pageGutter(sideInsets = false))
                            .padding(horizontal = ScreenMargin, vertical = 12.dp)
                            .testTag(EditorTags.SAVE),
                    ) {
                        Text(stringResource(R.string.editor_save))
                    }
                }
            }
        },
    ) { padding ->
        if (state != null) EditorList(state, actions, Modifier.fillMaxSize().padding(padding))
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text(stringResource(R.string.editor_discard_title)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDiscard = false
                    onBack()
                }) { Text(stringResource(R.string.editor_discard)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) { Text(stringResource(R.string.editor_discard_keep)) }
            },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.editor_delete_title)) },
            text = { Text(stringResource(R.string.editor_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    actions.delete()
                }, modifier = Modifier.testTag(EditorTags.CONFIRM_DELETE)) {
                    Text(stringResource(R.string.editor_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.editor_cancel)) }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditorList(state: PlanEditorState, actions: PlanEditorActions, modifier: Modifier) {
    val res = LocalResources.current
    val format = rememberMeasureFormatter(state.units)
    val plan = state.draft
    LazyColumn(
        modifier = modifier.testTag(EditorTags.LIST),
        contentPadding = pageGutter(sideInsets = false).contentPadding(bottom = 24.dp),
    ) {
        item(key = "name") {
            OutlinedTextField(
                value = plan.name.orEmpty(),
                onValueChange = actions.rename,
                label = { Text(stringResource(R.string.editor_name)) },
                placeholder = { Text(res.sessionName(plan.copy(name = null))) },
                supportingText = { Text(stringResource(R.string.editor_name_note)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth().padding(
                    horizontal = ScreenMargin,
                    vertical = 8.dp,
                ).testTag(EditorTags.NAME),
            )
        }

        val kind = plan.editorKind
        val intervals = kind == EditorKind.INTERVALS
        // An open outing (Phase 21): no goal, so nothing to pick or estimate; its signals on the way
        // are its marks (21.2).
        val open = kind == EditorKind.OPEN
        item(key = "kind-header") { GroupHeader(stringResource(R.string.editor_kind)) }
        item(key = "kind") {
            val kinds = listOf(
                EditorKind.GOAL to R.string.editor_kind_goal,
                EditorKind.OPEN to R.string.editor_kind_open,
                EditorKind.INTERVALS to R.string.editor_kind_intervals,
            )
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(EditorTags.KIND),
            ) {
                kinds.forEachIndexed { index, (choice, label) ->
                    SegmentedButton(
                        selected = kind == choice,
                        onClick = { actions.kind(choice) },
                        shape = SegmentedButtonDefaults.itemShape(index, kinds.size),
                        // No check mark on any of the page's segmented rows: the fill says which is
                        // chosen (and so does the semantics), and four words must fit a narrow phone.
                        icon = {},
                        label = { SegmentLabel(stringResource(label)) },
                        modifier = Modifier.testTag("${EditorTags.KIND}-${choice.name}"),
                    )
                }
            }
        }
        if (open) {
            item(key = "open-about") { OpenAbout() }
        } else if (intervals) {
            item(key = "intervals-about") { IntervalsAbout() }
            item(key = "intervals-header") { GroupHeader(stringResource(R.string.editor_intervals)) }
            item(key = "intervals-sets") { IntervalSetsEditor(plan.intervals, format, actions) }
        } else {
            item(key = "goal-header") { GroupHeader(stringResource(R.string.editor_goal)) }
        }
        if (kind == EditorKind.GOAL) {
            item(key = "goal-kind") {
                val kinds = listOf(
                    SessionGoalKind.TIME to R.string.editor_goal_time,
                    SessionGoalKind.STEPS to R.string.editor_goal_steps,
                    SessionGoalKind.DISTANCE to R.string.editor_goal_distance,
                    SessionGoalKind.REST_OF_DAY to R.string.editor_goal_day,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(EditorTags.GOAL_KIND),
                ) {
                    kinds.forEachIndexed { index, (kind, label) ->
                        SegmentedButton(
                            selected = plan.goalKind == kind,
                            onClick = { actions.goalKind(kind) },
                            shape = SegmentedButtonDefaults.itemShape(index, kinds.size),
                            icon = {},
                            label = { SegmentLabel(stringResource(label)) },
                        )
                    }
                }
            }
        }
        if (kind == EditorKind.GOAL) item(key = "goal-value") { GoalValue(state, format, actions) }

        item(key = "pace-header") {
            GroupHeader(stringResource(if (intervals) R.string.editor_fast_pace else R.string.editor_pace))
        }
        item(key = "pace") {
            SettingsGroup(modifier = Modifier.selectableGroup()) {
                // A fast interval has a pace to keep, or it says nothing.
                SessionIntensity.entries.filter { !intervals || it != SessionIntensity.FREE }.forEach { intensity ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = plan.intensity == intensity,
                                onClick = { actions.intensity(intensity) },
                                role = Role.RadioButton,
                            )
                            .padding(horizontal = ScreenMargin, vertical = 12.dp)
                            .testTag("${EditorTags.PACE}-${intensity.name}"),
                    ) {
                        RadioButton(selected = plan.intensity == intensity, onClick = null)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(res.intensityLabel(intensity), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                res.intensityDetail(intensity).unorphaned(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // An open outing comes to what is walked: nothing to estimate before it.
        if (!open) {
            item(key = "estimate-header") { GroupHeader(stringResource(R.string.editor_estimate_title)) }
            item(key = "estimate") { Estimate(state, format) }
        }

        // After what the outing comes to, how that is known: estimated from the steps, or
        // measured. Absent on a phone with no satellite receiver: nothing to offer there.
        if (state.canMeasureWithGps) {
            item(key = "measure-header") { GroupHeader(stringResource(R.string.editor_measure)) }
            item(key = "gps") {
                SettingsGroup {
                    SwitchRow(
                        label = stringResource(R.string.editor_gps),
                        note = gpsNote(state.gpsNote),
                        checked = plan.gps,
                        onChange = actions.gps,
                        icon = PassoIcons.Gps,
                        modifier = Modifier.testTag(EditorTags.GPS),
                    )
                }
            }
        }

        item(key = "signals-header") { GroupHeader(stringResource(R.string.editor_signals)) }
        item(key = "signals") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = ScreenMargin),
            ) {
                Text(
                    stringResource(
                        when (kind) {
                            EditorKind.INTERVALS -> R.string.editor_intervals_signals_note
                            EditorKind.OPEN -> R.string.editor_open_signals_note
                            EditorKind.GOAL -> R.string.editor_signals_note
                        },
                    ).unorphaned(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                if (kind == EditorKind.GOAL) MilestoneChips(plan.milestones, format, actions)
                if (open) MarkChoice(plan.marksInForce, state.imperial, actions)
            }
        }
        if (state.canVibrate) {
            item(key = "vibrate") {
                SettingsGroup(modifier = Modifier.padding(top = 12.dp)) {
                    SwitchRow(
                        label = stringResource(R.string.editor_vibrate),
                        note = stringResource(R.string.editor_vibrate_silent).unorphaned(),
                        checked = plan.vibrate,
                        onChange = actions.vibrate,
                        icon = PassoIcons.Vibrate,
                        modifier = Modifier.testTag(EditorTags.VIBRATE),
                    )
                    if (plan.vibrate) {
                        GroupDivider()
                        SignalLegend(
                            format = format,
                            intervals = intervals,
                            open = open,
                            mark = plan.marksInForce.takeIf { open },
                            imperial = state.imperial,
                            onTryMark = actions.tryMark,
                            onTry = actions.tryVibration,
                            onTryInterval = actions.tryInterval,
                            onTryEndedStill = actions.tryEndedStill,
                        )
                    }
                }
            }
        }
        item(key = "voice") { VoiceChoice(state, actions) }
        // A plan with GPS on a phone that has no receiver (one brought by an import), or whose
        // permission the reader refused, measures nothing there, and keeps nothing awake for it.
        val measured = plan.copy(gps = state.measuresWithGps)
        if (SignalWake.neededFor(measured, wakeUpCounter = state.wakeUpCounter)) {
            // With signals the reason is the reader's to feel; with none, it is the receiver's.
            val forSignals = SignalWake.neededFor(measured.copy(gps = false), wakeUpCounter = state.wakeUpCounter)
            item(key = "awake") {
                AwakeNote(if (forSignals) R.string.editor_awake_note else R.string.editor_awake_note_gps)
            }
        }
    }
}

/**
 * What «Measure with GPS» says under it. What it gives, then what it costs, each on its own
 * line; where Passo will ask for the permission, that it does so when the outing starts; and
 * after a refusal, with the switch still on, that the outing counts from the steps and how to
 * be asked again. The switch is never on, without a word, over an outing left to the steps.
 */
@Composable
private fun gpsNote(note: GpsSwitchNote): String {
    val plain = stringResource(R.string.editor_gps_gives).unorphaned() + "\n" +
        stringResource(R.string.editor_gps_costs).unorphaned()
    return when (note) {
        GpsSwitchNote.PLAIN -> plain
        GpsSwitchNote.ASKS_AT_START -> plain + "\n" + stringResource(R.string.editor_gps_asks).unorphaned()
        GpsSwitchNote.NOT_ALLOWED -> stringResource(R.string.editor_gps_not_allowed).unorphaned()
    }
}

/**
 * An open outing's mark on the way (Phase 21.2): a kilometre (a mile for a reader who walks in
 * miles), ten minutes, or none, with what the one chosen means under it. The one in force is shown
 * as chosen: until the reader picks, it follows «Measure with GPS», the kilometre with it and ten
 * minutes without, and the reader's own pick is kept whatever the switch does after it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarkChoice(marks: SessionMarks, imperial: Boolean, actions: PlanEditorActions) {
    val choices = listOf(
        SessionMarks.DISTANCE to if (imperial) R.string.editor_marks_mile else R.string.editor_marks_km,
        SessionMarks.TIME to R.string.editor_marks_time,
        SessionMarks.NONE to R.string.editor_marks_none,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().testTag(EditorTags.MARKS)) {
            choices.forEachIndexed { index, (choice, label) ->
                SegmentedButton(
                    selected = marks == choice,
                    onClick = { actions.marks(choice) },
                    shape = SegmentedButtonDefaults.itemShape(index, choices.size),
                    icon = {},
                    label = { SegmentLabel(stringResource(label)) },
                    modifier = Modifier.testTag("${EditorTags.MARKS}-${choice.name}"),
                )
            }
        }
        val note = when (marks) {
            SessionMarks.DISTANCE -> if (imperial) R.string.editor_marks_mile_note else R.string.editor_marks_km_note

            SessionMarks.TIME -> R.string.editor_marks_time_note

            // None: the sentence above already says what is told, the end and the cap's question.
            SessionMarks.NONE -> null
        }
        if (note != null) {
            Text(
                stringResource(note).unorphaned(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp).testTag(EditorTags.MARKS_NOTE),
            )
        }
    }
}

/**
 * The shares of the goal the reader picks. The goal itself is always told, and the sentence above
 * the chips says so: set among them in the accent's colour, it read as a button that did nothing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MilestoneChips(milestones: Set<SessionMilestone>, format: MeasureFormatter, actions: PlanEditorActions) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SessionMilestone.CHOOSABLE.forEach { milestone ->
            val on = milestone in milestones
            FilterChip(
                selected = on,
                onClick = { actions.milestone(milestone, !on) },
                label = { Text(format.percent(milestone.percent / 100.0)) },
                leadingIcon = if (on) {
                    {
                        Icon(PassoIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    null
                },
                modifier = Modifier.testTag("${EditorTags.MILESTONE}-${milestone.percent}"),
            )
        }
    }
}

/** The goal's value, picked on its steps; for the rest of the day, what it means now. */
@Composable
private fun GoalValue(state: PlanEditorState, format: MeasureFormatter, actions: PlanEditorActions) {
    val res = LocalResources.current
    val plan = state.draft
    Column(modifier = Modifier.padding(horizontal = ScreenMargin, vertical = 12.dp)) {
        if (plan.goalKind == SessionGoalKind.REST_OF_DAY) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = GroupShape,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.editor_day_note), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = if (state.restOfDaySteps >=
                            com.callbackdev.passo.core.domain.sessions.SessionConstants.MIN_REST_OF_DAY_STEPS
                        ) {
                            stringResource(
                                R.string.editor_day_now,
                                res.sessionAmount(
                                    SessionAmount(SessionGoalKind.STEPS, state.restOfDaySteps.toDouble()),
                                    format,
                                ),
                            )
                        } else {
                            stringResource(R.string.editor_day_met)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return
        }
        val range = SessionPlans.range(plan.goalKind)
        val amount = res.sessionAmount(SessionAmount(plan.goalKind, plan.goalValue.toDouble()), format)
        ValueStepper(
            value = plan.goalValue.toFloat(),
            range = range.first.toFloat()..range.last.toFloat(),
            text = amount,
            onValueChange = { actions.goalValue(it.toDouble()) },
            onDecrease = { actions.nudge(false) },
            onIncrease = { actions.nudge(true) },
            decreaseLabel = stringResource(R.string.editor_less),
            increaseLabel = stringResource(R.string.editor_more),
            caption = stringResource(
                when (plan.goalKind) {
                    SessionGoalKind.TIME -> R.string.editor_time_note
                    SessionGoalKind.DISTANCE -> R.string.editor_distance_note
                    else -> R.string.editor_steps_note
                },
            ),
            modifier = Modifier.testTag(EditorTags.VALUE),
        )
    }
}

/** «About 2,000 steps and 1.40 km, with your step of 73 cm», in the quantities the goal is not in. */
@Composable
private fun Estimate(state: PlanEditorState, format: MeasureFormatter) {
    val res = LocalResources.current
    val plan = state.draft
    val estimate = SessionPlans.estimate(plan, state.lengths, state.restOfDaySteps)
    val steps = res.sessionAmount(SessionAmount(SessionGoalKind.STEPS, estimate.steps.toDouble()), format)
    val distance = res.format(format.distance(estimate.distanceMeters))
    val minutes = res.format(format.minutes(estimate.minutes))
    val (first, second) = when (plan.goalKind) {
        SessionGoalKind.TIME, SessionGoalKind.INTERVALS -> steps to distance

        SessionGoalKind.DISTANCE -> steps to minutes

        SessionGoalKind.STEPS, SessionGoalKind.REST_OF_DAY -> distance to minutes

        // Not shown for an open plan, which has nothing to estimate: the minutes' two others.
        SessionGoalKind.OPEN -> steps to distance
    }
    val running =
        plan.intensity.typicalCadence >= com.callbackdev.passo.core.domain.metrics.MetricsConstants.RUNNING_CADENCE
    // Its number and unit held together, and with the word before them: the sentence never ends
    // on a lone «cm».
    val step = format.stepLength(state.lengths.forCadence(plan.intensity.typicalCadence)).unbrokenText()
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = GroupShape,
        modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenMargin).testTag(EditorTags.ESTIMATE),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(
                    if (running) R.string.editor_estimate_run else R.string.editor_estimate,
                    first,
                    second,
                    step,
                ).unorphaned(),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                // What measures the outing itself: the note must stay true with GPS on.
                text = stringResource(
                    if (state.measuresWithGps) {
                        R.string.editor_estimate_note_gps
                    } else {
                        R.string.editor_estimate_note
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Whether the outing also speaks, and where: never, through headphones, or out loud when the
 * phone is not silenced. What the phone can do about it is said under it: the voice to hear
 * first, or the one to install.
 */
@Composable
private fun VoiceChoice(state: PlanEditorState, actions: PlanEditorActions) {
    val voice = state.draft.voice
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
        SettingsGroup {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = ScreenMargin, vertical = 14.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        PassoIcons.Voice,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(stringResource(R.string.editor_voice), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = stringResource(
                                when (voice) {
                                    SessionVoice.OFF -> R.string.editor_voice_off_note

                                    SessionVoice.HEADPHONES -> if (state.draft.goalKind == SessionGoalKind.INTERVALS) {
                                        R.string.editor_intervals_voice_note
                                    } else {
                                        R.string.editor_voice_headphones_note
                                    }

                                    SessionVoice.ALWAYS -> R.string.editor_voice_always_note
                                },
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                val choices = listOf(
                    SessionVoice.OFF to R.string.editor_voice_off,
                    SessionVoice.HEADPHONES to R.string.editor_voice_headphones,
                    SessionVoice.ALWAYS to R.string.editor_voice_always,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().testTag(EditorTags.VOICE)) {
                    choices.forEachIndexed { index, (choice, label) ->
                        SegmentedButton(
                            selected = voice == choice,
                            onClick = { actions.voice(choice) },
                            shape = SegmentedButtonDefaults.itemShape(index, choices.size),
                            icon = {},
                            label = { SegmentLabel(stringResource(label)) },
                            modifier = Modifier.testTag("${EditorTags.VOICE}-${choice.name}"),
                        )
                    }
                }
            }
        }
        if (voice != SessionVoice.OFF) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = ScreenMargin + 4.dp),
            ) {
                when (state.voiceAvailability) {
                    VoiceAvailability.READY, VoiceAvailability.UNKNOWN -> {
                        Text(
                            stringResource(R.string.editor_voice_offline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AssistChip(
                                onClick = actions.tryVoice,
                                enabled = state.voiceAvailability == VoiceAvailability.READY,
                                label = { Text(stringResource(R.string.editor_voice_try)) },
                                leadingIcon = {
                                    Icon(
                                        PassoIcons.Voice,
                                        contentDescription = null,
                                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                                    )
                                },
                                modifier = Modifier.testTag(EditorTags.TRY_VOICE),
                            )
                            // Which voice (male or female, and its accent) is the system's choice,
                            // made by ear with its samples: Passo cannot tell the voices apart.
                            TextButton(
                                onClick = actions.openVoiceSettings,
                                modifier = Modifier.testTag(EditorTags.CHANGE_VOICE),
                            ) { Text(stringResource(R.string.editor_voice_change)) }
                        }
                    }

                    VoiceAvailability.NO_OFFLINE_VOICE -> {
                        Text(
                            stringResource(R.string.editor_voice_missing),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = actions.openVoiceSettings) {
                            Text(stringResource(R.string.editor_voice_install))
                        }
                    }

                    VoiceAvailability.NO_ENGINE -> Text(
                        stringResource(R.string.editor_voice_no_engine),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * Each signal with its pattern drawn beside it, and felt at a touch before it is chosen: the
 * patterns are learned here, not on the road. The end by a long stop too, the one that comes
 * unexpected and most needs to be told from the goal. A legend in the place of a paragraph that
 * listed the patterns and a row of chips to try them: one line a signal, read at a glance.
 */
@Composable
private fun SignalLegend(
    format: MeasureFormatter,
    intervals: Boolean,
    open: Boolean,
    mark: SessionMarks?,
    imperial: Boolean,
    onTryMark: () -> Unit,
    onTry: (SessionMilestone) -> Unit,
    onTryInterval: (Boolean) -> Unit,
    onTryEndedStill: () -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = 4.dp)) {
        Text(
            stringResource(R.string.editor_try),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = ScreenMargin, end = ScreenMargin, top = 12.dp, bottom = 2.dp),
        )
        if (intervals) {
            SignalRow(
                label = stringResource(R.string.editor_try_faster),
                pattern = List(FASTER_TAPS) { Pulse.TAP },
                spoken = stringResource(R.string.editor_pulse_taps),
                onTry = { onTryInterval(true) },
                tag = "${EditorTags.TRY_INTERVAL}-true",
            )
            SignalRow(
                label = stringResource(R.string.editor_try_slower),
                pattern = listOf(Pulse.MEDIUM, Pulse.TAP),
                spoken = stringResource(R.string.editor_pulse_ease),
                onTry = { onTryInterval(false) },
                tag = "${EditorTags.TRY_INTERVAL}-false",
            )
        }
        // An interval walk's only share is its goal; an open outing has neither shares nor goal,
        // and its two long pulses (the end by itself, the question before its cap) are below.
        SessionMilestone.entries.filter { !open && (!intervals || it == SessionMilestone.GOAL) }.forEach { milestone ->
            val goal = milestone == SessionMilestone.GOAL
            val count = SessionMilestone.CHOOSABLE.indexOf(milestone) + 1
            SignalRow(
                label = if (goal) {
                    stringResource(R.string.editor_try_goal)
                } else {
                    stringResource(R.string.editor_try_share, format.percent(milestone.percent / 100.0))
                },
                pattern = if (goal) listOf(Pulse.LONG) else List(count) { Pulse.SHORT },
                spoken = if (goal) {
                    stringResource(R.string.editor_pulse_long)
                } else {
                    pluralStringResource(R.plurals.editor_pulse_short, count, count)
                },
                onTry = { onTry(milestone) },
                tag = "${EditorTags.TRY}-${milestone.percent}",
            )
        }
        // An open outing's mark (Phase 21.2): one short pulse, the one it tells on the way.
        if (mark != null && mark != SessionMarks.NONE) {
            SignalRow(
                label = stringResource(
                    when {
                        mark == SessionMarks.TIME -> R.string.editor_try_mark_time
                        imperial -> R.string.editor_try_mark_mile
                        else -> R.string.editor_try_mark_km
                    },
                ),
                pattern = listOf(Pulse.SHORT),
                spoken = pluralStringResource(R.plurals.editor_pulse_short, 1, 1),
                onTry = onTryMark,
                tag = EditorTags.TRY_MARK,
            )
        }
        SignalRow(
            label = stringResource(R.string.editor_try_ended_still),
            pattern = listOf(Pulse.LONG, Pulse.LONG),
            spoken = stringResource(R.string.editor_pulse_long_two),
            onTry = onTryEndedStill,
            tag = EditorTags.TRY_ENDED_STILL,
        )
    }
}

/** Material's text button pads its label by this much on each side. */
private val TEXT_BUTTON_PADDING = 12.dp

/** A pulse of a signal as the legend draws it: as long as it lasts, near enough. */
private enum class Pulse(val width: Dp, val height: Dp) {
    TAP(5.dp, 5.dp),
    SHORT(8.dp, 8.dp),
    MEDIUM(18.dp, 8.dp),
    LONG(28.dp, 8.dp),
}

/** «Faster» is four quick taps (`SessionHaptics.intervalPattern`). */
private const val FASTER_TAPS = 4

/** A signal: its name, its pattern drawn (and said in words to TalkBack), a touch to feel it. */
@Composable
private fun SignalRow(label: String, pattern: List<Pulse>, spoken: String, onTry: () -> Unit, tag: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClickLabel = stringResource(R.string.editor_try_action), role = Role.Button, onClick = onTry)
            .padding(horizontal = ScreenMargin, vertical = 8.dp)
            .testTag(tag),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(spoken) },
        ) {
            pattern.forEach { pulse ->
                Box(
                    Modifier
                        .size(pulse.width, pulse.height)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                )
            }
        }
    }
}

/**
 * What an open outing is, under «None» (Phase 21): it counts until it is stopped, and a forgotten
 * one ends by itself at the last step. One sentence, with the way that runs on beside it, as the
 * interval walk's note has its blocks.
 */
@Composable
private fun OpenAbout() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = GroupShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenMargin, vertical = 8.dp)
            .testTag(EditorTags.OPEN_ABOUT),
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(
                PassoIcons.OpenOuting,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Text(
                stringResource(R.string.editor_open_about).unorphaned(),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * What the Japanese interval walk is, where it is chosen: in two lines, on the page's own quiet
 * ground, with the rest (the study's sentence, how Passo walks it) a touch away. Whole and in the
 * accent's container it was twelve lines in the tone of a warning, and it pushed the sets it
 * introduces off the first screen.
 */
@Composable
private fun IntervalsAbout() {
    var whole by rememberSaveable { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = GroupShape,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenMargin, vertical = 8.dp)
            .testTag(EditorTags.INTERVALS_ABOUT),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                PassoIcons.Intervals,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.editor_intervals_about_title),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { heading() },
                )
                if (whole) {
                    Text(
                        stringResource(R.string.editor_intervals_about).unorphaned(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.editor_intervals_how).unorphaned(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        stringResource(R.string.editor_intervals_brief).unorphaned(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Its label on the line the sentences start on: a text button's own padding, taken back.
                TextButton(
                    onClick = { whole = !whole },
                    modifier = Modifier.offset(x = -TEXT_BUTTON_PADDING).testTag(EditorTags.INTERVALS_MORE),
                ) {
                    Text(
                        stringResource(
                            if (whole) R.string.editor_intervals_about_less else R.string.editor_intervals_about_more,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * The sets, picked with a step down and a step up each (three sliders would crowd the page): the
 * slow minutes, the fast ones, how many sets, a line each. Under them the shape of the outing as
 * it will be walked, its length with what a set is, and the way back to the protocol's
 * 5 × (3 + 3). A note under each name broke in two in the narrow column the steppers left it.
 */
@Composable
private fun IntervalSetsEditor(sets: IntervalSets, format: MeasureFormatter, actions: PlanEditorActions) {
    val res = LocalResources.current
    val minutes = SessionConstants.INTERVAL_MINUTES_RANGE
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsGroup {
            CountRow(
                label = stringResource(R.string.editor_intervals_slow),
                value = res.format(format.minutes(sets.slowMinutes)),
                canLess = sets.slowMinutes > minutes.first,
                canMore = sets.slowMinutes < minutes.last,
                onLess = { actions.sets { it.copy(slowMinutes = it.slowMinutes - 1) } },
                onMore = { actions.sets { it.copy(slowMinutes = it.slowMinutes + 1) } },
                tag = EditorTags.SLOW,
            )
            GroupDivider()
            CountRow(
                label = stringResource(R.string.editor_intervals_fast),
                value = res.format(format.minutes(sets.fastMinutes)),
                canLess = sets.fastMinutes > minutes.first,
                canMore = sets.fastMinutes < minutes.last,
                onLess = { actions.sets { it.copy(fastMinutes = it.fastMinutes - 1) } },
                onMore = { actions.sets { it.copy(fastMinutes = it.fastMinutes + 1) } },
                tag = EditorTags.FAST,
            )
            GroupDivider()
            CountRow(
                label = stringResource(R.string.editor_intervals_sets),
                value = format.integer(sets.sets.toLong()),
                canLess = sets.sets > SessionConstants.INTERVAL_SETS_RANGE.first,
                canMore = sets.sets < SessionConstants.INTERVAL_SETS_RANGE.last,
                onLess = { actions.sets { it.copy(sets = it.sets - 1) } },
                onMore = { actions.sets { it.copy(sets = it.sets + 1) } },
                tag = EditorTags.SETS,
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = ScreenMargin + 4.dp),
        ) {
            IntervalBlocks(
                sets = sets,
                progress = 0f,
                color = MaterialTheme.colorScheme.primary,
                plan = true,
                modifier = Modifier.clearAndSetSemantics {}.testTag(EditorTags.BLOCKS),
            )
            Text(
                stringResource(R.string.editor_intervals_total, res.format(format.minutes(sets.totalMinutes)))
                    .unorphaned(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (sets != IntervalSets()) {
                TextButton(
                    onClick = { actions.sets { IntervalSets() } },
                    modifier = Modifier.testTag(EditorTags.PROTOCOL),
                ) { Text(stringResource(R.string.editor_intervals_protocol)) }
            }
        }
    }
}

/** A count picked with a step down and a step up: its name, then − value +, on one line. */
@Composable
private fun CountRow(
    label: String,
    value: String,
    canLess: Boolean,
    canMore: Boolean,
    onLess: () -> Unit,
    onMore: () -> Unit,
    tag: String,
) {
    val locale = LocalResources.current.configuration.locales[0]
    val name = label.lowercase(locale)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenMargin, end = 8.dp, top = 4.dp, bottom = 4.dp)
            .testTag(tag),
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        StepButton(
            icon = PassoIcons.Minus,
            label = stringResource(R.string.editor_intervals_fewer, name),
            onClick = onLess,
            enabled = canLess,
            modifier = Modifier.testTag("$tag-less"),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 48.dp).semantics { stateDescription = "$label: $value" },
        )
        StepButton(
            icon = PassoIcons.Plus,
            label = stringResource(R.string.editor_intervals_more, name),
            onClick = onMore,
            enabled = canMore,
            modifier = Modifier.testTag("$tag-more"),
        )
    }
}

/**
 * On a phone whose step counter cannot wake it, an outing with signals keeps it awake while it
 * counts: said once, plainly, where the signals are chosen, with what it costs. Not a warning:
 * it is how the signals arrive on time, and turning them off turns it off.
 */
@Composable
private fun AwakeNote(note: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ScreenMargin + 4.dp, end = ScreenMargin, top = 12.dp)
            .testTag(EditorTags.AWAKE),
    ) {
        Icon(
            PassoIcons.Battery,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Text(
            stringResource(note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Hooks for the UI tests. */
object EditorTags {
    const val LIST = "editor_list"
    const val NAME = "editor_name"
    const val GOAL_KIND = "editor_goal_kind"
    const val VALUE = "editor_value"
    const val PACE = "editor_pace"
    const val ESTIMATE = "editor_estimate"
    const val MILESTONE = "editor_milestone"
    const val VIBRATE = "editor_vibrate"
    const val GPS = "editor_gps"
    const val TRY = "editor_try"
    const val TRY_ENDED_STILL = "editor_try_ended_still"
    const val VOICE = "editor_voice"
    const val TRY_VOICE = "editor_try_voice"
    const val CHANGE_VOICE = "editor_change_voice"
    const val SAVE = "editor_save"
    const val DELETE = "editor_delete"
    const val CONFIRM_DELETE = "editor_confirm_delete"
    const val KIND = "editor_kind"
    const val OPEN_ABOUT = "editor_open_about"
    const val INTERVALS_ABOUT = "editor_intervals_about"
    const val INTERVALS_MORE = "editor_intervals_more"
    const val SLOW = "editor_slow"
    const val FAST = "editor_fast"
    const val SETS = "editor_sets"
    const val BLOCKS = "editor_blocks"
    const val PROTOCOL = "editor_protocol"
    const val TRY_INTERVAL = "editor_try_interval"
    const val MARKS = "editor_marks"
    const val MARKS_NOTE = "editor_marks_note"
    const val TRY_MARK = "editor_try_mark"
    const val AWAKE = "editor_awake"
}
