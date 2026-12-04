package fr.unilasalle.pleinmalin.ui.map.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.unilasalle.pleinmalin.R
import fr.unilasalle.pleinmalin.data.geocoding.model.City
import fr.unilasalle.pleinmalin.ui.components.GlassSurface
import fr.unilasalle.pleinmalin.ui.map.SearchState

/**
 * Barre de recherche de ville en verre, avec ses suggestions en dessous.
 * Choisir une ville ferme le clavier et déplace la carte.
 */
@Composable
fun MapSearchBar(
    state: SearchState,
    onQueryChange: (String) -> Unit,
    onCitySelected: (City) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    Column(modifier = modifier) {
        GlassSurface(shape = CircleShape, contentPadding = PaddingValues(start = 16.dp, end = 4.dp), elevation = 6.dp) {
            Row(modifier = Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier = Modifier.weight(1f).padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                    if (state.query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.map_search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            // "Entrée" : on prend la première suggestion
                            state.suggestions.firstOrNull()?.let { city ->
                                focusManager.clearFocus()
                                onCitySelected(city)
                            }
                        }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                when {
                    state.isSearching -> CircularProgressIndicator(modifier = Modifier.padding(12.dp).size(20.dp), strokeWidth = 2.dp)
                    state.query.isNotEmpty() -> IconButton(onClick = {
                        focusManager.clearFocus()
                        onClear()
                    }) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.map_search_clear))
                    }
                }
            }
        }
        if (state.suggestions.isNotEmpty() || state.noResult) {
            GlassSurface(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                if (state.noResult) {
                    Text(
                        text = stringResource(R.string.map_search_no_result),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                state.suggestions.forEachIndexed { index, city ->
                    if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                onCitySelected(city)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("${city.name} (${city.postalCode})", style = MaterialTheme.typography.titleSmall)
                        Text(city.context, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
