package com.auraplayer.presentation.ui.screen.home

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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraplayer.data.local.entity.MusicTrack
import com.auraplayer.data.local.entity.PodcastEpisode
import com.auraplayer.presentation.ui.components.*
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Home Screen
// =============================================================================

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()

    // TODO: Connect to ViewModel for real data
    val recentTracks = remember { emptyList<MusicTrack>() }
    val recentEpisodes = remember { emptyList<PodcastEpisode>() }
    val continuePlaying = remember { null } // MusicTrack or PodcastEpisode

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Continue Playing Card
            continuePlaying?.let { item ->
                ContinuePlayingCard(item = item)
            }

            // Quick Actions
            QuickActionsRow(onSearchClick = onNavigateToSearch)

            // Recently Played Music
            if (recentTracks.isNotEmpty()) {
                SectionHeader(
                    title = "Reproducido recientemente",
                    actionLabel = "Ver todo"
                )
                MusicGrid(tracks = recentTracks)
            }

            // New Episodes
            if (recentEpisodes.isNotEmpty()) {
                SectionHeader(
                    title = "Episodios nuevos",
                    actionLabel = "Ver todo"
                )
                EpisodeList(episodes = recentEpisodes)
            }

            // Empty State
            if (recentTracks.isEmpty() && recentEpisodes.isEmpty() && continuePlaying == null) {
                EmptyState(
                    illustration = androidx.compose.material.icons.Icons.Filled.LibraryMusic,
                    title = "Bienvenido a Aura Player",
                    description = "Agrega tu música y suscríbete a podcasts para empezar",
                    actionLabel = "Escanear carpeta de música",
                    onActionClick = { /* TODO */ }
                )
            }
        }
    }
}

// =============================================================================
// Continue Playing Card
// =============================================================================
@Composable
fun ContinuePlayingCard(
    item: Any, // MusicTrack or PodcastEpisode
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    AuraCard(modifier = modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Artwork
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surfaceVariant)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                )
            }

            // Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Continuar reproduciendo",
                    style = androidx.compose.material3.Typography.labelSmall,
                    color = colors.primary
                )
                Text(
                    text = "Título del elemento",
                    style = androidx.compose.material3.Typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
                Text(
                    text = "Artista / Podcast",
                    style = androidx.compose.material3.Typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                )
            }

            // Play Button
            androidx.compose.material3.Button(
                onClick = { /* TODO */ },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.PlayArrow,
                    contentDescription = "Reproducir",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// =============================================================================
// Quick Actions Row
// =============================================================================
@Composable
fun QuickActionsRow(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AuraChip(
            label = "Escanear música",
            icon = androidx.compose.material.icons.Icons.Filled.FolderOpen,
            onClick = { /* TODO */ }
        )
        AuraChip(
            label = "Agregar podcast",
            icon = androidx.compose.material.icons.Icons.Filled.Add,
            onClick = { /* TODO */ }
        )
        AuraChip(
            label = "Buscar",
            icon = androidx.compose.material.icons.Icons.Filled.Search,
            onClick = onSearchClick
        )
    }
}

// =============================================================================
// Music Grid
// =============================================================================
@Composable
fun MusicGrid(
    tracks: List<MusicTrack>,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    LazyVerticalGrid(
        modifier = modifier.padding(horizontal = 16.dp),
        cells = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        items(tracks) { track ->
            MediaCard(
                artworkUrl = track.artworkPath,
                title = track.title,
                subtitle = track.artist,
                variant = MediaCardVariant.SQUARE,
                onClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Episode List
// =============================================================================
@Composable
fun EpisodeList(
    episodes: List<PodcastEpisode>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(episodes) { episode ->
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