package com.auraplayer.presentation.ui.screen.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraplayer.data.local.entity.MusicTrack
import com.auraplayer.presentation.ui.components.*
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Library Screen
// =============================================================================

@Composable
fun LibraryScreen(
    currentTab: String = "music",
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    val selectedTab by remember { mutableStateOf(currentTab) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Tab Bar
        LibraryTabBar(
            selectedTab = selectedTab,
            onTabClick = { selectedTab = it }
        )

        // Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                "music" -> MusicLibraryContent()
                "playlists" -> PlaylistsLibraryContent()
                "artists" -> ArtistsLibraryContent()
                "albums" -> AlbumsLibraryContent()
                "songs" -> SongsLibraryContent()
                "genres" -> GenresLibraryContent()
                else -> MusicLibraryContent()
            }
        }
    }
}

// =============================================================================
// Library Tab Bar
// =============================================================================
@Composable
fun LibraryTabBar(
    selectedTab: String,
    onTabClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    val tabs = listOf(
        "music" to "Música",
        "playlists" to "Listas",
        "artists" to "Artistas",
        "albums" to "Álbumes",
        "songs" to "Canciones",
        "genres" to "Géneros"
    )

    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEach { (key, label) ->
            val isSelected = selectedTab == key
            androidx.compose.material3.Text(
                text = label,
                style = androidx.compose.material3.Typography.labelLarge,
                color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 12.dp)
                    .then(
                        androidx.compose.material.RippleTheme.defaultRippleTheme
                    )
                    .then(
                        Modifier
                            .pointerInput(Unit) {
                                androidx.compose.foundation.gestures.detectTapGestures(onTap = { onTabClick(key) })
                            }
                            .background(
                                color = if (isSelected) colors.primaryContainer else Color.Transparent,
                                shape = RoundedCornerShape(16.dp)
                            )
                    )
            )
        }
    }
}

// =============================================================================
// Music Library Content (Main view with all categories)
// =============================================================================
@Composable
fun MusicLibraryContent(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            SectionHeader(title = "Artistas")
            ArtistGrid(artists = emptyList()) // TODO: Connect to ViewModel
        }
        item {
            SectionHeader(title = "Álbumes")
            AlbumGrid(albums = emptyList())
        }
        item {
            SectionHeader(title = "Canciones recientes")
            SongList(songs = emptyList())
        }
        item {
            SectionHeader(title = "Géneros")
            GenreChips(genres = emptyList())
        }
    }
}

// =============================================================================
// Artists Grid
// =============================================================================
@Composable
fun ArtistGrid(
    artists: List<Any>, // Artist entity
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    LazyVerticalGrid(
        modifier = modifier,
        cells = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(artists) { artist ->
            AuraCard(
                modifier = Modifier.aspectRatio(1f),
                onClick = { /* TODO */ }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(9999.dp))
                            .background(colors.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Person,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                                .size(48.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nombre del artista",
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                            style = androidx.compose.material3.Typography.titleSmall,
                            color = colors.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "X álbumes • Y canciones",
                            maxLines = 1,
                            style = androidx.compose.material3.Typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// Album Grid
// =============================================================================
@Composable
fun AlbumGrid(
    albums: List<Any>, // Album entity
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        modifier = modifier,
        cells = GridCells.Fixed(3),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(albums) { album ->
            MediaCard(
                artworkUrl = null, // album.artworkPath
                title = "Nombre del álbum",
                subtitle = "Artista",
                variant = MediaCardVariant.SQUARE,
                onClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Song List
// =============================================================================
@Composable
fun SongList(
    songs: List<MusicTrack>,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        items(songs) { song ->
            MediaCard(
                artworkUrl = song.artworkPath,
                title = song.title,
                subtitle = song.artist,
                variant = MediaCardVariant.COMPACT,
                onClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Genre Chips
// =============================================================================
@Composable
fun GenreChips(
    genres: List<String>,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        genres.forEach { genre ->
            AuraChip(
                label = genre,
                onClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Playlists Library Content
// =============================================================================
@Composable
fun PlaylistsLibraryContent(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Tus listas", style = androidx.compose.material3.Typography.headlineSmall, color = colors.onSurface)
                androidx.compose.material3.IconButton(
                    onClick = { /* TODO: Create playlist */ }
                ) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Filled.Add, contentDescription = "Crear lista")
                }
            }
        }
        items(emptyList<Any>()) { playlist -> // TODO: Connect to ViewModel
            MediaCard(
                artworkUrl = null,
                title = "Nombre de la lista",
                subtitle = "X canciones • Y min",
                variant = MediaCardVariant.RECTANGLE,
                onClick = { /* TODO */ }
            )
        }
        item {
            EmptyState(
                illustration = androidx.compose.material.icons.Icons.Filled.PlaylistAdd,
                title = "No hay listas de reproducción",
                description = "Crea tu primera lista para organizar tu música",
                actionLabel = "Crear lista",
                onActionClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Artists Library Content
// =============================================================================
@Composable
fun ArtistsLibraryContent(modifier: Modifier = Modifier) {
    ArtistGrid(artists = emptyList(), modifier = modifier.padding(16.dp))
}

// =============================================================================
// Albums Library Content
// =============================================================================
@Composable
fun AlbumsLibraryContent(modifier: Modifier = Modifier) {
    AlbumGrid(albums = emptyList(), modifier = modifier.padding(16.dp))
}

// =============================================================================
// Songs Library Content
// =============================================================================
@Composable
fun SongsLibraryContent(modifier: Modifier = Modifier) {
    SongList(songs = emptyList(), modifier = modifier.padding(16.dp))
}

// =============================================================================
// Genres Library Content
// =============================================================================
@Composable
fun GenresLibraryContent(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(emptyList<String>()) { genre -> // TODO: Connect to ViewModel
            AuraCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { /* TODO */ }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = genre, style = androidx.compose.material3.Typography.bodyLarge, color = colors.onSurface)
                    Icon(imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight, contentDescription = null, tint = colors.onSurfaceVariant)
                }
            }
        }
    }
}