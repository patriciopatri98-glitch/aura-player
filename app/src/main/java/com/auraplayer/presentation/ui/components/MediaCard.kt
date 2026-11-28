package com.auraplayer.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.placeholder
import coil3.request.ImageRequest
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Media Card Component
// =============================================================================

@Composable
fun MediaCard(
    artworkUrl: String?,
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    variant: MediaCardVariant = MediaCardVariant.SQUARE,
    onClick: (() -> Unit)? = null,
    downloadState: DownloadState = DownloadState.IDLE,
    downloadProgress: Float = 0f
) {
    val colors = auraColorScheme()
    val cardModifier = when (variant) {
        MediaCardVariant.SQUARE -> modifier
            .size(160.dp)
            .aspectRatio(1f)
        MediaCardVariant.RECTANGLE -> modifier
            .width(280.dp)
            .height(120.dp)
        MediaCardVariant.COMPACT -> modifier
            .fillMaxWidth()
            .height(72.dp)
    }

    Card(
        modifier = cardModifier
            .clip(RoundedCornerShape(12.dp)),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        when (variant) {
            MediaCardVariant.SQUARE -> squareLayout(artworkUrl, title, subtitle, downloadState, downloadProgress, colors)
            MediaCardVariant.RECTANGLE -> rectangleLayout(artworkUrl, title, subtitle, downloadState, downloadProgress, colors)
            MediaCardVariant.COMPACT -> compactLayout(artworkUrl, title, subtitle, downloadState, downloadProgress, colors)
        }
    }
}

@Composable
private fun squareLayout(
    artworkUrl: String?,
    title: String,
    subtitle: String?,
    downloadState: DownloadState,
    downloadProgress: Float,
    colors: com.auraplayer.presentation.ui.theme.AuraColorScheme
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
                model = artworkUrl ?: "",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                placeholder = placeholder {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Album,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            )

            // Download progress overlay
            if (downloadState == DownloadState.DOWNLOADING) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(progress = downloadProgress, color = colors.primary)
                }
            } else if (downloadState == DownloadState.COMPLETED) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.CheckCircle,
                        contentDescription = "Descargado",
                        tint = colors.success,
                        modifier = Modifier.size(32.dp)
                    )
                }
            } else if (downloadState == DownloadState.ERROR) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Error,
                        contentDescription = "Error",
                        tint = colors.error,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                maxLines = 2,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                style = androidx.compose.material3.Typography.titleSmall,
                color = colors.onSurface
            )
            subtitle?.let {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    style = androidx.compose.material3.Typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun rectangleLayout(
    artworkUrl: String?,
    title: String,
    subtitle: String?,
    downloadState: DownloadState,
    downloadProgress: Float,
    colors: com.auraplayer.presentation.ui.theme.AuraColorScheme
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Artwork
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            AsyncImage(
                model = artworkUrl ?: "",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                placeholder = placeholder {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Podcasts,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            )

            if (downloadState == DownloadState.DOWNLOADING) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(progress = downloadProgress, color = colors.primary)
                }
            }
        }

        // Text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                maxLines = 2,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                style = androidx.compose.material3.Typography.titleMedium,
                color = colors.onSurface
            )
            subtitle?.let {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    style = androidx.compose.material3.Typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }

            // Download state indicator
            when (downloadState) {
                DownloadState.DOWNLOADING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = downloadProgress,
                            modifier = Modifier.weight(1f),
                            color = colors.primary
                        )
                        Text(
                            text = "${(downloadProgress * 100).toInt()}%",
                            style = androidx.compose.material3.Typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                DownloadState.COMPLETED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.CheckCircle,
                            contentDescription = "Descargado",
                            tint = colors.success,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Descargado",
                            style = androidx.compose.material3.Typography.labelSmall,
                            color = colors.success
                        )
                    }
                }
                DownloadState.ERROR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Error,
                            contentDescription = "Error",
                            tint = colors.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Error al descargar",
                            style = androidx.compose.material3.Typography.labelSmall,
                            color = colors.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun compactLayout(
    artworkUrl: String?,
    title: String,
    subtitle: String?,
    downloadState: DownloadState,
    downloadProgress: Float,
    colors: com.auraplayer.presentation.ui.theme.AuraColorScheme
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Artwork
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            AsyncImage(
                model = artworkUrl ?: "",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                placeholder = placeholder {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            )
        }

        // Text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                maxLines = 1,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                style = androidx.compose.material3.Typography.bodyMedium,
                color = colors.onSurface
            )
            subtitle?.let {
                Text(
                    text = it,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.TextOverflow.Ellipsis,
                    style = androidx.compose.material3.Typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // Download button/state
        when (downloadState) {
            DownloadState.IDLE -> {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.GetApp,
                    contentDescription = "Descargar",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(24.dp).padding(16.dp)
                )
            }
            DownloadState.QUEUED -> {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.size(24.dp).padding(16.dp),
                    color = colors.warning
                )
            }
            DownloadState.DOWNLOADING -> {
                CircularProgressIndicator(
                    progress = downloadProgress,
                    modifier = Modifier.size(24.dp).padding(16.dp),
                    color = colors.primary
                )
            }
            DownloadState.PAUSED -> {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.PauseCircle,
                    contentDescription = "Pausado",
                    tint = colors.warning,
                    modifier = Modifier.size(24.dp).padding(16.dp)
                )
            }
            DownloadState.COMPLETED -> {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.CheckCircle,
                    contentDescription = "Descargado",
                    tint = colors.success,
                    modifier = Modifier.size(24.dp).padding(16.dp)
                )
            }
            DownloadState.ERROR -> {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Error,
                    contentDescription = "Error",
                    tint = colors.error,
                    modifier = Modifier.size(24.dp).padding(16.dp)
                )
            }
        }
    }
}

// =============================================================================
// Enums
// =============================================================================
enum class MediaCardVariant {
    SQUARE,      // Album/Playlist grid
    RECTANGLE,   // Episode/Show list
    COMPACT      // Track list item
}

enum class DownloadState {
    IDLE, QUEUED, DOWNLOADING, PAUSED, COMPLETED, ERROR
}

// =============================================================================
// Circular Progress Indicator
// =============================================================================
@Composable
fun CircularProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color,
    strokeWidth: androidx.compose.ui.unit.Dp = 4.dp
) {
    import androidx.compose.foundation.Canvas
    import androidx.compose.ui.graphics.drawscope.drawArc
    import androidx.compose.ui.unit.dp

    Canvas(modifier = modifier) {
        val strokeWidthPx = strokeWidth.toPx()
        val radius = (min(size.width, size.height) - strokeWidthPx) / 2
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)

        // Background circle
        drawArc(
            color = color.copy(alpha = 0.2f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = center - androidx.compose.ui.geometry.Offset(radius, radius),
            size = androidx.compose.ui.geometry.Size(2 * radius, 2 * radius),
            style = androidx.compose.ui.graphics.Stroke(strokeWidthPx)
        )

        // Progress arc
        if (progress > 0) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = center - androidx.compose.ui.geometry.Offset(radius, radius),
                size = androidx.compose.ui.geometry.Size(2 * radius, 2 * radius),
                style = androidx.compose.ui.graphics.Stroke(strokeWidthPx, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
    }
}