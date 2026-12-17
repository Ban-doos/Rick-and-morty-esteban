package org.mathieu.cleanrmapi.data.datasources

import org.mathieu.cleanrmapi.data.local.LocationDao
import org.mathieu.cleanrmapi.data.local.objects.LocationEntity
import org.mathieu.cleanrmapi.data.local.objects.toEntity
import org.mathieu.cleanrmapi.data.remote.LocationApi

/**
 * Single access point to locations for the repositories, combining [LocationDao] and [LocationApi].
 *
 * Shared by the character and location repositories, so that the "cache first, then network"
 * lookup of a location is written only once.
 */
internal class LocationDataSource(
    private val locationApi: LocationApi,
    private val locationDao: LocationDao
) {

    /**
     * Reads a location from the local storage only, without any network call.
     *
     * @param id The unique identifier of the location.
     * @return The stored [LocationEntity], or `null` when it is not cached yet.
     */
    suspend fun getStoredLocation(id: Int): LocationEntity? = locationDao.getLocation(id)

    /**
     * Retrieves a location from the local storage first, then from the API, saving it locally.
     *
     * @param id The unique identifier of the location, negative when the location is unknown.
     * @return The [LocationEntity], or `null` when [id] is negative.
     * @throws HttpException if the location is not stored and the API request fails.
     */
    suspend fun getOrFetchLocation(id: Int): LocationEntity? {
        if (id < 0) return null

        return locationDao.getLocation(id)
            ?: locationApi.getLocation(id).toEntity().also { locationDao.insert(it) }
    }

}