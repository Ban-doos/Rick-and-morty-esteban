package org.mathieu.cleanrmapi.data.local.objects

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.mathieu.cleanrmapi.data.extensions.toIdFromUrl
import org.mathieu.cleanrmapi.data.local.CharacterDatabase
import org.mathieu.cleanrmapi.data.remote.responses.LocationResponse
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview
import org.mathieu.cleanrmapi.domain.models.location.Location
import org.mathieu.cleanrmapi.domain.models.location.LocationPreview

/** Separator used to store the resident ids of a location in a single column. */
private const val RESIDENT_IDS_SEPARATOR = ","

/**
 * Row of the location table: the cached copy of a location fetched from the API.
 *
 * This type never leaves the data layer: it is mapped to the domain by [toModel] and [toPreview].
 *
 * @property id Unique identifier of the location (primary key).
 * @property name Name of the location.
 * @property type Type or category of the location.
 * @property dimension Dimension where the location exists.
 * @property residentIds Ids of the residents joined with [RESIDENT_IDS_SEPARATOR] (e.g. `"1,2,3"`),
 *   since Room cannot store a list without a type converter. Read it through [residentIdList].
 */
@Entity(tableName = CharacterDatabase.LOCATION_TABLE)
class LocationEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residentIds: String
)

/** The resident ids of this location, parsed back from [LocationEntity.residentIds]. */
internal val LocationEntity.residentIdList: List<Int>
    get() = residentIds
        .split(RESIDENT_IDS_SEPARATOR)
        .mapNotNull(String::toIntOrNull)

/**
 * Maps the wire DTO [LocationResponse] to the persisted [LocationEntity].
 *
 * Resident URLs are reduced to their ids with [toIdFromUrl]; URLs without a valid id are dropped.
 */
internal fun LocationResponse.toEntity() = LocationEntity(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residentIds = residents
        .mapNotNull(String::toIdFromUrl)
        .joinToString(RESIDENT_IDS_SEPARATOR)
)

/**
 * Maps the persisted [LocationEntity] to the domain [Location].
 *
 * @param residents The previews of the residents, resolved by the repository from [residentIdList].
 */
internal fun LocationEntity.toModel(residents: List<CharacterPreview>) = Location(
    id = id,
    name = name,
    type = type,
    dimension = dimension,
    residents = residents
)

/** Maps the persisted [LocationEntity] to the domain [LocationPreview], without its residents. */
internal fun LocationEntity.toPreview() = LocationPreview(
    id = id,
    name = name,
    type = type,
    dimension = dimension
)
