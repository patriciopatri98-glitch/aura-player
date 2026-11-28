package com.auraplayer.presentation.ui.screen.podcasts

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
import com.auraplayer.data.local.entity.PodcastShow
import com.auraplayer.presentation.ui.components.*
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Podcasts Screen
// =============================================================================

@Composable
fun PodcastsScreen(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    // TODO: Connect to ViewModel
    val subscribedShows = remember { emptyList<PodcastShow>() }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Header with FAB
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopEnd
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Podcasts", style = androidx.compose.material3.Typography.headlineMedium, color = colors.onSurface)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AuraIconButton(
                            icon = androidx.compose.material.icons.Icons.Filled.Sort,
                            contentDescription = "Ordenar",
                            onClick = { /* TODO */ }
                        )
                        AuraIconButton(
                            icon = androidx.compose.material.icons.Icons.Filled.FilterList,
                            contentDescription = "Filtrar",
                            onClick = { /* TODO */ }
                        )
                    }
                }
            }
        }

        // Add Podcast Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .align(Alignment.BottomEnd)
        ) {
            FloatingActionButton(
                onClick = { /* TODO: Show add podcast dialog */ },
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Add,
                    contentDescription = "Agregar podcast"
                )
            }
        }

        // Content
        if (subscribedShows.isEmpty()) {
            EmptyState(
                illustration = androidx.compose.material.icons.Icons.Filled.Podcasts,
                title = "No hay podcasts suscritos",
                description = "Agrega un podcast por RSS o busca en el directorio",
                actionLabel = "Agregar podcast",
                onActionClick = { /* TODO */ },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            )
        } else {
            PodcastsGrid(shows = subscribedShows)
        }
    }
}

// =============================================================================
// Podcasts Grid
// =============================================================================
@Composable
fun PodcastsGrid(
    shows: List<PodcastShow>,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    LazyVerticalGrid(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        cells = GridCells.Fixed(2),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(shows) { show ->
            PodcastShowCard(show = show)
        }
    }
}

// =============================================================================
// Podcast Show Card
// =============================================================================
@Composable
fun PodcastShowCard(
    show: PodcastShow,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    val unreadCount = 0 // TODO: Calculate from episodes

    AuraCard(
        modifier = modifier
            .aspectRatio(1f)
            .padding(bottom = 8.dp),
        onClick = { /* TODO: Navigate to show detail */ }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = show.artworkPath ?: show.artworkUrl ?: "",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    placeholder = placeholder {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Filled.Podcasts,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                )

                // Unread badge
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(colors.primary, RoundedCornerShape(9999.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                style = androidx.compose.material3.Typography.labelSmall,
                                color = colors.onPrimary
                            )
                        }
                    )
                }
            }

            // Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = show.title,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    style = androidx.compose.material3.Typography.titleSmall,
                    color = colors.onSurface
                )
                Text(
                    text = show.author ?: "Desconocido",
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    style = androidx.compose.material3.Typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Badge(text = "${show.episodeCount} eps", color = colors.onSurfaceVariant)
                    if (show.autoDownload) {
                        Badge(text = "Auto", color = colors.primary)
                    }
                }
            }
        }
    }
}

// =============================================================================
// Podcast Show Detail Screen (Placeholder)
// =============================================================================
@Composable
fun PodcastShowDetailScreen(
    showId: Long,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // TODO: Implement full show detail with episodes list
        Text(text = "Podcast Show Detail - $showId", style = androidx.compose.material3.Typography.headlineMedium, modifier = Modifier.padding(16.dp))
    }
}

// =============================================================================
// Episode Detail Screen (Placeholder)
// =============================================================================
@Composable
fun EpisodeDetailScreen(
    episodeId: Long,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // TODO: Implement episode detail with player
        Text(text = "Episode Detail - $episodeId", style = androidx.compose.material3.Typography.headlineMedium, modifier = Modifier.padding(16.dp))
    }
}

// =============================================================================
// Add Podcast Dialog (Placeholder)
// =============================================================================
@Composable
fun AddPodcastDialog(
    onDismiss: () -> Unit,
    onSubscribe: (String) -> Unit
) {
    // TODO: Implement RSS URL input dialog with validation
}