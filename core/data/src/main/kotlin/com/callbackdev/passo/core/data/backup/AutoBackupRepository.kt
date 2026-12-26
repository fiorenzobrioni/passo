package com.callbackdev.passo.core.data.backup

import com.callbackdev.passo.core.domain.backup.AutoBackupState
import com.callbackdev.passo.core.domain.backup.AutoCopy
import com.callbackdev.passo.core.domain.backup.BackupCodec
import com.callbackdev.passo.core.domain.backup.CopyAlerts
import com.callbackdev.passo.core.domain.backup.CopyFailure
import com.callbackdev.passo.core.domain.backup.CopyFailureReason
import com.callbackdev.passo.core.domain.backup.CopyFolder
import com.callbackdev.passo.core.domain.backup.CopyRotation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/** What a run of the automatic copy came to. */
sealed interface AutoBackupOutcome {
    /** Off, or a phone with nothing to keep yet. */
    data object Idle : AutoBackupOutcome

    data object UpToDate : AutoBackupOutcome

    data object Written : AutoBackupOutcome

    /** [tell]: a notification is due ([CopyAlerts]); Settings always say it. */
    data class Failed(val reason: CopyFailureReason, val tell: Boolean) : AutoBackupOutcome
}

/**
 * The automatic copy (docs/adr/0017-automatic-copy.md): the file «Back up to a file» writes, in
 * the reader's folder, when something changed since the last. Without the routes, always: a
 * file with places in it is asked for each time (docs/adr/0016-location.md, decision 9).
 *
 * It never puts a good copy at risk: each is a new file, read back before the older ones are
 * thinned out ([CopyRotation]), and only files this installation wrote are deleted. A new phone
 * pointed at the old one's folder leaves the old copies alone.
 */
@Singleton
class AutoBackupRepository
@Inject
constructor(
    private val store: AutoBackupStore,
    private val folders: BackupFolder,
    private val backups: BackupRepository,
) {
    private val running = Mutex()

    private class NotCopied(val reason: CopyFailureReason) : Exception(reason.name)

    val state: Flow<AutoBackupState> = store.state

    /** Copies to the folder at [uri] from now on; the copies left in another stay there. */
    suspend fun turnOn(uri: String) {
        val folder = folders.adopt(uri)
        val old = store.state.first().folder
        store.update { state ->
            // The same folder picked again (its permission had been lost): its copies are still
            // this list's to thin out.
            if (state.folder?.uri == uri) {
                state.copy(folder = folder, failure = null, toldOn = null)
            } else {
                AutoBackupState(folder = folder)
            }
        }
        if (old != null && old.uri != uri) folders.release(old.uri)
    }

    /** Stops. The copies already written stay where they are. */
    suspend fun turnOff() {
        val old = store.state.first().folder
        store.update { AutoBackupState() }
        if (old != null) folders.release(old.uri)
    }

    suspend fun run(appVersion: String, now: ZonedDateTime = ZonedDateTime.now()): AutoBackupOutcome =
        running.withLock {
            val state = store.state.first()
            val folder = state.folder ?: return@withLock AutoBackupOutcome.Idle
            try {
                copy(state, folder, appVersion, now)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                fail(folder, (e as? NotCopied)?.reason ?: CopyFailureReason.NOT_WRITTEN, now)
            }
        }

    private suspend fun copy(
        state: AutoBackupState,
        folder: CopyFolder,
        appVersion: String,
        now: ZonedDateTime,
    ): AutoBackupOutcome {
        // Asked even with nothing new to write: a folder that went away is found out the next
        // day, not at the next step.
        when (folders.access(folder)) {
            BackupFolder.Access.READY -> Unit
            BackupFolder.Access.LOST -> throw NotCopied(CopyFailureReason.FOLDER_LOST)
            BackupFolder.Access.UNREACHABLE -> throw NotCopied(CopyFailureReason.NOT_WRITTEN)
        }
        val backup = backups.backup(appVersion, now.toInstant().toEpochMilli(), now.zone)
        if (backup.days.isEmpty() && backup.sessions.isEmpty()) return AutoBackupOutcome.Idle

        val fingerprint = BackupCodec.fingerprint(backup)
        val latest = state.copies.maxByOrNull { it.writtenAt }
        if (fingerprint == state.fingerprint && latest != null && folders.exists(latest.uri)) {
            record(folder) { it.copy(failure = null, toldOn = null) }
            return AutoBackupOutcome.UpToDate
        }
        val name = BackupCodec.copyName(now.toLocalDateTime())
        val written = AutoCopy(
            uri = folders.write(folder, name, BackupCodec.encode(backup).toByteArray(Charsets.UTF_8)),
            writtenAt = now.toInstant(),
        )
        val copies = state.copies + written
        val gone = CopyRotation.expired(copies, now.zone).filter { folders.delete(it.uri) }
        record(folder) {
            it.copy(copies = copies - gone.toSet(), fingerprint = fingerprint, failure = null, toldOn = null)
        }
        return AutoBackupOutcome.Written
    }

    private suspend fun fail(folder: CopyFolder, reason: CopyFailureReason, now: ZonedDateTime): AutoBackupOutcome {
        var tell = false
        record(folder) { state ->
            val failure = state.failure?.takeIf { it.reason == reason } ?: CopyFailure(reason, now.toInstant())
            tell = CopyAlerts.isDue(failure, state.toldOn, now.toLocalDate(), now.zone)
            state.copy(failure = failure, toldOn = if (tell) now.toLocalDate() else state.toldOn)
        }
        return AutoBackupOutcome.Failed(reason, tell)
    }

    /** Writes what a run found, unless the copy was moved or stopped meanwhile: it is about another folder. */
    private suspend fun record(folder: CopyFolder, change: (AutoBackupState) -> AutoBackupState) =
        store.update { state -> if (state.folder == folder) change(state) else state }
}
