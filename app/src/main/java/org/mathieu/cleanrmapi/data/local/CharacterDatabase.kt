package org.mathieu.cleanrmapi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import org.mathieu.cleanrmapi.data.local.objects.CharacterEntity
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity

/**
 * Room database of the application's local store: characters and their locations.
 *
 * Successor of the former Realm `RMDatabase` / `RealmDatabase` pair: two entity tables
 * ([CharacterEntity] and [LocationEntity]), schema version 2 since the location table was
 * added, destructive fallback instead of Realm's
 * `deleteRealmIfMigrationNeeded()` — the same "no production migration yet" posture the
 * Realm configuration documented. Provisioned by the Koin `dataModule` through
 * `Room.databaseBuilder`.
 */
@Database(entities = [CharacterEntity::class, LocationEntity::class], version = 2, exportSchema = false)
abstract class CharacterDatabase : RoomDatabase() {

    /** Access point to the character table. */
    abstract fun characterDao(): CharacterDao

    /** DAO of the locations cached by [LocationEntity]. */
    abstract fun locationDao(): LocationDao

    companion object {
        /** Persisted table name of the characters. */
        const val CHARACTER_TABLE = "character_table"

        /** Persisted table name of the locations. */
        const val LOCATION_TABLE = "location_table"
    }

}
