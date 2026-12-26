package com.callbackdev.passo.core.domain.backup

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/*
 * The automatic copy (docs/adr/0017-automatic-copy.md): the reader's own backup file, written
 * by Passo in a folder they picked once. What it is, which copies stay and when a failure is
 * worth a notification: pure, the files are :core:data's.
 */

/**
 * The folder the reader picked.
 *
 * @property uri the tree the system granted, as text: nothing here looks inside it.
 * @property onPhone the folder is this phone's own storage: a copy there outlives a mistake or
 *   an uninstall, not the phone, and Settings say so.
 */
data class CopyFolder(val uri: String, val name: String, val onPhone: Boolean)

/** A copy this installation wrote: the only files Passo ever deletes there. */
data class AutoCopy(val uri: String, val writtenAt: Instant)

enum class CopyFailureReason {
    /** The folder is gone, or its permission was taken back: only the reader can put it right. */
    FOLDER_LOST,

    /** The folder is there and did not take the file: full, offline, busy. It may pass by itself. */
    NOT_WRITTEN,
}

data class CopyFailure(val reason: CopyFailureReason, val since: Instant)

/**
 * The automatic copy as it stands; with no [folder] it is off.
 *
 * @property fingerprint what the last copy held, so that another is written only when something
 *   changed ([BackupCodec.fingerprint]).
 * @property toldOn the day the standing [failure] was last told in a notification.
 */
data class AutoBackupState(
    val folder: CopyFolder? = null,
    val copies: List<AutoCopy> = emptyList(),
    val fingerprint: String? = null,
    val failure: CopyFailure? = null,
    val toldOn: LocalDate? = null,
) {
    val isOn: Boolean get() = folder != null
    val lastCopyAt: Instant? get() = copies.maxOfOrNull { it.writtenAt }
}

/**
 * Which copies stay: the newest of each of the last [DAYS] days that have one, and the newest of
 * each of the last [MONTHS] months. A copy holds the whole history, so few are enough: the days
 * for a mistake seen at once, the months for one seen late.
 */
object CopyRotation {
    const val DAYS = 3
    const val MONTHS = 3

    fun expired(copies: List<AutoCopy>, zone: ZoneId): List<AutoCopy> {
        val newestFirst = copies.sortedByDescending { it.writtenAt }

        fun day(copy: AutoCopy): LocalDate = copy.writtenAt.atZone(zone).toLocalDate()
        val daily = newestFirst.distinctBy(::day).take(DAYS)
        val monthly = newestFirst.distinctBy { YearMonth.from(day(it)) }.take(MONTHS)
        return copies - (daily + monthly).toSet()
    }
}

/**
 * When a failure that stands is told: one only the reader can put right at once, one that may
 * pass by itself after [PATIENCE_DAYS], and either again only after [REPEAT_DAYS]. Settings
 * always say it.
 */
object CopyAlerts {
    const val PATIENCE_DAYS = 3L
    const val REPEAT_DAYS = 30L

    fun isDue(failure: CopyFailure, toldOn: LocalDate?, today: LocalDate, zone: ZoneId): Boolean {
        val standing = ChronoUnit.DAYS.between(failure.since.atZone(zone).toLocalDate(), today)
        val patient = failure.reason == CopyFailureReason.FOLDER_LOST || standing >= PATIENCE_DAYS
        return patient && (toldOn == null || today >= toldOn.plusDays(REPEAT_DAYS))
    }
}
