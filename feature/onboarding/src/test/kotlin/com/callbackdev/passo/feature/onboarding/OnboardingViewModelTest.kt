package com.callbackdev.passo.feature.onboarding

import android.app.Application
import android.os.Looper
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.settings.SettingsRepository
import com.callbackdev.passo.core.data.time.TodaySource
import com.callbackdev.passo.core.data.tracking.TrackingRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.io.File

/** What the first run stores: the profile the reader went through, and not one they skipped. */
@RunWith(AndroidJUnit4::class)
class OnboardingViewModelTest {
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

    @After
    fun tearDown() {
        database.close()
        storeScope.cancel()
    }

    // Read off the main thread: the view model's writes finish on it, and must not find it waiting.
    private val stored by lazy { preferences.data.stateIn(storeScope, SharingStarted.Eagerly, null) }

    private fun atProfile() = OnboardingViewModel(app, settings).also {
        it.next()
        assertThat(it.state.value.step).isEqualTo(OnboardingStep.PROFILE)
        it.setHeight(1.82)
        it.setWeight(80.0)
    }

    private fun finished(viewModel: OnboardingViewModel) {
        viewModel.finish()
        until { stored.value?.settings?.onboardingCompleted == true }
    }

    @Test
    fun `skipped by mistake, gone back to and gone through, the profile is stored`() {
        val viewModel = atProfile()

        viewModel.skipProfile()
        viewModel.back()
        viewModel.next()
        finished(viewModel)

        val profile = checkNotNull(stored.value).profile
        assertThat(profile.heightMeters).isEqualTo(1.82)
        assertThat(profile.weightKg).isEqualTo(80.0)
    }

    @Test
    fun `skipped, the profile stays unset`() {
        val viewModel = atProfile()

        viewModel.skipProfile()
        finished(viewModel)

        assertThat(checkNotNull(stored.value).profile.heightMeters).isNull()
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
