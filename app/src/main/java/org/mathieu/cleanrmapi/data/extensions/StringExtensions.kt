package org.mathieu.cleanrmapi.data.extensions

/**
 * Extracts the numeric id at the end of a Rick and Morty API resource URL.
 *
 * Example: `"https://rickandmortyapi.com/api/location/3"` gives `3`.
 *
 * @receiver The URL of a resource of the API (character, location or episode), possibly empty.
 * @return The id found after the last `/`, or `null` when the URL is empty or does not end with a number.
 */
internal fun String.toIdFromUrl(): Int? = substringAfterLast("/").toIntOrNull()
