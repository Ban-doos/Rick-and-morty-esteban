package org.mathieu.cleanrmapi.di

import android.app.Application
import androidx.room.Room
import io.ktor.client.HttpClient
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.mathieu.cleanrmapi.data.datasources.LocationDataSource
import org.mathieu.cleanrmapi.data.local.CharacterDatabase
import org.mathieu.cleanrmapi.data.managers.VibrationManagerImpl
import org.mathieu.cleanrmapi.data.remote.CharacterApi
import org.mathieu.cleanrmapi.data.remote.LocationApi
import org.mathieu.cleanrmapi.data.remote.createHttpClient
import org.mathieu.cleanrmapi.data.repositories.CharacterRepositoryImpl
import org.mathieu.cleanrmapi.data.repositories.LocationRepositoryImpl
import org.mathieu.cleanrmapi.domain.managers.VibrationManager
import org.mathieu.cleanrmapi.domain.repositories.CharacterRepository
import org.mathieu.cleanrmapi.domain.repositories.LocationRepository

//https://rickandmortyapi.com/documentation/#rest
private const val RMAPI_URL = "https://rickandmortyapi.com/api/"

/**
 * Builds the Room database of the local character store.
 *
 * No migration is written: when the schema version changes, every table is dropped
 * (`dropAllTables = true`, including tables Room does not manage) and the cache is rebuilt
 * from the API, so no stale data survives a schema change. This mirrors the former Realm
 * configuration's `deleteRealmIfMigrationNeeded()` posture.
 */
private fun provideDataBase(application: Application): CharacterDatabase =
    Room.databaseBuilder(
        application,
        CharacterDatabase::class.java,
        "rick_and_morty_database"
    )
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

val dataModule = module {

    single<HttpClient> {
        createHttpClient(
            baseUrl = RMAPI_URL
        )
    }

    single { provideDataBase(androidApplication()) }

    single { get<CharacterDatabase>().characterDao() }

    single { get<CharacterDatabase>().locationDao() }

    single { CharacterApi(get()) }

    single { LocationApi(get()) }

    single { LocationDataSource(get(), get()) }

    single<CharacterRepository> { CharacterRepositoryImpl(get(), get(), get(), get()) }

    single<LocationRepository> { LocationRepositoryImpl(get(), get(), get()) }

    // Bound to its domain interface: view models only see VibrationManager, never the Android
    // implementation. The application context is used because the manager is a singleton:
    // holding an Activity would leak it after the screen is closed.
    single<VibrationManager> { VibrationManagerImpl(androidContext()) }

}