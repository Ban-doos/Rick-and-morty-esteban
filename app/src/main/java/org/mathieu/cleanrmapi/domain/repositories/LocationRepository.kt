package org.mathieu.cleanrmapi.domain.repositories

import org.mathieu.cleanrmapi.domain.models.location.Location

/**
 * Domain contract to access the locations of the Rick and Morty universe.
 *
 * The UI only knows this interface: whether the data comes from the cache or the API
 * is an implementation detail of the data layer.
 */
interface LocationRepository {

    /**
     * Fetches the details of a location, with a preview of each of its residents.
     *
     * @param id The unique identifier of the location to fetch.
     * @return The [Location], its residents in the order given by the API.
     * @throws Exception If the location cannot be found locally nor via the API,
     *   or if a network error occurs while loading it or its residents.
     */
    suspend fun getLocation(id: Int): Location
}
