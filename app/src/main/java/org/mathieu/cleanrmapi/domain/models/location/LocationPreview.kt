package org.mathieu.cleanrmapi.domain.models.location

import org.mathieu.cleanrmapi.domain.models.character.Character

/**
 * Lightweight version of a [Location], without its residents.
 *
 * Used wherever a location only needs to be presented (for instance inside a [Character]
 * or on a location card), so that loading a character never requires loading every
 * resident of its location.
 *
 * @property id The unique identifier for the location.
 * @property name The name of the location.
 * @property type The type or category of the location (e.g. Planet, Space station).
 * @property dimension The dimension or universe where this location exists.
 */
data class LocationPreview(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String
)
