package com.callbackdev.passo.core.data.backup

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.TestDataStore
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.db.RouteDatabase
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.routes.RouteRepository
import com.callbackdev.passo.core.data.sessions.LiveSession
import com.callbackdev.passo.core.data.sessions.SessionRepository
import com.callbackdev.passo.core.data.tracking.TrackingRepository
import com.callbackdev.passo.core.domain.backup.BackupCodec
import com.callbackdev.passo.core.domain.backup.BackupRead
import com.callbackdev.passo.core.domain.backup.CopyFailureReason
import com.callbackdev.passo.core.domain.backup.CopyFolder
import com.callbackdev.passo.core.domain.sessions.SessionPlans
import com.callbackdev.passo.core.domain.tracking.LedgerBatch
import com.callbackdev.passo.core.model.MinuteSteps
import com.callbackdev.passo.core.model.RoutePoint
import com.callbackdev.passo.core.model.RoutePointKind
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZonedDateTime

/** The automatic copy (docs/adr/0017-automatic-copy.md) over a real database and settings file. */
@RunWith(AndroidJUnit4::class)
class AutoBackupRepositoryTest {
    /** Folders in memory: what each holds, by the file's address. */
    private class Folders : BackupFolder {
        val files = linkedMapOf<String, ByteArray>()
        val held = mutableSetOf<String>()
        var access = BackupFolder.Access.READY
        var full = false

        override suspend fun adopt(uri: String): CopyFolder {
            held += uri
            return CopyFolder(uri, uri, onPhone = false)
        }

        override suspend fun release(uri: String) {
            held -= uri
        }

        override suspend fun access(folder: CopyFolder) = access

        override suspend fun write(folder: CopyFolder, name: String, content: ByteArray): String {
            if (full) throw IOException("full")
            return "${folder.uri}/$name".also { files[it] = content }
        }

        override suspend fun exists(uri: String) = uri in files

        override suspend fun delete(uri: String) = true.also { files.remove(uri) }
    }

    @get:Rule val folder = TemporaryFolder()

    private val day = LocalDate.of(2026, 9, 24)
    private val now: ZonedDateTime = day.atTime(3, 5).atZone(ZoneOffset.UTC)

    private lateinit var database: PassoDatabase
    private lateinit var routeDatabase: RouteDatabase
    private lateinit var settings: TestDataStore
    private lateinit var own: TestDataStore
    private lateinit var tracking: TrackingRepository
    private lateinit var routes: RouteRepository
    private lateinit var sessions: SessionRepository
    private lateinit var store: AutoBackupStore
    private lateinit var copies: AutoBackupRepository
    private val folders = Folders()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.inMemoryDatabaseBuilder(context, PassoDatabase::class.java).allowMainThreadQueries().build()
        routeDatabase =
            Room.inMemoryDatabaseBuilder(context, RouteDatabase::class.java).allowMainThreadQueries().build()
        settings = TestDataStore(File(folder.root, "settings").apply { mkdirs() })
        own = TestDataStore(File(folder.root, "own").apply { mkdirs() })
        val preferences = UserPreferencesDataSource(settings.dataStore)
        tracking = TrackingRepository(database.trackingDao(), preferences) { day.toEpochDay() }
        routes = RouteRepository(routeDatabase.routeDao())
        sessions = SessionRepository(database.sessionDao(), preferences, routes)
        store = AutoBackupStore(own.dataStore)
        copies = AutoBackupRepository(
            store,
            folders,
            BackupRepository(
                database.trackingDao(),
                database.sessionDao(),
                database.wayDao(),
                preferences,
                tracking,
                routes,
                LiveSession(),
            ),
        )
    }

    @After
    fun tearDown() {
        database.close()
        routeDatabase.close()
        settings.scope.cancel()
        own.scope.cancel()
    }

    private suspend fun walk(minute: Int, steps: Int = 100) = tracking.persist(
        LedgerBatch(
            increments = listOf(MinuteSteps(day.toEpochDay() * 1_440 + minute, day.toEpochDay(), steps)),
            state = null,
            diagnostics = emptyList(),
        ),
        nowWallMillis = 0L,
    )

    private suspend fun state() = store.state.first()

    @Test
    fun `off, or with nothing to keep, it writes nothing`() = runTest {
        assertThat(copies.run("1", now)).isEqualTo(AutoBackupOutcome.Idle)
        copies.turnOn("drive")
        assertThat(copies.run("1", now)).isEqualTo(AutoBackupOutcome.Idle)
        assertThat(folders.files).isEmpty()
    }

    @Test
    fun `a copy is written when something changed, and reads back as a backup`() = runTest {
        walk(600)
        copies.turnOn("drive")

        assertThat(copies.run("1", now)).isEqualTo(AutoBackupOutcome.Written)
        assertThat(copies.run("2", now.plusDays(1))).isEqualTo(AutoBackupOutcome.UpToDate)
        walk(601)
        assertThat(copies.run("2", now.plusDays(2))).isEqualTo(AutoBackupOutcome.Written)

        assertThat(folders.files.keys)
            .containsExactly("drive/passo-auto-2026-09-24-0305.json", "drive/passo-auto-2026-09-26-0305.json")
        val read = BackupCodec.decode(folders.files.values.last().decodeToString()) as BackupRead.Ok
        assertThat(read.backup.totalSteps).isEqualTo(200)
        assertThat(state().lastCopyAt).isEqualTo(now.plusDays(2).toInstant())
    }

    @Test
    fun `a copy the reader deleted is written again`() = runTest {
        walk(600)
        copies.turnOn("drive")
        copies.run("1", now)
        folders.files.clear()

        assertThat(copies.run("1", now.plusDays(1))).isEqualTo(AutoBackupOutcome.Written)
    }

    @Test
    fun `the routes are never in a copy`() = runTest {
        walk(600)
        val plan = SessionPlans.NEW.copy(gps = true)
        val outing = sessions.insert(
            checkNotNull(SessionPlans.start(plan, 1_795_000_000_000, day.toEpochDay(), 0, 8_000, withGps = true)),
        )
        val point = RoutePoint(1_795_000_000, 45_464_200, 9_191_400, 1_220, 5, RoutePointKind.START)
        routes.append(outing.id, outing.startedAtMillis, listOf(point, point.copy(epochSecond = 1_795_000_002)))
        copies.turnOn("drive")
        copies.run("1", now)

        val read = BackupCodec.decode(folders.files.values.single().decodeToString()) as BackupRead.Ok
        assertThat(read.backup.sessions).hasSize(1)
        assertThat(read.backup.routes).isEmpty()
    }

    @Test
    fun `only its own old copies are deleted, never another phone's`() = runTest {
        folders.files["drive/passo-auto-2025-01-01-0305.json"] = ByteArray(0)
        copies.turnOn("drive")
        repeat(6) { index ->
            walk(600 + index)
            copies.run("1", now.minusDays(6L - index))
        }

        assertThat(folders.files.keys).containsExactly(
            "drive/passo-auto-2025-01-01-0305.json",
            "drive/passo-auto-2026-09-21-0305.json",
            "drive/passo-auto-2026-09-22-0305.json",
            "drive/passo-auto-2026-09-23-0305.json",
        )
    }

    @Test
    fun `a lost folder is told once, and picked again it goes on with its copies`() = runTest {
        walk(600)
        copies.turnOn("drive")
        copies.run("1", now)
        folders.access = BackupFolder.Access.LOST

        assertThat(copies.run("1", now.plusDays(1)))
            .isEqualTo(AutoBackupOutcome.Failed(CopyFailureReason.FOLDER_LOST, tell = true))
        assertThat(copies.run("1", now.plusDays(2)))
            .isEqualTo(AutoBackupOutcome.Failed(CopyFailureReason.FOLDER_LOST, tell = false))
        assertThat(state().failure?.since).isEqualTo(now.plusDays(1).toInstant())

        folders.access = BackupFolder.Access.READY
        copies.turnOn("drive")
        assertThat(state().failure).isNull()
        assertThat(state().copies).hasSize(1)
        assertThat(folders.held).containsExactly("drive")
    }

    @Test
    fun `a folder that is full costs no copy already there`() = runTest {
        walk(600)
        copies.turnOn("drive")
        copies.run("1", now)
        walk(601)
        folders.full = true

        assertThat(copies.run("1", now.plusDays(1)))
            .isEqualTo(AutoBackupOutcome.Failed(CopyFailureReason.NOT_WRITTEN, tell = false))
        assertThat(folders.files).hasSize(1)
        folders.full = false
        assertThat(copies.run("1", now.plusDays(2))).isEqualTo(AutoBackupOutcome.Written)
        assertThat(state().failure).isNull()
    }

    @Test
    fun `another folder starts its own list, and turned off the copies stay`() = runTest {
        walk(600)
        copies.turnOn("drive")
        copies.run("1", now)
        copies.turnOn("card")
        assertThat(state().copies).isEmpty()
        assertThat(folders.held).containsExactly("card")

        copies.run("1", now)
        copies.turnOff()
        assertThat(state().isOn).isFalse()
        assertThat(folders.held).isEmpty()
        assertThat(folders.files).hasSize(2)
    }
}
