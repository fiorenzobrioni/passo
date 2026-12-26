package com.callbackdev.passo.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.callbackdev.passo.core.data.backup.AutoBackupStore
import com.callbackdev.passo.core.data.backup.BackupFolder
import com.callbackdev.passo.core.data.backup.SafBackupFolder
import com.callbackdev.passo.core.data.db.PassoDatabase
import com.callbackdev.passo.core.data.db.RouteDao
import com.callbackdev.passo.core.data.db.RouteDatabase
import com.callbackdev.passo.core.data.db.SessionDao
import com.callbackdev.passo.core.data.db.TrackingDao
import com.callbackdev.passo.core.data.db.WayDao
import com.callbackdev.passo.core.data.prefs.UserPreferencesDataSource
import com.callbackdev.passo.core.data.routes.RouteFile
import com.callbackdev.passo.core.data.time.TodaySource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): PassoDatabase =
        Room.databaseBuilder(context, PassoDatabase::class.java, PassoDatabase.NAME).build()

    @Provides
    fun trackingDao(database: PassoDatabase): TrackingDao = database.trackingDao()

    @Provides
    fun sessionDao(database: PassoDatabase): SessionDao = database.sessionDao()

    @Provides
    fun wayDao(database: PassoDatabase): WayDao = database.wayDao()

    /**
     * The routes' own database (docs/adr/0016-location.md, decision 8): a second file, so that
     * Android's cloud backup can be told to carry the first and not this one. Opened the first
     * time a route is written or read: a reader who never measures with GPS never has the file.
     */
    @Provides
    @Singleton
    fun routeDatabase(@ApplicationContext context: Context): RouteDatabase =
        Room.databaseBuilder(context, RouteDatabase::class.java, RouteDatabase.NAME).build()

    @Provides
    fun routeDao(database: RouteDatabase): RouteDao = database.routeDao()

    /** Whether `routes.db` is there, asked before any read of it: a read must never make it. */
    @Provides
    fun routeFile(@ApplicationContext context: Context): RouteFile =
        RouteFile { context.getDatabasePath(RouteDatabase.NAME).exists() }

    /**
     * One instance per process, as DataStore requires. A corrupt file is replaced by an empty
     * one: the reader loses their settings, not their steps, and the app keeps counting.
     */
    @Provides
    @Singleton
    fun preferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile(UserPreferencesDataSource.FILE_NAME) },
        )

    /** The automatic copy's own file, which no backup carries ([AutoBackupStore]). */
    @Provides
    @Singleton
    fun autoBackupStore(@ApplicationContext context: Context): AutoBackupStore = AutoBackupStore(
        PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile(AutoBackupStore.FILE_NAME) },
        ),
    )

    @Provides
    fun backupFolder(@ApplicationContext context: Context): BackupFolder = SafBackupFolder(context.contentResolver)

    @Provides
    fun todaySource(): TodaySource = TodaySource.System
}
