package org.mathieu.cleanrmapi.presentation.navigation

/**
 * What the location details screen may ask of the navigation: leaving it.
 *
 * Implemented in `ui.navigation.impl` over the router, like the other features.
 */
interface LocationDetailsNavigation {

    /** Closes the location details screen. */
    fun goBack()
}
