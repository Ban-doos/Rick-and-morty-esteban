package org.mathieu.cleanrmapi.domain.usecases

import org.mathieu.cleanrmapi.domain.models.location.Location
import org.mathieu.cleanrmapi.domain.repositories.LocationRepository

/**
 * Gets a location with the preview of its residents.
 *
 * The single entry point of the location details screen into the domain.
 */
class GetLocationUseCase(private val locationRepository: LocationRepository) {

    suspend operator fun invoke(locationId: Int): Location = locationRepository.getLocation(locationId)
}
