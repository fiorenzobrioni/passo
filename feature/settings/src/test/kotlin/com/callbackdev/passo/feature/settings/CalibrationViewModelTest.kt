package com.callbackdev.passo.feature.settings

import android.app.Application
import android.os.Looper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.learning.StepLearningRepository
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.settings.SettingsRepository
import com.callbackdev.passo.core.data.time.TodaySource
import com.callbackdev.passo.core.data.tracking.TrackingRepository
import com.callbackdev.passo.core.domain.calibration.CalibratedStep
import com.callbackdev.passo.core.tracking.StepCounterProbe
import com.callbackdev.passo.feature.settings.calibration.CalibrationPhase
import com.callbackdev.passo.feature.settings.calibration.CalibrationViewModel
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.io.File

/** A calibration is one visit's: drawn again it is where it was, opened again it starts anew. */
@RunWith(AndroidJUnit4::class)
class CalibrationViewModelTest {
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
    private val collecting = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @After
    fun tearDown() {
        collecting.cancel()
        database.close()
        storeScope.cancel()
    }

    /** The page as a walk of a hundred metres left it: over, and its length measured. */
    private fun measured(): CalibrationViewModel {
        val handle = SavedStateHandle(
            mapOf(
                "calibration_step" to CalibratedStep.WALKING.name,
                "calibration_distance" to 100.0,
                "calibration_start_count" to 1_000L,
                "calibration_started_at" to 0L,
                "calibration_end_count" to 1_130L,
                "calibration_stopped_at" to 72_000L,
            ),
        )
        val learning =
            StepLearningRepository(
                database.sessionDao(),
                database.trackingDao(),
                preferences,
                tracking,
                TodaySource.System,
            )
        return CalibrationViewModel(app, StepCounterProbe(app), settings, learning, handle).also { viewModel ->
            collecting.launch { viewModel.state.collect { } }
            until { viewModel.state.value?.phase == CalibrationPhase.RESULT }
        }
    }

    @Test
    fun `opened again for another step, it starts from the start line on that step`() {
        val viewModel = measured()

        viewModel.open(CalibratedStep.RUNNING)

        until { viewModel.state.value?.step == CalibratedStep.RUNNING }
        val state = checkNotNull(viewModel.state.value)
        assertThat(state.phase).isEqualTo(CalibrationPhase.SETUP)
        assertThat(state.result).isNull()
    }

    @Test
    fun `drawn again in the same visit, it keeps the walk`() {
        val viewModel = measured()

        viewModel.open(CalibratedStep.WALKING, again = true)
        shadowOf(Looper.getMainLooper()).idle()

        assertThat(viewModel.state.value?.phase).isEqualTo(CalibrationPhase.RESULT)
    }

    @Test
    fun `Save touched twice saves and leaves once`() {
        val viewModel = measured()
        var left = 0

        viewModel.save { left++ }
        viewModel.save { left++ }
        until { left > 0 }
        repeat(20) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }

        assertThat(left).isEqualTo(1)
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
