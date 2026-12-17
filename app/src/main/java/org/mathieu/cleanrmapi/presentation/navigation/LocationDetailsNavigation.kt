package org.mathieu.cleanrmapi.presentation.navigation

/**
 * Navigation intentions of the location-details feature.
 *
 * Implemented in `ui.navigation.impl` over the router, like the other features.
 */
interface LocationDetailsNavigation {

    /** Closes the location details screen. */
    fun goBack()
}
