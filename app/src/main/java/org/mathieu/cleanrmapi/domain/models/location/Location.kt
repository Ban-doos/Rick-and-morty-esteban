package org.mathieu.cleanrmapi.domain.models.location

import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview

/**
 * Represents a specific location within a universe or dimension.
 *
 * @property id The unique identifier for the location.
 * @property name The name of the location.
 * @property type The type or category of the location.
 * @property dimension The specific dimension or universe where this location exists.
 * @property residents The characters known to reside or appear in this location, as lightweight
 *   [CharacterPreview]s so that a location never embeds full characters (and their own location).
 */
data class Location(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: List<CharacterPreview>
)