package com.callbackdev.passo.feature.sessions

import android.app.Application
import android.os.Looper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.db.RouteDatabase
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.routes.RouteRepository
import com.callbackdev.passo.core.data.sessions.SessionRepository
import com.callbackdev.passo.core.data.settings.SettingsRepository
import com.callbackdev.passo.core.data.time.TodaySource
import com.callbackdev.passo.core.data.tracking.LiveSteps
import com.callbackdev.passo.core.data.tracking.TrackingRepository
import com.callbackdev.passo.core.tracking.OutingStarter
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.io.File

/** The outing editor's draft: one visit's, kept while it lasts, stored once. */
@RunWith(AndroidJUnit4::class)
class PlanEditorViewModelTest {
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

    @After
    fun tearDown() {
        routesDatabase.close()
        database.close()
        storeScope.cancel()
    }

    private fun editing(): PlanEditorViewModel =
        PlanEditorViewModel(app, sessions, settings, tracking, LiveSteps(), OutingStarter(app, sessions, preferences))
            .also { viewModel ->
                viewModel.open(null)
                until { viewModel.state.value != null }
                viewModel.rename("Round the lake")
                until { viewModel.state.value?.draft?.name == "Round the lake" }
            }

    @Test
    fun `drawn again in the same visit, the editor keeps the draft`() {
        val viewModel = editing()

        viewModel.open(null, again = true)
        shadowOf(Looper.getMainLooper()).idle()

        assertThat(viewModel.state.value?.draft?.name).isEqualTo("Round the lake")
    }

    @Test
    fun `opened anew, the editor starts from the plan as it is`() {
        val viewModel = editing()

        viewModel.open(null)

        until { viewModel.state.value?.draft?.name.isNullOrEmpty() && viewModel.state.value != null }
        assertThat(viewModel.state.value?.changed).isFalse()
    }

    @Test
    fun `Save touched twice stores one outing and leaves once`() {
        val viewModel = editing()
        var left = 0

        viewModel.save { left++ }
        viewModel.save { left++ }
        until { left > 0 }
        repeat(20) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }

        assertThat(left).isEqualTo(1)
        assertThat(runBlocking { sessions.plans.first() }.count { it.name == "Round the lake" }).isEqualTo(1)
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
    }
}
