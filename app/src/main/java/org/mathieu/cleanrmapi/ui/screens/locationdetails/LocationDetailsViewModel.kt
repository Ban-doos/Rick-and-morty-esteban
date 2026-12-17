package org.mathieu.cleanrmapi.ui.screens.locationdetails

import android.app.Application
import org.koin.core.component.inject
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview
import org.mathieu.cleanrmapi.domain.usecases.GetLocationUseCase
import org.mathieu.cleanrmapi.presentation.navigation.LocationDetailsNavigation
import org.mathieu.cleanrmapi.ui.core.ViewModel

/** One-shot events of the location details screen; none is needed yet. */
sealed interface LocationDetailsEvent

class LocationDetailsViewModel(application: Application) :
    ViewModel<LocationDetailsState, LocationDetailsEvent>(LocationDetailsState(), application) {

    private val getLocation: GetLocationUseCase by inject()

    private val locationDetailsNavigation: LocationDetailsNavigation by inject()

    /** Loads the location and its residents; a failure is shown on screen instead of closing it. */
    fun init(locationId: Int) {

        fetchData(
            source = { getLocation(locationId) }
        ) {

            onSuccess {
                updateState {
                    copy(
                        name = it.name,
                        type = it.type,
                        dimension = it.dimension,
                        residents = it.residents,
                        error = null
                    )
                }
            }

            onFailure {
                updateState { copy(error = it.toString()) }
            }

            updateState { copy(isLoading = false) }
        }
    }

    /** Back button pressed: closes this screen through the navigation intention. */
    fun onBackClicked() {
        locationDetailsNavigation.goBack()
    }
}

/** What the location details screen displays. */
data class LocationDetailsState(
    val isLoading: Boolean = true,
    val name: String = "",
    val type: String = "",
    val dimension: String = "",
    val residents: List<CharacterPreview> = emptyList(),
    val error: String? = null
)
