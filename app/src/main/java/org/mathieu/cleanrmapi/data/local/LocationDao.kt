package org.mathieu.cleanrmapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity

/**
 * Room access object exposing the queries the repositories need on the location table.
 */
@Dao
interface LocationDao {

    /** Returns the location stored under [id], or `null` when no such row exists. */
    @Query("select * from ${CharacterDatabase.LOCATION_TABLE} where id = :id")
    suspend fun getLocation(id: Int): LocationEntity?

    /** Persists a location, replacing an existing row with the same [LocationEntity.id]. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: LocationEntity)

}
