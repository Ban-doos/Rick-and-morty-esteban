package org.mathieu.cleanrmapi.data.repositories

import org.mathieu.cleanrmapi.data.datasources.LocationDataSource
import org.mathieu.cleanrmapi.data.local.CharacterDao
import org.mathieu.cleanrmapi.data.local.objects.residentIdList
import org.mathieu.cleanrmapi.data.local.objects.toModel
import org.mathieu.cleanrmapi.data.local.objects.toPreview
import org.mathieu.cleanrmapi.data.remote.CharacterApi
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview
import org.mathieu.cleanrmapi.domain.models.location.Location
import org.mathieu.cleanrmapi.domain.repositories.LocationRepository

/**
 * Implementation of [LocationRepository] backed by the local database and the Rick and Morty API.
 *
 * The location itself comes from [LocationDataSource] (cache first, then network). Its residents
 * are resolved as [CharacterPreview]: stored characters are read from [CharacterDao], and the
 * missing ones are fetched from [CharacterApi] in a single request.
 */
internal class LocationRepositoryImpl(
    private val locationDataSource: LocationDataSource,
    private val characterApi: CharacterApi,
    private val characterDao: CharacterDao
) : LocationRepository {

    override suspend fun getLocation(id: Int): Location {
        val entity = locationDataSource.getOrFetchLocation(id)
            ?: throw Exception("Location not found.")

        return entity.toModel(residents = getResidents(entity.residentIdList))
    }

    /**
     * Resolves the previews of the given residents, keeping the order of [ids].
     *
     * Residents fetched from the API are not saved, so that they do not show up in the
     * paginated character list, which is read from the same table.
     *
     * @param ids The ids of the residents of the location.
     * @return The preview of every resident found, locally or via the API.
     */
    private suspend fun getResidents(ids: List<Int>): List<CharacterPreview> {
        if (ids.isEmpty()) return emptyList()

        val stored = characterDao.getCharactersByIds(ids).map { it.toPreview() }
        val missingIds = ids - stored.map { it.id }.toSet()
        val fetched = characterApi.getCharactersByIds(missingIds).map { it.toPreview() }

        val previewsById = (stored + fetched).associateBy { it.id }
        return ids.mapNotNull { previewsById[it] }
    }

}
