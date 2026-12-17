package org.mathieu.cleanrmapi.domain.models.character

/**
 * Lightweight version of a [Character], holding only what is needed to list it.
 *
 * Used as the residents of a location, so that a location never embeds full characters
 * (which would themselves embed their location).
 *
 * @property id The unique identifier for the character.
 * @property name The name of the character.
 * @property avatarUrl A URL pointing to an avatar or image of the character.
 */
data class CharacterPreview(
    val id: Int,
    val name: String,
    val avatarUrl: String,
)