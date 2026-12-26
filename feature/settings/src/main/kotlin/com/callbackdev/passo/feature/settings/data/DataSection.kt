package com.callbackdev.passo.feature.settings.data

import android.net.Uri
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.callbackdev.passo.core.designsystem.components.GroupDivider
import com.callbackdev.passo.core.designsystem.components.SettingsGroup
import com.callbackdev.passo.core.designsystem.components.StatusCard
import com.callbackdev.passo.core.designsystem.components.StatusTone
import com.callbackdev.passo.core.designsystem.components.SwitchRow
import com.callbackdev.passo.core.designsystem.components.ValueRow
import com.callbackdev.passo.core.designsystem.format.clockTime
import com.callbackdev.passo.core.designsystem.format.elided
import com.callbackdev.passo.core.designsystem.format.shortDateWithYear
import com.callbackdev.passo.core.designsystem.icons.PassoIcons
import com.callbackdev.passo.core.designsystem.theme.ScreenMargin
import com.callbackdev.passo.core.domain.backup.CopyFailureReason
import com.callbackdev.passo.core.domain.backup.CsvTable
import com.callbackdev.passo.core.domain.format.MeasureFormatter
import com.callbackdev.passo.core.model.UnitSystem
import com.callbackdev.passo.feature.settings.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** What the data rows can ask for. */
class DataActions(
    val writeBackup: (Uri, Boolean) -> Unit = { _, _ -> },
    val writeTable: (CsvTable, Uri) -> Unit = { _, _ -> },
    val readBackup: (Uri) -> Unit = {},
    val confirmImport: (Boolean) -> Unit = {},
    val cancelImport: () -> Unit = {},
    val dismissOutcome: () -> Unit = {},
    val deleteRoutes: () -> Unit = {},
    val startCopies: (Uri) -> Unit = {},
    val stopCopies: () -> Unit = {},
    val openRoutes: () -> Unit = {},
    val backupFileName: () -> String = { "passo-backup.json" },
    val tableFileName: (CsvTable) -> String = { "passo-${it.name.lowercase()}.csv" },
)

/**
 * The file pickers and the choice of table, held by the screen rather than by the rows: the rows
 * live in a lazy list and leave the composition when scrolled away, and a picker's answer or a
 * dialog must not leave with them.
 */
@Stable
internal class DataFiles(
    val saveBackup: () -> Unit,
    val openBackup: () -> Unit,
    val chooseTable: () -> Unit,
    val chooseFolder: () -> Unit,
    internal val tableDialog: MutableState<Boolean>,
    internal val table: MutableState<CsvTable>,
    internal val saveTable: () -> Unit,
    internal val withRoutes: MutableState<Boolean>,
    internal val deleteRoutesDialog: MutableState<Boolean>,
)

@Composable
internal fun rememberDataFiles(actions: DataActions): DataFiles {
    val tableDialog = rememberSaveable { mutableStateOf(false) }
    val table = rememberSaveable { mutableStateOf(CsvTable.DAYS) }
    // Off each time the page opens: a file with places in it is asked for, never a habit.
    val withRoutes = rememberSaveable { mutableStateOf(false) }
    val deleteRoutesDialog = rememberSaveable { mutableStateOf(false) }
    val createBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(JSON)) { uri ->
        if (uri != null) actions.writeBackup(uri, withRoutes.value)
    }
    val createTable = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(CSV)) { uri ->
        if (uri != null) actions.writeTable(table.value, uri)
    }
    val openBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) actions.readBackup(uri)
    }
    val openFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) actions.startCopies(uri)
    }
    return remember(actions) {
        DataFiles(
            saveBackup = { runCatching { createBackup.launch(actions.backupFileName()) } },
            // Some file apps call a .json file text, or nothing at all: all three are offered.
            openBackup = { runCatching { openBackup.launch(arrayOf(JSON, "text/plain", "application/octet-stream")) } },
            chooseTable = { tableDialog.value = true },
            chooseFolder = { runCatching { openFolder.launch(null) } },
            tableDialog = tableDialog,
            table = table,
            saveTable = { runCatching { createTable.launch(actions.tableFileName(table.value)) } },
            withRoutes = withRoutes,
            deleteRoutesDialog = deleteRoutesDialog,
        )
    }
}

/**
 * Your data (PLANNING.md §11 Phase 7, ADR 0011): the backup, the import and the spreadsheet
 * tables, and the copy Passo makes by itself, each a row that says what it carries before it is tapped. The system's file picker
 * chooses where a file goes or comes from, so no storage permission is asked and Passo sends
 * nothing anywhere. What an export or import came to is a card over the rows, which stays until
 * it is put away; an import is shown, with what it will do, before anything is written.
 *
 * A phone that keeps routes (the outings measured with GPS, Phase 16) has three rows more, and a
 * phone that keeps none has none of them: «With the routes», off each time, which puts where the
 * reader walked in the backup's file; «Your routes», which says how many there are and what they
 * weigh, and opens «Your outings» on the ones that hold them (Phase 23.2), to see each and delete
 * one from its page; and «Delete all routes», which asks before it does.
 */
@Composable
internal fun DataGroup(state: DataUiState, format: MeasureFormatter, files: DataFiles, actions: DataActions) {
    val idle = state.task == null
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.outcome?.let { OutcomeCard(it, format, actions.dismissOutcome) }
        if (idle) state.copies.failure?.let { CopiesStoppedCard(it.reason, files.chooseFolder) }
        SettingsGroup {
            ValueRow(
                label = stringResource(R.string.data_backup),
                value = when (state.task) {
                    DataTask.WRITING_BACKUP -> stringResource(R.string.data_busy_writing)
                    else -> backupNote(state, format)
                },
                icon = PassoIcons.Export,
                enabled = idle,
                onClick = files.saveBackup,
                modifier = Modifier.testTag(DataTags.BACKUP),
            )
            if (state.contents.routes > 0) {
                GroupDivider()
                SwitchRow(
                    label = stringResource(R.string.data_with_routes),
                    checked = files.withRoutes.value,
                    onChange = { files.withRoutes.value = it },
                    note = stringResource(R.string.data_with_routes_note),
                    icon = PassoIcons.Gps,
                    modifier = Modifier.testTag(DataTags.WITH_ROUTES),
                )
            }
            GroupDivider()
            CopiesRows(state, idle, files.chooseFolder, actions.stopCopies)
            GroupDivider()
            ValueRow(
                label = stringResource(R.string.data_import),
                value = when (state.task) {
                    DataTask.READING -> stringResource(R.string.data_busy_reading)
                    DataTask.IMPORTING -> stringResource(R.string.data_busy_importing)
                    else -> stringResource(R.string.data_import_note)
                },
                icon = PassoIcons.Import,
                enabled = idle,
                onClick = files.openBackup,
                modifier = Modifier.testTag(DataTags.IMPORT),
            )
            GroupDivider()
            ValueRow(
                label = stringResource(R.string.data_table),
                value = if (state.task == DataTask.WRITING_TABLE) {
                    stringResource(R.string.data_busy_writing)
                } else {
                    stringResource(R.string.data_table_note)
                },
                icon = PassoIcons.Table,
                enabled = idle,
                onClick = files.chooseTable,
                modifier = Modifier.testTag(DataTags.TABLE),
            )
            if (state.contents.deletableRoutes > 0) {
                GroupDivider()
                // The routes of the outings that are over: the ones «Your outings» lists, and the
                // ones «Delete all routes» deletes.
                ValueRow(
                    label = stringResource(R.string.data_routes_list),
                    value = stringResource(
                        R.string.data_routes_list_note,
                        pluralStringResource(
                            R.plurals.data_routes,
                            state.contents.deletableRoutes,
                            format.steps(state.contents.deletableRoutes),
                        ),
                        Formatter.formatShortFileSize(LocalContext.current, state.contents.deletableBytes),
                    ),
                    icon = PassoIcons.Way,
                    trailing = true,
                    onClick = actions.openRoutes,
                    modifier = Modifier.testTag(DataTags.ROUTES),
                )
                GroupDivider()
                ValueRow(
                    label = stringResource(R.string.data_delete_routes),
                    value = stringResource(R.string.data_delete_routes_note),
                    icon = PassoIcons.Trash,
                    enabled = idle,
                    onClick = { files.deleteRoutesDialog.value = true },
                    modifier = Modifier.testTag(DataTags.DELETE_ROUTES),
                )
            }
        }
    }
}

/**
 * The automatic copy (docs/adr/0017-automatic-copy.md): off, what it would do; on, when the last
 * was written and where they go, with the one thing a folder of this phone's cannot do.
 */
@Composable
private fun CopiesRows(state: DataUiState, idle: Boolean, chooseFolder: () -> Unit, stop: () -> Unit) {
    val folder = state.copies.folder
    val last = state.copies.lastCopyAt?.atZone(ZoneId.systemDefault())
    SwitchRow(
        label = stringResource(R.string.data_copies),
        checked = folder != null,
        // On only once a folder is picked: the switch follows the state, not the finger.
        onChange = { on ->
            when {
                !idle -> Unit
                on -> chooseFolder()
                else -> stop()
            }
        },
        note = when {
            state.task == DataTask.WRITING_COPY -> stringResource(R.string.data_busy_writing)

            folder == null && state.contents.routes > 0 -> stringResource(R.string.data_copies_note_routes)

            folder == null -> stringResource(R.string.data_copies_note)

            last == null -> stringResource(R.string.data_copies_none)

            else -> stringResource(
                R.string.data_copies_last,
                shortDateWithYear(last.toLocalDate()),
                clockTime(last.hour * 60 + last.minute),
            ).elided()
        },
        icon = PassoIcons.Clock,
        modifier = Modifier.testTag(DataTags.COPIES),
    )
    if (folder != null) {
        GroupDivider()
        ValueRow(
            label = stringResource(R.string.data_copies_folder, folder.name).elided(),
            value = stringResource(
                if (folder.onPhone) R.string.data_copies_on_phone else R.string.data_copies_elsewhere,
            ),
            icon = PassoIcons.Folder,
            enabled = idle,
            onClick = chooseFolder,
            modifier = Modifier.testTag(DataTags.COPIES_FOLDER),
        )
    }
}

/** The automatic copy that did not work, for as long as it stands. */
@Composable
private fun CopiesStoppedCard(reason: CopyFailureReason, chooseFolder: () -> Unit) {
    StatusCard(
        icon = PassoIcons.Warning,
        title = stringResource(R.string.data_copies_stopped_title),
        body = stringResource(
            when (reason) {
                CopyFailureReason.FOLDER_LOST -> R.string.data_copies_stopped_folder
                CopyFailureReason.NOT_WRITTEN -> R.string.data_copies_stopped_write
            },
        ),
        tone = StatusTone.PROBLEM,
        action = stringResource(R.string.data_copies_choose),
        onAction = chooseFolder,
        modifier = Modifier.padding(horizontal = ScreenMargin).testTag(DataTags.COPIES_STOPPED),
    )
}

/** The data rows' dialogs, drawn by the screen whatever the list is showing. */
@Composable
internal fun DataDialogs(state: DataUiState, format: MeasureFormatter, files: DataFiles, actions: DataActions) {
    if (files.tableDialog.value) {
        TableDialog(
            selected = files.table.value,
            units = format.units,
            onSelect = { files.table.value = it },
            onExport = {
                files.tableDialog.value = false
                files.saveTable()
            },
            onDismiss = { files.tableDialog.value = false },
        )
    }
    state.preview?.let { preview ->
        ImportDialog(preview, format, onImport = actions.confirmImport, onDismiss = actions.cancelImport)
    }
    if (files.deleteRoutesDialog.value) {
        AlertDialog(
            onDismissRequest = { files.deleteRoutesDialog.value = false },
            title = { Text(stringResource(R.string.data_delete_routes_title)) },
            text = {
                // «Every line» would not be true of the one still being written: said, where it is.
                val keeps = state.contents.routes > state.contents.deletableRoutes
                Text(
                    stringResource(
                        if (keeps) R.string.data_delete_routes_text_keeping else R.string.data_delete_routes_text,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        files.deleteRoutesDialog.value = false
                        actions.deleteRoutes()
                    },
                    modifier = Modifier.testTag(DataTags.DELETE_ROUTES_CONFIRM),
                ) { Text(stringResource(R.string.data_delete_routes_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { files.deleteRoutesDialog.value = false }) {
                    Text(stringResource(R.string.data_delete_routes_cancel))
                }
            },
        )
    }
}

@Composable
private fun backupNote(state: DataUiState, format: MeasureFormatter): String {
    val contents = state.contents
    if (contents.days == 0 && contents.outings == 0) return stringResource(R.string.data_backup_note_empty)
    return stringResource(
        R.string.data_backup_note,
        pluralStringResource(R.plurals.data_days, contents.days, format.steps(contents.days)),
        pluralStringResource(R.plurals.data_outings, contents.outings, format.steps(contents.outings)),
    )
}

/** Which table, each with what its rows are; the file is named for it. */
@Composable
private fun TableDialog(
    selected: CsvTable,
    units: UnitSystem,
    onSelect: (CsvTable) -> Unit,
    onExport: () -> Unit,
    onDismiss: () -> Unit,
) {
    val options = listOf(
        Triple(CsvTable.DAYS, R.string.data_table_days, R.string.data_table_days_note),
        Triple(CsvTable.MINUTES, R.string.data_table_minutes, R.string.data_table_minutes_note),
        Triple(CsvTable.OUTINGS, R.string.data_table_outings, R.string.data_table_outings_note),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.data_table_title)) },
        text = {
            Column(Modifier.selectableGroup()) {
                Text(
                    stringResource(
                        R.string.data_table_explanation,
                        stringResource(
                            if (units ==
                                UnitSystem.IMPERIAL
                            ) {
                                R.string.data_units_mi
                            } else {
                                R.string.data_units_km
                            },
                        ),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                options.forEach { (option, label, note) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = option == selected, onClick = {
                                onSelect(option)
                            }, role = Role.RadioButton)
                            .padding(vertical = 8.dp)
                            .testTag("${DataTags.TABLE_OPTION}-${option.name}"),
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Column(
                            modifier = Modifier.padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                stringResource(note),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onExport, modifier = Modifier.testTag(DataTags.TABLE_EXPORT)) {
                Text(stringResource(R.string.data_table_export))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) } },
    )
}

/**
 * What the file holds and what importing it does, before anything is written: when and by
 * which Passo it was made, its days and outings, the merge in one sentence, and whether the
 * profile and settings come too.
 */
@Composable
private fun ImportDialog(
    preview: ImportPreview,
    format: MeasureFormatter,
    onImport: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val backup = preview.backup
    var withPreferences by rememberSaveable { mutableStateOf(true) }
    val written = Instant.ofEpochMilli(backup.exportedAtMillis).atZone(ZoneId.systemDefault())
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.data_preview_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                // At 200% type, on a small phone, the dialog scrolls rather than hiding its button.
                modifier = Modifier.verticalScroll(rememberScrollState()).testTag(DataTags.PREVIEW),
            ) {
                val date = shortDateWithYear(written.toLocalDate())
                val time = clockTime(written.hour * 60 + written.minute)
                Text(
                    if (backup.appVersion.isNotEmpty()) {
                        stringResource(R.string.data_preview_written, date, time, backup.appVersion).elided()
                    } else {
                        stringResource(R.string.data_preview_written_unversioned, date, time).elided()
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val first = backup.firstDay
                    val last = backup.lastDay
                    if (first == null || last == null) {
                        Text(stringResource(R.string.data_preview_no_days), style = MaterialTheme.typography.titleSmall)
                    } else {
                        Text(
                            pluralStringResource(
                                R.plurals.data_preview_days,
                                backup.days.size,
                                format.steps(backup.days.size),
                            ),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            stringResource(
                                R.string.data_preview_range,
                                shortDateWithYear(LocalDate.ofEpochDay(first)),
                                shortDateWithYear(LocalDate.ofEpochDay(last)),
                            ).elided(),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Text(
                        if (backup.sessions.isEmpty()) {
                            stringResource(R.string.data_preview_no_outings)
                        } else {
                            pluralStringResource(
                                R.plurals.data_outings,
                                backup.sessions.size,
                                format.steps(backup.sessions.size),
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(stringResource(R.string.data_preview_merge), style = MaterialTheme.typography.bodyMedium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(value = withPreferences, onValueChange = {
                            withPreferences = it
                        }, role = Role.Checkbox)
                        .testTag(DataTags.PREFERENCES),
                ) {
                    Checkbox(checked = withPreferences, onCheckedChange = null)
                    Column(
                        modifier = Modifier.padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            stringResource(R.string.data_preview_preferences),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            stringResource(R.string.data_preview_preferences_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onImport(withPreferences) }, modifier = Modifier.testTag(DataTags.CONFIRM_IMPORT)) {
                Text(stringResource(R.string.data_preview_import))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) } },
    )
}

/** What the last export or import came to, until it is put away. */
@Composable
private fun OutcomeCard(outcome: DataOutcome, format: MeasureFormatter, onDismiss: () -> Unit) {
    val (title, body) = outcomeText(outcome, format)
    StatusCard(
        icon = if (outcome is DataOutcome.Failed) PassoIcons.Warning else PassoIcons.Check,
        title = title,
        body = body,
        tone = if (outcome is DataOutcome.Failed) StatusTone.PROBLEM else StatusTone.NOTE,
        dismiss = stringResource(R.string.data_ok),
        onDismiss = onDismiss,
        modifier = Modifier.padding(horizontal = ScreenMargin).testTag(DataTags.OUTCOME),
    )
}

@Composable
private fun outcomeText(outcome: DataOutcome, format: MeasureFormatter): Pair<String, String> {
    val res = LocalResources.current
    val locale = LocalConfiguration.current.locales[0]
    return when (outcome) {
        is DataOutcome.BackupWritten -> {
            val days = pluralStringResource(R.plurals.data_days, outcome.days, format.steps(outcome.days))
            val outings = pluralStringResource(R.plurals.data_outings, outcome.outings, format.steps(outcome.outings))
            stringResource(R.string.data_saved_title) to if (outcome.file != null) {
                stringResource(R.string.data_saved_body, days, outings, outcome.file)
            } else {
                stringResource(R.string.data_saved_body_unnamed, days, outings)
            }
        }

        is DataOutcome.TableWritten -> stringResource(R.string.data_table_saved_title) to if (outcome.file != null) {
            pluralStringResource(
                R.plurals.data_table_saved_body,
                outcome.rows,
                format.steps(outcome.rows),
                outcome.file,
            )
        } else {
            pluralStringResource(R.plurals.data_table_saved_body_unnamed, outcome.rows, format.steps(outcome.rows))
        }

        is DataOutcome.Imported -> {
            // A list of what happened, as one sentence: only the parts that did.
            val report = outcome.report
            val parts = buildList {
                if (report.addedDays > 0) {
                    add(
                        res.getQuantityString(
                            R.plurals.data_imported_added,
                            report.addedDays,
                            format.steps(report.addedDays),
                        ),
                    )
                }
                if (report.mergedDays > 0) {
                    add(
                        res.getQuantityString(
                            R.plurals.data_imported_merged,
                            report.mergedDays,
                            format.steps(report.mergedDays),
                        ),
                    )
                }
                if (report.unchangedDays > 0) {
                    add(
                        res.getQuantityString(
                            R.plurals.data_imported_same,
                            report.unchangedDays,
                            format.steps(report.unchangedDays),
                        ),
                    )
                }
                if (report.addedOutings > 0) {
                    add(
                        res.getQuantityString(
                            R.plurals.data_imported_outings,
                            report.addedOutings,
                            format.steps(report.addedOutings),
                        ),
                    )
                }
                if (report.preferences) add(res.getString(R.string.data_imported_preferences))
            }
            val nothingNew = report.addedDays == 0 && report.mergedDays == 0 && report.addedOutings == 0 &&
                !report.preferences
            val summary = if (nothingNew) {
                stringResource(R.string.data_imported_nothing)
            } else {
                parts.joinToString(", ").replaceFirstChar { it.titlecase(locale) } + "."
            }
            // A step this version cannot read is not silently replaced: said, with what stands in.
            stringResource(R.string.data_imported_title) to if (report.stepFallback) {
                summary + " " + stringResource(R.string.data_imported_step_fallback)
            } else {
                summary
            }
        }

        is DataOutcome.Failed -> when (outcome.reason) {
            DataFailure.WRITE ->
                stringResource(R.string.data_failed_write_title) to stringResource(R.string.data_failed_write_body)

            DataFailure.READ ->
                stringResource(R.string.data_failed_read_title) to stringResource(R.string.data_failed_read_body)

            DataFailure.NOT_PASSO ->
                stringResource(R.string.data_failed_not_passo_title) to
                    stringResource(R.string.data_failed_not_passo_body)

            DataFailure.TOO_NEW ->
                stringResource(R.string.data_failed_too_new_title) to stringResource(R.string.data_failed_too_new_body)

            DataFailure.DAMAGED ->
                stringResource(R.string.data_failed_damaged_title) to stringResource(R.string.data_failed_damaged_body)
        }
    }
}

private const val JSON = "application/json"
private const val CSV = "text/csv"

/** Hooks for the UI tests. */
object DataTags {
    const val BACKUP = "data_backup"
    const val IMPORT = "data_import"
    const val COPIES = "data_copies"
    const val COPIES_FOLDER = "data_copies_folder"
    const val COPIES_STOPPED = "data_copies_stopped"
    const val TABLE = "data_table"
    const val TABLE_OPTION = "data_table_option"
    const val TABLE_EXPORT = "data_table_export"
    const val OUTCOME = "data_outcome"
    const val PREVIEW = "data_preview"
    const val PREFERENCES = "data_preferences"
    const val CONFIRM_IMPORT = "data_confirm_import"
    const val WITH_ROUTES = "data_with_routes"
    const val ROUTES = "data_routes"
    const val DELETE_ROUTES = "data_delete_routes"
    const val DELETE_ROUTES_CONFIRM = "data_delete_routes_confirm"
}
