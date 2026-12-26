package com.callbackdev.passo.core.tracking

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.callbackdev.passo.core.data.backup.AutoBackupOutcome
import com.callbackdev.passo.core.data.backup.AutoBackupRepository
import com.callbackdev.passo.core.domain.backup.AutoBackupState
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The automatic copy's daily job. Only while the phone charges, so it costs the battery nothing
 * (PLANNING.md §9): the one periodic job Passo has, and only while the reader has the copy on.
 */
interface AutoBackupSchedule {
    fun start()

    fun stop()
}

internal class WorkAutoBackupSchedule(private val context: Context) : AutoBackupSchedule {
    override fun start() {
        val daily = PeriodicWorkRequestBuilder<AutoBackupWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiresCharging(true).build())
            // The first copy is written as the folder is picked.
            .setInitialDelay(FIRST_DELAY_HOURS, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.UPDATE, daily)
    }

    override fun stop() {
        WorkManager.getInstance(context).cancelUniqueWork(NAME)
    }

    private companion object {
        const val NAME = "auto_backup"
        const val FIRST_DELAY_HOURS = 12L
    }
}

/** Turns the automatic copy on and off, and makes one: Settings and the daily job both ask here. */
@Singleton
class AutoBackup
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val copies: AutoBackupRepository,
    private val schedule: AutoBackupSchedule,
    private val tracker: TrackerLink,
) {
    private val notifications by lazy { BackupNotifications(context) }

    val state: Flow<AutoBackupState> = copies.state

    /** Copies to the folder at [uri] from now on, starting with one now. */
    suspend fun turnOn(uri: String): AutoBackupOutcome {
        copies.turnOn(uri)
        notifications.cancel()
        schedule.start()
        // The reader is on the page that says how it went.
        return copy()
    }

    suspend fun turnOff() {
        schedule.stop()
        copies.turnOff()
        notifications.cancel()
    }

    /** The daily run, with nobody looking: a failure the reader should know of is told. */
    internal suspend fun runDaily() {
        val outcome = copy()
        if (outcome is AutoBackupOutcome.Failed) {
            if (outcome.tell) notifications.stopped(outcome.reason)
        } else {
            notifications.cancel()
        }
    }

    private suspend fun copy(): AutoBackupOutcome {
        // The sensor hub holds up to ten minutes of steps: the copy has them too.
        tracker.catchUp()
        return copies.run(context.versionName())
    }

    private fun Context.versionName(): String =
        runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull().orEmpty()
}

/** Never a retry of its own: what did not work today is tried again tomorrow. */
internal class AutoBackupWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        EntryPointAccessors.fromApplication(applicationContext, TrackingEntryPoint::class.java).autoBackup().runDaily()
        return Result.success()
    }
}
