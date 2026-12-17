package org.mathieu.cleanrmapi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity

/**
 * Room queries on the location table. Only two operations: locations are never listed,
 * they are only read by id and cached after a network fetch.
 */
@Dao
interface LocationDao {

    /** The cached location with this [id]; `null` means it must be fetched from the API. */
    @Query("select * from ${CharacterDatabase.LOCATION_TABLE} where id = :id")
    suspend fun getLocation(id: Int): LocationEntity?

    /** Caches a location; a newer copy of the same id overwrites the old one. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: LocationEntity)

}
