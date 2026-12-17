package org.mathieu.cleanrmapi.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import org.mathieu.cleanrmapi.data.remote.responses.LocationResponse

/**
 * Remote data source for the `location` endpoint of the Rick and Morty API.
 *
 * @property client The shared Ktor [HttpClient], already configured with the API base URL.
 */
internal class LocationApi(private val client: HttpClient) {

    /**
     * Fetches the details of the location with the given ID.
     *
     * @param id Id of the location, as found at the end of its API URL.
     * @return The [LocationResponse] describing the location, its residents given as URLs.
     * @throws HttpException if the request fails or if the status code is not [HttpStatusCode.OK].
     */
    suspend fun getLocation(id: Int): LocationResponse = client
        .get("location/$id")
        .accept(HttpStatusCode.OK)
        .body()

}
