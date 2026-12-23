package com.callbackdev.passo.core.data.tracking

import com.callbackdev.passo.core.data.db.DiagnosticsEventEntity
import com.callbackdev.passo.core.data.db.MinuteStepsEntity
import com.callbackdev.passo.core.data.db.SessionLegEntity
import com.callbackdev.passo.core.data.db.TrackerStateEntity
import com.callbackdev.passo.core.data.db.TrackingDao
import com.callbackdev.passo.core.data.db.intervalEntities
import com.callbackdev.passo.core.data.db.legEntities
import com.callbackdev.passo.core.data.db.pauseEntities
import com.callbackdev.passo.core.data.db.toEntity
import com.callbackdev.passo.core.data.db.toModel
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.time.TodaySource
import com.callbackdev.passo.core.domain.backup.Backup
import com.callbackdev.passo.core.domain.backup.BackupMerge
import com.callbackdev.passo.core.domain.backup.DayMergePlan
import com.callbackdev.passo.core.domain.today.DayMinute
import com.callbackdev.passo.core.domain.today.TypicalDay
import com.callbackdev.passo.core.domain.today.TypicalDayCalculator
import com.callbackdev.passo.core.domain.today.minuteOfDay
import com.callbackdev.passo.core.domain.tracking.LedgerBatch
import com.callbackdev.passo.core.domain.tracking.TrackingConstants
import com.callbackdev.passo.core.model.DailySummary
import com.callbackdev.passo.core.model.DiagnosticsEvent
import com.callbackdev.passo.core.model.DiagnosticsType
import com.callbackdev.passo.core.model.MinuteSteps
import com.callbackdev.passo.core.model.Profile
import com.callbackdev.passo.core.model.Session
import com.callbackdev.passo.core.model.TrackerState
import com.callbackdev.passo.core.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The tracker state a service may start from, and whether one was dropped as another
 * installation's (restored from a backup).
 */
data class TrackerAdoption(val state: TrackerState?, val restored: Boolean)

/**
 * The step data as the tracking engine and the screens see it, and the one writer of the daily
 * summaries (PLANNING.md §5).
 *
 * The profile and the goal are changed through here, not directly in DataStore, because a
 * change has to reach the days in the right order: the days already over are frozen with the
 * old values first, then the new values are stored, then today is recomputed with them. One
 * lock covers that sequence and the service's writes, so a write never reads a profile that
 * is halfway through changing.
 */
@Singleton
class TrackingRepository
@Inject
constructor(
    private val dao: TrackingDao,
    private val preferences: UserPreferencesDataSource,
    private val todaySource: TodaySource,
) {
    private val summaryLock = Mutex()

    // The legs of the outing under way as last written with a batch: the next writes those that
    // changed since, however many and however far back («Keep going» lays a quarter of an
    // hour's at once, a climb lands on a leg a minute and a half behind), never a fixed few, or a
    // process that died would come back with holes in its splits. Lost with the process, so the
    // first batch after it writes them all.
    private var writtenLegs: Pair<Long, List<SessionLegEntity>>? = null

    private val importedDays = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** A backup's days have just come in: whoever holds today's stored count reads it again. */
    val imported: SharedFlow<Unit> = importedDays.asSharedFlow()

    suspend fun trackerState(): TrackerState? = dao.trackerState()?.let {
        TrackerState(
            bootCount = it.bootCount,
            lastCounterValue = it.lastCounterValue,
            lastSampleElapsedNanos = it.lastSampleElapsedNanos,
            lastSampleWallMillis = it.lastSampleWallMillis,
        )
    }

    /**
     * The tracker state, if this installation of the app wrote it; forgotten otherwise.
     *
     * Android's backup can restore the database onto another phone, or onto this one after a
     * reinstall. The step history is the reader's and is welcome there; the tracker state is
     * not: it is where one sensor's counter stood in one boot session, and read against another
     * counter the first sample would add every step since that phone's boot, or since the
     * reinstall. So the state carries the installation it belongs to ([installedAtMillis], the
     * app's first-install time, which a restore or a reinstall renews and an update keeps), and
     * a state from another one is dropped: the next sample is a baseline, as on a first run.
     * Before the installation was recorded (a build older than this), a state written before
     * this installation existed cannot be its own either.
     */
    suspend fun adoptTrackerState(installedAtMillis: Long): TrackerAdoption = summaryLock.withLock {
        val owner = preferences.trackerInstallation()
        val row = dao.trackerState()
        val foreign = when {
            row == null -> false
            owner != null -> owner != installedAtMillis
            else -> row.updatedAtMillis < installedAtMillis
        }
        if (foreign) dao.deleteTrackerState()
        if (owner != installedAtMillis) preferences.setTrackerInstallation(installedAtMillis)
        TrackerAdoption(state = if (foreign) null else trackerState(), restored = foreign)
    }

    /**
     * Writes a batch from the ledger in one transaction (PLANNING.md §4.5), with the summaries
     * of the days it touches recomputed for the current profile and goal, and [session] (the
     * outing under way, as the batch's steps leave it) in the same transaction.
     */
    suspend fun persist(batch: LedgerBatch, nowWallMillis: Long, session: Session? = null) = summaryLock.withLock {
        val current = preferences.current()
        val legs = session?.legEntities().orEmpty()
        val written = writtenLegs?.takeIf { it.first == session?.id }?.second.orEmpty()
        dao.writeBatch(
            increments = batch.increments.map { MinuteStepsEntity(it.epochMinute, it.localEpochDay, it.steps) },
            state = batch.state?.let {
                TrackerStateEntity(
                    bootCount = it.bootCount,
                    lastCounterValue = it.lastCounterValue,
                    lastSampleElapsedNanos = it.lastSampleElapsedNanos,
                    lastSampleWallMillis = it.lastSampleWallMillis,
                    updatedAtMillis = nowWallMillis,
                )
            },
            diagnostics = batch.diagnostics.map {
                DiagnosticsEventEntity(wallMillis = it.wallMillis, type = it.type.name, detail = it.detail)
            },
            profile = current.profile,
            goalSteps = current.settings.dailyGoalSteps,
            today = todaySource.epochDay(),
            diagnosticsKept = TrackingConstants.DIAGNOSTICS_LOG_SIZE,
            session = session?.toEntity(),
            intervals = session?.intervalEntities().orEmpty(),
            legs = legs.filterIndexed { index, leg -> written.getOrNull(index) != leg },
            // A handful at most, one a Pause the reader touched: written whole each time.
            pauses = session?.pauseEntities().orEmpty(),
        )
        if (session != null && session.id != 0L) writtenLegs = session.id to legs
    }

    /**
     * Changes the profile. Today's estimates follow it; the days already over keep the ones
     * they had (VISION.md: past days are frozen) unless [applyProfileToPastDays] is asked for.
     */
    suspend fun changeProfile(transform: (Profile) -> Profile): Profile = summaryLock.withLock {
        val today = todaySource.epochDay()
        val before = preferences.current()
        dao.finalizeDaysBefore(today, before.profile)
        val profile = preferences.updateProfile(transform)
        if (profile != before.profile) dao.refreshOpenDays(today, profile, before.settings.dailyGoalSteps)
        profile
    }

    /**
     * Changes the settings. A new daily goal becomes today's goal; every day already over keeps
     * the goal it had, so a streak or a record never changes because the goal did.
     */
    suspend fun changeSettings(transform: (UserSettings) -> UserSettings): UserSettings = summaryLock.withLock {
        val today = todaySource.epochDay()
        val before = preferences.current()
        dao.finalizeDaysBefore(today, before.profile)
        val settings = preferences.updateSettings(transform)
        if (settings.dailyGoalSteps != before.settings.dailyGoalSteps) {
            dao.refreshOpenDays(today, before.profile, settings.dailyGoalSteps)
        }
        settings
    }

    /**
     * Forgets where the counter stood, so the next sample is a new baseline, as at the first
     * run. Called when the reader resumes a pause: the hardware counter kept counting while
     * the service was stopped, and without this the first sample after the pause would add
     * every step of it. A pause is the reader saying "don't count these" (PLANNING.md §15).
     * Only while the service is stopped; under the lock, so it never lands between a write's
     * steps and its state.
     */
    suspend fun forgetBaseline() = summaryLock.withLock { dao.deleteTrackerState() }

    /**
     * Brings a backup's days in (ADR 0011), merged with this phone's by `BackupMerge`: every
     * minute at the larger of its two counts, the file's own days as the file froze them, this
     * phone's frozen days taking only the added steps' share, today with today's profile and
     * goal. Under the lock, so no batch of the service lands between the read and the write;
     * one transaction, so an import is all there or not at all.
     */
    suspend fun importDays(backup: Backup): DayMergePlan = summaryLock.withLock {
        val today = todaySource.epochDay()
        val current = preferences.current()
        val incoming = backup.days.flatMap { it.minutes }
        val days = buildSet {
            backup.days.mapTo(this) { it.summary.localEpochDay }
            if (incoming.isNotEmpty()) {
                addAll(dao.daysWithMinutesBetween(incoming.minOf { it.epochMinute }, incoming.maxOf { it.epochMinute }))
            }
        }.toList()
        // In slices: SQLite bounds the number of values one statement may carry.
        val local = days.chunked(QUERY_CHUNK).flatMap { dao.minutesOnDays(it) }
            .map { MinuteSteps(it.epochMinute, it.localEpochDay, it.steps) }
            .groupBy { it.localEpochDay }
        val summaries = dao.allSummaries().associate { it.localEpochDay to it.toModel() }
        val plan = BackupMerge.days(
            backup = backup,
            local = local,
            localSummaries = summaries,
            today = today,
            profile = current.profile,
            goalSteps = current.settings.dailyGoalSteps,
        )
        dao.importDays(
            minutes = plan.minutes.map { MinuteStepsEntity(it.epochMinute, it.localEpochDay, it.steps) },
            summaries = plan.summaries.map { it.toEntity() },
        )
        importedDays.tryEmit(Unit)
        plan
    }

    /** How many days are recorded, as it changes. */
    fun observeDayCount(): Flow<Int> = dao.observeDayCount()

    /** "Apply profile to past data": every recorded day recomputed with the current profile. */
    suspend fun applyProfileToPastDays() = summaryLock.withLock {
        dao.recomputeAll(todaySource.epochDay(), preferences.current().profile)
    }

    suspend fun stepsOn(localEpochDay: Long): Int = dao.stepsOn(localEpochDay)

    fun observeStepsOn(localEpochDay: Long): Flow<Int> = dao.observeStepsOn(localEpochDay)

    /** The minutes of one day, as they are written; oldest first. */
    fun observeMinutesOn(localEpochDay: Long): Flow<List<MinuteSteps>> = dao.observeMinutesOn(localEpochDay)
        .map { rows -> rows.map { MinuteSteps(it.epochMinute, it.localEpochDay, it.steps) } }

    /**
     * The steps of the days from [fromDay] to [toDay] in each hour of the clock, midnight first:
     * a year's rhythm (Your year on foot), read once when its pages open. A year is about a
     * hundred thousand rows, summed here rather than kept.
     */
    suspend fun stepsByHour(fromDay: Long, toDay: Long, zone: ZoneId): List<Long> {
        val hours = LongArray(HOURS)
        for (row in dao.minutesBetween(fromDay, toDay)) {
            hours[(minuteOfDay(row.epochMinute, row.localEpochDay, zone) / MINUTES_PER_HOUR).coerceIn(0, HOURS - 1)] +=
                row.steps.toLong()
        }
        return hours.toList()
    }

    /** The minutes of several days, grouped by day; a day without steps is absent. */
    suspend fun minutesOn(days: List<Long>): Map<Long, List<MinuteSteps>> = dao.minutesOnDays(days)
        .map { MinuteSteps(it.epochMinute, it.localEpochDay, it.steps) }
        .groupBy { it.localEpochDay }

    /**
     * The usual day for [today]: the mean of the same weekday over the past weeks
     * ([TypicalDayCalculator], PLANNING.md §6.2), with each minute placed in [zone]. Null until
     * enough of those days are recorded.
     */
    suspend fun typicalDay(today: Long, zone: ZoneId): TypicalDay? {
        val candidates = TypicalDayCalculator.candidateDays(today)
        val byDay = minutesOn(candidates)
        return TypicalDayCalculator.typical(
            candidates.map { day ->
                byDay[day].orEmpty().map { DayMinute(minuteOfDay(it.epochMinute, it.localEpochDay, zone), it.steps) }
            },
        )
    }

    /** The first day with steps recorded, null before the first: the day tracking began. */
    fun observeFirstRecordedDay(): Flow<Long?> = dao.observeFirstRecordedDay()

    /** One day's summary; null for a day with no steps recorded. */
    fun observeSummary(localEpochDay: Long): Flow<DailySummary?> =
        dao.observeSummary(localEpochDay).map { it?.toModel() }

    /** The summaries from [fromDay] to [toDay] included, oldest first; a day without steps is absent. */
    fun observeSummaries(fromDay: Long, toDay: Long): Flow<List<DailySummary>> =
        dao.observeSummaries(fromDay, toDay).map { rows -> rows.map { it.toModel() } }

    /**
     * Every recorded day, oldest first: what History and Insights are made of. A few thousand
     * rows after years of use (one per day), read once per change.
     */
    fun observeAllSummaries(): Flow<List<DailySummary>> =
        dao.observeAllSummaries().map { rows -> rows.map { it.toModel() } }

    /** The tracking log, oldest first. Unknown types (from a newer build) are skipped. */
    suspend fun diagnostics(): List<DiagnosticsEvent> = dao.diagnostics().mapNotNull { row ->
        DiagnosticsType.entries.firstOrNull {
            it.name == row.type
        }?.let { DiagnosticsEvent(row.wallMillis, it, row.detail) }
    }

    private companion object {
        const val QUERY_CHUNK = 500
        const val HOURS = 24
        const val MINUTES_PER_HOUR = 60
    }
}
