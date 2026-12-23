package com.callbackdev.passo.feature.sessions

import android.app.Application
import android.os.Looper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.db.RouteDatabase
import com.callbackdev.passo.core.data.learning.StepLearningRepository
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.routes.RouteRepository
import com.callbackdev.passo.core.data.sessions.LiveSession
import com.callbackdev.passo.core.data.sessions.OutingShapes
import com.callbackdev.passo.core.data.sessions.SessionRepository
import com.callbackdev.passo.core.data.settings.SettingsRepository
import com.callbackdev.passo.core.data.time.TodaySource
import com.callbackdev.passo.core.data.tracking.LiveSteps
import com.callbackdev.passo.core.data.tracking.TrackingRepository
import com.callbackdev.passo.core.domain.sessions.SessionPlans
import com.callbackdev.passo.core.model.SessionEnd
import com.callbackdev.passo.core.model.SessionState
import com.callbackdev.passo.core.tracking.OutingStarter
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.io.File

/** One outing's page opened over another's: the one leaving does not empty the one that came. */
@RunWith(AndroidJUnit4::class)
class OutingViewModelTest {
    @get:Rule val folder = TemporaryFolder()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val database =
        Room.inMemoryDatabaseBuilder(app, PassoDatabase::class.java).allowMainThreadQueries().build()
    private val preferences by lazy {
        UserPreferencesDataSource(
            PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "settings.preferences_pb") },
        )
    }
    private val tracking by lazy { TrackingRepository(database.trackingDao(), preferences, TodaySource.System) }
    private val settings by lazy { SettingsRepository(preferences, tracking) }
    private val routesDatabase =
        Room.inMemoryDatabaseBuilder(app, RouteDatabase::class.java).allowMainThreadQueries().build()
    private val routes = RouteRepository(routesDatabase.routeDao())
    private val sessions by lazy { SessionRepository(database.sessionDao(), preferences, routes) }
    private val collecting = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @After
    fun tearDown() {
        collecting.cancel()
        routesDatabase.close()
        database.close()
        storeScope.cancel()
    }

    private fun walked(startedAt: Long): Long = runBlocking {
        val session = checkNotNull(SessionPlans.start(SessionPlans.NEW, startedAt, DAY, 0, 8_000))
        sessions.insert(
            session.copy(state = SessionState.FINISHED, end = SessionEnd.STOPPED, endedAtMillis = startedAt + 600_000),
        ).id
    }

    @Test
    fun `the page before, closed late, leaves this one open`() {
        val first = walked(DAY * MILLIS_PER_DAY)
        val second = walked(DAY * MILLIS_PER_DAY + 3_600_000)
        val learning =
            StepLearningRepository(
                database.sessionDao(),
                database.trackingDao(),
                preferences,
                tracking,
                TodaySource.System,
            )
        val shapes = OutingShapes(tracking, routes, LiveSteps(), settings, TodaySource.System)
        val viewModel = OutingViewModel(
            app,
            OutingStarter(app, sessions, preferences),
            sessions,
            routes,
            settings,
            LiveSession(),
            learning,
            shapes,
        )
        collecting.launch { viewModel.state.collect { } }
        viewModel.open(first)
        until { viewModel.state.value?.session?.id == first }

        // The new page is up while the old one is still leaving.
        viewModel.open(second)
        viewModel.close(first)

        until { viewModel.state.value?.session?.id == second }
        viewModel.close(second)
        until { viewModel.state.value == null }
    }

    /** Lets the main thread and the database work until [met], a few seconds at most. */
    private fun until(met: () -> Boolean) {
        val end = System.nanoTime() + WAIT_NANOS
        while (!met()) {
            check(System.nanoTime() < end) { "Never happened" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
    }

    private companion object {
        const val WAIT_NANOS = 10_000_000_000L
        const val DAY = 20_000L
        const val MILLIS_PER_DAY = 86_400_000L
    }
}
