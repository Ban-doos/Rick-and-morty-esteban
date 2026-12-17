package org.mathieu.cleanrmapi.data.local.objects

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.mathieu.cleanrmapi.data.extensions.toIdFromUrl
import org.mathieu.cleanrmapi.data.local.CharacterDatabase
import org.mathieu.cleanrmapi.data.remote.responses.CharacterResponse
import org.mathieu.cleanrmapi.data.repositories.tryOrNull
import org.mathieu.cleanrmapi.domain.models.character.Character
import org.mathieu.cleanrmapi.domain.models.character.CharacterGender
import org.mathieu.cleanrmapi.domain.models.character.CharacterStatus
import org.mathieu.cleanrmapi.domain.models.location.LocationPreview
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview

/**
 * Room entity of a character stored in the local database.
 *
 * Every persisted field and field name is carried over verbatim from the former Realm
 * `CharacterObject` (same presence semantics: all fields are non-null exactly as the
 * Realm object declared them). This type never leaves the data layer — mapping to and
 * from the domain [Character] is done by [toModel] / [toEntity] below.
 *
 * @property id Unique identifier of the character (primary key).
 * @property name Name of the character.
 * @property status Current status of the character (e.g. 'Alive', 'Dead').
 * @property species Biological species of the character.
 * @property type The type or subspecies of the character.
 * @property gender Gender of the character (e.g. 'Female', 'Male').
 * @property originName The origin location name.
 * @property originId The origin location id.
 * @property locationName The current location name.
 * @property locationId The current location id.
 * @property image URL pointing to the character's avatar image.
 * @property created Timestamp indicating when the character entity was created in the database.
 */
@Entity(tableName = CharacterDatabase.CHARACTER_TABLE)
class CharacterEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val originName: String,
    val originId: Int,
    val locationName: String,
    val locationId: Int,
    val image: String,
    val created: String
)

/**
 * Maps the wire DTO [CharacterResponse] to the persisted [CharacterEntity].
 *
 * `originId` and `locationId` are extracted from their URLs with [toIdFromUrl], and fall back
 * to `-1` when the URL is empty (unknown origin or location).
 */
internal fun CharacterResponse.toEntity() = CharacterEntity(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    originName = origin.name,
    originId = origin.url.toIdFromUrl() ?: -1,
    locationName = location.name,
    locationId = location.url.toIdFromUrl() ?: -1,
    image = image,
    created = created
)

/**
 * Maps the persisted [CharacterEntity] to the domain [Character].
 *
 * Unknown enum literals fall back to "CharacterStatus.Unknown" / "CharacterGender.Unknown",
 * the origin stays a name-to-id `Pair`, and the avatar URL is the `image` field.
 *
 * @param location The stored location of the character, or `null` when it is not known yet.
 *   In that case the "LocationPreview" is built from "CharacterEntity.locationId" and
 *   "CharacterEntity.locationName" only, with an empty type and dimension.
 */
internal fun CharacterEntity.toModel(location: LocationEntity?) = Character(
    id = id,
    name = name,
    status = tryOrNull { CharacterStatus.valueOf(status) } ?: CharacterStatus.Unknown,
    species = species,
    type = type,
    gender = tryOrNull { CharacterGender.valueOf(gender) } ?: CharacterGender.Unknown,
    origin = originName to originId,
    location = location?.toPreview() ?: LocationPreview(
        id = locationId,
        name = locationName,
        type = "",
        dimension = ""
    ),
    avatarUrl = image
)

/** Maps the persisted [CharacterEntity] to the domain [CharacterPreview]. */
internal fun CharacterEntity.toPreview() = CharacterPreview(
    id = id,
    name = name,
    avatarUrl = image
)

/**
 * Maps the wire DTO [CharacterResponse] straight to the domain [CharacterPreview], without
 * persisting it: used for residents of a location that are not stored locally.
 */
internal fun CharacterResponse.toPreview() = CharacterPreview(
    id = id,
    name = name,
    avatarUrl = image
)