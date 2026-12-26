package com.callbackdev.passo.core.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.callbackdev.passo.core.domain.backup.AutoBackupState
import com.callbackdev.passo.core.domain.backup.AutoCopy
import com.callbackdev.passo.core.domain.backup.CopyFailure
import com.callbackdev.passo.core.domain.backup.CopyFailureReason
import com.callbackdev.passo.core.domain.backup.CopyFolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate

/**
 * Where the automatic copy keeps its state, in a file of its own: the folder's permission and
 * the list of the copies are this phone's, and a restore on another would point at nothing. So
 * it is not named in Android's backup rules, nor in the reader's own file.
 */
class AutoBackupStore(private val dataStore: DataStore<Preferences>) {
    val state: Flow<AutoBackupState> = dataStore.data.map { it.toState() }.distinctUntilChanged()

    suspend fun update(change: (AutoBackupState) -> AutoBackupState) {
        dataStore.edit { preferences ->
            val state = change(preferences.toState())
            preferences.clear()
            state.folder?.let {
                preferences[FOLDER_URI] = it.uri
                preferences[FOLDER_NAME] = it.name
                preferences[FOLDER_ON_PHONE] = it.onPhone
            }
            // One copy a line, its instant before its address: a URI holds no space and no new line.
            if (state.copies.isNotEmpty()) {
                preferences[COPIES] = state.copies.joinToString("\n") { "${it.writtenAt.toEpochMilli()} ${it.uri}" }
            }
            state.fingerprint?.let { preferences[FINGERPRINT] = it }
            state.failure?.let {
                preferences[FAILURE] = it.reason.name
                preferences[FAILURE_SINCE] = it.since.toEpochMilli()
            }
            state.toldOn?.let { preferences[TOLD_ON] = it.toEpochDay() }
        }
    }

    private fun Preferences.toState(): AutoBackupState {
        val folder = this[FOLDER_URI] ?: return AutoBackupState()
        return AutoBackupState(
            folder = CopyFolder(folder, this[FOLDER_NAME].orEmpty(), this[FOLDER_ON_PHONE] ?: true),
            copies = this[COPIES].orEmpty().lines().mapNotNull { line ->
                val at = line.substringBefore(' ').toLongOrNull() ?: return@mapNotNull null
                AutoCopy(line.substringAfter(' '), Instant.ofEpochMilli(at))
            },
            fingerprint = this[FINGERPRINT],
            failure = CopyFailureReason.entries.firstOrNull { it.name == this[FAILURE] }
                ?.let { CopyFailure(it, Instant.ofEpochMilli(this[FAILURE_SINCE] ?: 0L)) },
            toldOn = this[TOLD_ON]?.let(LocalDate::ofEpochDay),
        )
    }

    companion object {
        const val FILE_NAME = "auto_backup"
        private val FOLDER_URI = stringPreferencesKey("folder_uri")
        private val FOLDER_NAME = stringPreferencesKey("folder_name")
        private val FOLDER_ON_PHONE = booleanPreferencesKey("folder_on_phone")
        private val COPIES = stringPreferencesKey("copies")
        private val FINGERPRINT = stringPreferencesKey("fingerprint")
        private val FAILURE = stringPreferencesKey("failure")
        private val FAILURE_SINCE = longPreferencesKey("failure_since")
        private val TOLD_ON = longPreferencesKey("told_on")
    }
}
