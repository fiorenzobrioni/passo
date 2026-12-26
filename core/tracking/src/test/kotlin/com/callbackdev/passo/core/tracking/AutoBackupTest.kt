package com.callbackdev.passo.core.tracking

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.callbackdev.passo.core.data.backup.AutoBackupOutcome
import com.callbackdev.passo.core.data.backup.AutoBackupRepository
import com.callbackdev.passo.core.data.backup.AutoBackupStore
import com.callbackdev.passo.core.data.backup.BackupFolder
import com.callbackdev.passo.core.data.backup.BackupRepository
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.db.RouteDatabase
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.routes.RouteRepository
import com.callbackdev.passo.core.data.sessions.LiveSession
import com.callbackdev.passo.core.data.tracking.TrackingRepository
import com.callbackdev.passo.core.domain.backup.CopyFolder
import com.callbackdev.passo.core.domain.tracking.LedgerBatch
import com.callbackdev.passo.core.model.MinuteSteps
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** The automatic copy's switch, its daily job and what it says by itself (docs/adr/0017-automatic-copy.md). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS")
class AutoBackupTest {
    private class Schedule : AutoBackupSchedule {
        var on = false

        override fun start() {
            on = true
        }

        override fun stop() {
            on = false
        }
    }

    private class Folder : BackupFolder {
        var access = BackupFolder.Access.READY
        val files = mutableSetOf<String>()

        override suspend fun adopt(uri: String) = CopyFolder(uri, uri, onPhone = false)

        override suspend fun release(uri: String) = Unit

        override suspend fun access(folder: CopyFolder) = access

        override suspend fun write(folder: CopyFolder, name: String, content: ByteArray) = name.also { files += it }

        override suspend fun exists(uri: String) = uri in files

        override suspend fun delete(uri: String) = true.also { files -= uri }
    }

    @get:Rule val directory = TemporaryFolder()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database =
        Room.inMemoryDatabaseBuilder(app, PassoDatabase::class.java).allowMainThreadQueries().build()
    private val routeDatabase =
        Room.inMemoryDatabaseBuilder(app, RouteDatabase::class.java).allowMainThreadQueries().build()
    private val schedule = Schedule()
    private val folder = Folder()
    private var caughtUp = 0
    private lateinit var tracking: TrackingRepository
    private lateinit var backup: AutoBackup

    @Before
    fun setUp() {
        fun store(name: String) =
            PreferenceDataStoreFactory.create(scope = scope) { File(directory.root, "$name.preferences_pb") }
        val preferences = UserPreferencesDataSource(store("settings"))
        tracking = TrackingRepository(database.trackingDao(), preferences) { DAY }
        val backups = BackupRepository(
            database.trackingDao(),
            database.sessionDao(),
            database.wayDao(),
            preferences,
            tracking,
            RouteRepository(routeDatabase.routeDao()),
            LiveSession(),
        )
        backup = AutoBackup(
            app,
            AutoBackupRepository(AutoBackupStore(store("own")), folder, backups),
            schedule,
            TrackerLink().apply { attach { caughtUp++ } },
        )
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    }

    @After
    fun tearDown() {
        scope.cancel()
        database.close()
        routeDatabase.close()
    }

    private suspend fun walk() = tracking.persist(
        LedgerBatch(listOf(MinuteSteps(DAY * 1_440 + 600, DAY, 100)), state = null, diagnostics = emptyList()),
        nowWallMillis = 0L,
    )

    private val told get() = shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications

    @Test
    fun `turned on it copies at once, with the steps the sensor held, and every day after`() = runTest {
        walk()
        assertThat(backup.turnOn("drive")).isEqualTo(AutoBackupOutcome.Written)
        assertThat(caughtUp).isEqualTo(1)
        assertThat(folder.files).hasSize(1)
        assertThat(schedule.on).isTrue()
        backup.runDaily()
        assertThat(told).isEmpty()

        backup.turnOff()
        assertThat(schedule.on).isFalse()
    }

    @Test
    fun `a copy that stopped is told by the daily job, and taken back once it works`() = runTest {
        walk()
        backup.turnOn("drive")
        folder.access = BackupFolder.Access.LOST
        backup.runDaily()
        backup.runDaily()

        assertThat(told).hasSize(1)
        assertThat(told.single().extras.getCharSequence("android.title").toString())
            .isEqualTo("The automatic copy has stopped")

        folder.access = BackupFolder.Access.READY
        backup.runDaily()
        assertThat(told).isEmpty()
    }

    @Test
    fun `the daily job waits for the charger, asks for no network, and leaves with the switch`() {
        WorkManager.initialize(app, Configuration.Builder().build())
        val work = WorkManager.getInstance(app)
        val daily = WorkAutoBackupSchedule(app)

        daily.start()
        daily.start()
        val job = work.getWorkInfosForUniqueWork("auto_backup").get().single()
        assertThat(job.state).isEqualTo(WorkInfo.State.ENQUEUED)
        assertThat(job.constraints.requiresCharging()).isTrue()
        assertThat(job.constraints.requiredNetworkType).isEqualTo(NetworkType.NOT_REQUIRED)
        assertThat(job.periodicityInfo?.repeatIntervalMillis).isEqualTo(24 * 60 * 60 * 1_000L)

        daily.stop()
        work.cancelUniqueWork("auto_backup").result.get()
        assertThat(work.getWorkInfosForUniqueWork("auto_backup").get().single().state)
            .isEqualTo(WorkInfo.State.CANCELLED)
    }

    private companion object {
        const val DAY = 20_720L
    }
}
