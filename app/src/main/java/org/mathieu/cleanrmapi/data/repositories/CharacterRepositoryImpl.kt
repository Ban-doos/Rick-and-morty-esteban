package org.mathieu.cleanrmapi.data.repositories

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.mathieu.cleanrmapi.data.local.CharacterDao
import org.mathieu.cleanrmapi.data.local.objects.toEntity
import org.mathieu.cleanrmapi.data.local.objects.toModel
import org.mathieu.cleanrmapi.data.remote.CharacterApi
import org.mathieu.cleanrmapi.data.remote.responses.CharacterResponse
import org.mathieu.cleanrmapi.domain.models.character.Character
import org.mathieu.cleanrmapi.domain.repositories.CharacterRepository
import org.mathieu.cleanrmapi.data.datasources.LocationDataSource

private const val CHARACTER_PREFS = "character_repository_preferences"
private val nextPage = intPreferencesKey("next_characters_page_to_load")

private val Context.dataStore by preferencesDataStore(
    name = CHARACTER_PREFS
)

internal class CharacterRepositoryImpl(
    private val context: Context,
    private val characterApi: CharacterApi,
    private val characterDao: CharacterDao,
    private val locationDataSource: LocationDataSource
) : CharacterRepository {

    /**
     * Streams the stored characters, loading the first page from the API when the table is empty.
     *
     * Each character is mapped with its location read from the local database only: no network
     * call is made per character, so the type and dimension stay empty until the location is cached.
     */
    override suspend fun getCharacters(): Flow<List<Character>> =
        characterDao
            .getCharacters()
            .mapElement { entity -> entity.toModel(location = locationDataSource.getStoredLocation(entity.locationId)) }
            .also { if (it.first().isEmpty()) fetchNext() }


    /**
     * Fetches the next batch of characters and saves them to local storage.
     *
     * This function works as follows:
     * 1. Reads the next page number from the data store.
     * 2. If there's a valid next page (i.e., page is not -1), it fetches characters from the API for that page.
     * 3. Extracts the next page number from the API response and updates the data store with it.
     * 4. Transforms the fetched character data into their corresponding local entities.
     * 5. Saves the transformed entities to the local database.
     *
     * Note: If the `next` attribute from the API response is null or missing, the page number is set to -1, indicating there's no more data to fetch.
     */
    private suspend fun fetchNext() {

        val page = context.dataStore.data.map { prefs -> prefs[nextPage] }.first()

        if (page != -1) {

            val response = characterApi.getCharacters(page)

            val nextPageToLoad = response.info.next?.split("?page=")?.last()?.toInt() ?: -1

            context.dataStore.edit { prefs -> prefs[nextPage] = nextPageToLoad }

            val objects = response.results.map(transform = CharacterResponse::toEntity)

            characterDao.saveCharacters(objects)
        }

    }


    override suspend fun loadMore() = fetchNext()


    /**
     * Retrieves the character with the specified ID.
     *
     * The function follows these steps:
     * 1. Tries to fetch the character from the local storage.
     * 2. If not found locally, it fetches the character from the API and saves it to local storage.
     * 3. If the character is still not found, it throws an exception.
     * 4. Resolves the character's location with [LocationDataSource.getOrFetchLocation] and maps both
     *    to the domain. A network error on the location is not propagated, so that the character can
     *    still be displayed without the details of its location.
     *
     * @param id The unique identifier of the character to retrieve.
     * @return The [Character] object representing the character details.
     * @throws Exception If the character cannot be found both locally and via the API.
     */
    override suspend fun getCharacter(id: Int): Character {
        val entity = characterDao.getCharacter(id)
            ?: characterApi.getCharacter(id = id)?.toEntity()?.also { characterDao.insert(it) }
            ?: throw Exception("Character not found.")

        val location = runCatching { locationDataSource.getOrFetchLocation(entity.locationId) }.getOrNull()

        return entity.toModel(location = location)
    }


}


fun <T> tryOrNull(block: () -> T) = try {
    block()
} catch (_: Exception) {
    null
}

inline fun <T, R> Flow<List<T>>.mapElement(crossinline transform: suspend (value: T) -> R): Flow<List<R>> =
    this.map { list ->
        list.map { element -> transform(element) }
    }