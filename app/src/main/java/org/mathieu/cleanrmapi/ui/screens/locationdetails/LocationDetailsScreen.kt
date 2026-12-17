package org.mathieu.cleanrmapi.ui.screens.locationdetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.SubcomposeAsyncImage
import org.mathieu.cleanrmapi.domain.models.character.CharacterPreview
import org.mathieu.cleanrmapi.ui.core.composables.PreviewContent
import org.mathieu.cleanrmapi.ui.core.theme.Purple40
import org.mathieu.cleanrmapi.ui.navigation.NavScreen
import org.mathieu.projet2.R

/** Back-stack key of the location details: pushing `LocationDetailsScreen(id)` is all it takes to open it. */
data class LocationDetailsScreen(val locationId: Int) : NavScreen {

    @Composable
    override fun MainComponent(modifier: Modifier) {
        val viewModel: LocationDetailsViewModel = viewModel()
        // Collects only while the screen is at least STARTED: no state work in the background.
        val state by viewModel.state.collectAsStateWithLifecycle()

        // Loads once per location, not on every recomposition.
        LaunchedEffect(locationId) { viewModel.init(locationId) }

        LocationDetailsContent(
            modifier = modifier,
            state = state,
            onClickBack = viewModel::onBackClicked
        )
    }
}

/**
 * Stateless content of the location details screen, driven only by [state].
 *
 * Shows a loader while loading, the error if the location could not be loaded, otherwise a list
 * made of a header (name, type, dimension) followed by one row per resident.
 *
 * @param modifier Applied to the [Scaffold].
 * @param state What to display, produced by [LocationDetailsViewModel].
 * @param onClickBack Called when the back arrow of the top bar is clicked.
 */
@Composable
private fun LocationDetailsContent(
    modifier: Modifier = Modifier,
    state: LocationDetailsState = LocationDetailsState(),
    onClickBack: () -> Unit = { }
) = Scaffold(
    modifier = modifier,
    topBar = { LocationDetailsTopBar(title = state.name, onClickBack = onClickBack) }
) { paddingValues ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoading -> CircularProgressIndicator()

            state.error != null -> Text(
                modifier = Modifier.padding(16.dp),
                text = state.error,
                textAlign = TextAlign.Center,
                color = Purple40
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { LocationHeader(state = state) }

                if (state.residents.isEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            text = stringResource(R.string.location_no_residents)
                        )
                    }
                }

                items(state.residents, key = CharacterPreview::id) { resident ->
                    ResidentRow(resident = resident)
                }
            }
        }
    }
}

@Composable
private fun LocationDetailsTopBar(title: String, onClickBack: () -> Unit) = Row(
    modifier = Modifier
        .background(Purple40)
        .fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
) {
    Image(
        modifier = Modifier
            .padding(16.dp)
            .clickable(onClick = onClickBack),
        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = stringResource(R.string.back),
        colorFilter = ColorFilter.tint(Color.White)
    )

    Text(text = title, color = Color.White, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun LocationHeader(state: LocationDetailsState) = Column(
    modifier = Modifier.padding(16.dp)
) {
    Text(text = state.name, style = MaterialTheme.typography.headlineSmall)
    Text(text = state.type, style = MaterialTheme.typography.bodyLarge)
    Text(
        text = stringResource(R.string.location_dimension, state.dimension),
        style = MaterialTheme.typography.bodyMedium
    )
    Text(
        modifier = Modifier.padding(top = 16.dp),
        text = stringResource(R.string.location_residents_title, state.residents.size),
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun ResidentRow(resident: CharacterPreview) = Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    SubcomposeAsyncImage(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape),
        model = resident.avatarUrl,
        contentDescription = null
    )

    Text(
        modifier = Modifier.padding(start = 12.dp),
        text = resident.name,
        style = MaterialTheme.typography.bodyLarge
    )
}

@Preview
@Composable
private fun LocationDetailsPreview() = PreviewContent {
    LocationDetailsContent(
        state = LocationDetailsState(
            isLoading = false,
            name = "Anatomy Park",
            type = "Microverse",
            dimension = "Dimension C-137",
            residents = listOf(CharacterPreview(id = 1, name = "Morty Smith", avatarUrl = ""))
        )
    )
}
