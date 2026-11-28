package com.auraplayer.presentation.ui.screen.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraplayer.presentation.ui.components.*
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Search Screen
// =============================================================================

@Composable
fun SearchScreen(
    onNavigateToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    val query by remember { mutableStateOf("") }
    val searchResults by remember { mutableStateOf(SearchResults.empty()) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Search Bar
        SearchBar(
            query = query,
            onQueryChange = { query = it },
            onSearchClick = { /* TODO: Perform search */ }
        )

        // Content
        if (query.isBlank()) {
            SearchEmptyState(onNavigateToLibrary = onNavigateToLibrary)
        } else if (searchResults.isEmpty) {
            EmptyState(
                illustration = androidx.compose.material.icons.Icons.Filled.SearchOff,
                title = "Sin resultados",
                description = "No se encontraron coincidencias para \"$query\"",
                actionLabel = "Limpiar búsqueda",
                onActionClick = { query = "" }
            )
        } else {
            SearchResultsContent(results = searchResults)
        }
    }
}

// =============================================================================
// Search Bar
// =============================================================================
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .height(48.dp),
            placeholder = {
                Text(text = "Buscar música, podcasts...", color = colors.onSurfaceVariant)
            },
            leadingIcon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Search,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp)
                )
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                            contentDescription = "Limpiar",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search
            ),
            colors = TextFieldDefaults.textFieldColors(
                containerColor = colors.surfaceContainer,
                focusedContainerColor = colors.surfaceContainer,
                cursorColor = colors.primary,
                focusedIndicatorColor = colors.borderFocus,
                unfocusedIndicatorColor = colors.borderInput,
                disabledIndicatorColor = colors.borderInput
            )
        )
    }
}

// =============================================================================
// Search Empty State
// =============================================================================
@Composable
fun SearchEmptyState(
    onNavigateToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            // Recent Searches
            SectionHeader(title = "Búsquedas recientes")
            RecentSearchesList(searches = emptyList()) // TODO: Connect to ViewModel
        }
        item {
            // Browse Categories
            SectionHeader(title = "Explorar")
            BrowseCategoriesGrid()
        }
        item {
            // Add Podcast
            AuraCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { /* TODO: Show add podcast dialog */ }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.primaryContainer)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Add,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                                .size(24.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .weight(1f)
                    ) {
                        Text(text = "Agregar podcast por RSS", style = androidx.compose.material3.Typography.titleMedium, color = colors.onSurface)
                        Text(text = "Ingresa la URL del feed RSS/Atom/JSON", style = androidx.compose.material3.Typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// =============================================================================
// Recent Searches List
// =============================================================================
@Composable
fun RecentSearchesList(
    searches: List<String>,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    if (searches.isEmpty()) {
        Text(
            text = "No hay búsquedas recientes",
            style = androidx.compose.material3.Typography.bodyMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
        )
    } else {
        LazyColumn(modifier = modifier) {
            items(searches) { search ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.History,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(text = search, style = androidx.compose.material3.Typography.bodyMedium, color = colors.onSurface)
                    }
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                        contentDescription = "Eliminar",
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// =============================================================================
// Browse Categories Grid
// =============================================================================
@Composable
fun BrowseCategoriesGrid(modifier: Modifier = Modifier) {
    val categories = listOf(
        "Música" to androidx.compose.material.icons.Icons.Filled.LibraryMusic,
        "Podcasts" to androidx.compose.material.icons.Icons.Filled.Podcasts,
        "Artistas" to androidx.compose.material.icons.Icons.Filled.Person,
        "Álbumes" to androidx.compose.material.icons.Icons.Filled.Album,
    )
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        categories.forEach { (label, icon) ->
            AuraChip(
                label = label,
                icon = icon,
                onClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Search Results Content
// =============================================================================
@Composable
fun SearchResultsContent(
    results: SearchResults,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if (results.tracks.isNotEmpty()) {
            item {
                SectionHeader(title = "Canciones (${results.tracks.size})")
                items(results.tracks) { track ->
                    MediaCard(
                        artworkUrl = track.artworkPath,
                        title = track.title,
                        subtitle = track.artist,
                        variant = MediaCardVariant.COMPACT,
                        onClick = { /* TODO */ }
                    )
                }
            }
        }
        if (results.albums.isNotEmpty()) {
            item {
                SectionHeader(title = "Álbumes (${results.albums.size})")
                // Album grid
            }
        }
        if (results.artists.isNotEmpty()) {
            item {
                SectionHeader(title = "Artistas (${results.artists.size})")
                // Artist grid
            }
        }
        if (results.playlists.isNotEmpty()) {
            item {
                SectionHeader(title = "Listas (${results.playlists.size})")
                // Playlist list
            }
        }
        if (results.podcasts.isNotEmpty()) {
            item {
                SectionHeader(title = "Podcasts (${results.podcasts.size})")
                // Podcast list
            }
        }
        if (results.episodes.isNotEmpty()) {
            item {
                SectionHeader(title = "Episodios (${results.episodes.size})")
                items(results.episodes) { episode ->
                    MediaCard(
                        artworkUrl = episode.artworkUrl,
                        title = episode.title,
                        subtitle = "${episode.showTitle ?: "Podcast"} • ${formatDuration(episode.durationMs ?: 0)}",
                        variant = MediaCardVariant.RECTANGLE,
                        onClick = { /* TODO */ }
                    )
                }
            }
        }
    }
}

// =============================================================================
// Data Classes
// =============================================================================
data class SearchResults(
    val tracks: List<Any> = emptyList(),
    val albums: List<Any> = emptyList(),
    val artists: List<Any> = emptyList(),
    val playlists: List<Any> = emptyList(),
    val podcasts: List<Any> = emptyList(),
    val episodes: List<Any> = emptyList()
) {
    val isEmpty: Boolean
        get() = tracks.isEmpty() && albums.isEmpty() && artists.isEmpty()
            && playlists.isEmpty() && podcasts.isEmpty() && episodes.isEmpty()

    companion object {
        fun empty() = SearchResults()
    }
}

// =============================================================================
// Helpers
// =============================================================================
private fun formatDuration(ms: Long): String {
    val minutes = ms / 1000 / 60
    val seconds = (ms / 1000) % 60
    return if (minutes >= 60) {
        val hours = minutes / 60
        val mins = minutes % 60
        "$hours h $mins min"
    } else {
        "$minutes min"
    }
}