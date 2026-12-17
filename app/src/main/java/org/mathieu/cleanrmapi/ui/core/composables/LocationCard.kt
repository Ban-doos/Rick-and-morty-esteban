package org.mathieu.cleanrmapi.ui.core.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mathieu.projet2.R

/**
 * Clickable card presenting a location by its name and type.
 *
 * @param name Name of the location.
 * @param type Type of the location; the line is hidden when it is blank (location not cached yet).
 * @param onClick Called when the card is clicked.
 */
@Composable
fun LocationCard(
    name: String,
    type: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) = Card(
    onClick = onClick,
    modifier = modifier.fillMaxWidth()
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = stringResource(R.string.location_card_label),
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium
        )
        if (type.isNotBlank()) {
            Text(
                text = type,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview
@Composable
private fun LocationCardPreview() = PreviewContent {
    LocationCard(name = "Citadel of Ricks", type = "Space station", onClick = { })
}
