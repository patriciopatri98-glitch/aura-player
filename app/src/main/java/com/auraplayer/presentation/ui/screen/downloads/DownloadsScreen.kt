package com.auraplayer.presentation.ui.screen.downloads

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
import com.auraplayer.data.local.entity.DownloadTask
import com.auraplayer.presentation.ui.components.*
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Downloads Screen
// =============================================================================

@Composable
fun DownloadsScreen(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    val selectedFilter by remember { mutableStateOf(DownloadFilter.ALL) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Filter Tabs
        DownloadFilterTabs(
            selectedFilter = selectedFilter,
            onFilterChange = { selectedFilter = it }
        )

        // Storage Summary
        StorageSummaryCard()

        // Downloads List
        DownloadsList(filter = selectedFilter)

        // Empty State
        // TODO: Show when list is empty
    }
}

// =============================================================================
// Download Filter Tabs
// =============================================================================
@Composable
fun DownloadFilterTabs(
    selectedFilter: DownloadFilter,
    onFilterChange: (DownloadFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DownloadFilter.values().forEach { filter ->
            val isSelected = selectedFilter == filter
            androidx.compose.material3.Text(
                text = filter.label,
                style = androidx.compose.material3.Typography.labelLarge,
                color = if (isSelected) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 12.dp)
                    .then(
                        Modifier
                            .pointerInput(Unit) {
                                androidx.compose.foundation.gestures.detectTapGestures(onTap = { onFilterChange(filter) })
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
// Download Filter Enum
// =============================================================================
enum class DownloadFilter(val label: String) {
    ALL("Todos"),
    MUSIC("Música"),
    PODCASTS("Podcasts"),
    ACTIVE("Activas"),
    COMPLETED("Completadas"),
    FAILED("Fallidas")
}

// =============================================================================
// Storage Summary Card
// =============================================================================
@Composable
fun StorageSummaryCard(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    AuraCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Almacenamiento", style = androidx.compose.material3.Typography.titleMedium, color = colors.onSurface)
                Text(
                    text = "2.4 GB de 8 GB usados",
                    style = androidx.compose.material3.Typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
            // Progress Bar
            androidx.compose.material3.LinearProgressIndicator(
                progress = 0.3f,
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = colors.primary,
                trackColor = colors.surfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StorageStat(label = "Música", value = "1.2 GB", color = colors.primary)
                StorageStat(label = "Podcasts", value = "800 MB", color = colors.tertiary)
                StorageStat(label = "Caché", value = "200 MB", color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun StorageStat(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, style = androidx.compose.material3.Typography.titleSmall, color = color)
        Text(text = label, style = androidx.compose.material3.Typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// =============================================================================
// Downloads List
// =============================================================================
@Composable
fun DownloadsList(
    filter: DownloadFilter,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    // TODO: Connect to ViewModel for real data
    val downloads = remember { emptyList<DownloadTask>() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (downloads.isEmpty()) {
            item {
                EmptyState(
                    illustration = androidx.compose.material.icons.Icons.Filled.DownloadDone,
                    title = when (filter) {
                        DownloadFilter.ACTIVE -> "No hay descargas activas"
                        DownloadFilter.COMPLETED -> "No hay descargas completadas"
                        DownloadFilter.FAILED -> "No hay descargas fallidas"
                        else -> "No hay descargas"
                    },
                    description = when (filter) {
                        DownloadFilter.ACTIVE -> "Las descargas en progreso aparecerán aquí"
                        DownloadFilter.COMPLETED -> "Los archivos descargados aparecerán aquí"
                        DownloadFilter.FAILED -> "Los errores de descarga aparecerán aquí"
                        else -> "Descarga música y podcasts para escucharlos sin conexión"
                    },
                    actionLabel = if (filter == DownloadFilter.ALL) "Ir a biblioteca" else null,
                    onActionClick = { /* TODO */ }
                )
            }
        } else {
            items(downloads) { download ->
                DownloadItem(download = download)
            }
        }
    }
}

// =============================================================================
// Download Item
// =============================================================================
@Composable
fun DownloadItem(
    download: DownloadTask,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    val progress = if (download.totalBytes > 0) {
        download.downloadedBytes.toFloat() / download.totalBytes
    } else 0f

    AuraCard(
        modifier = modifier.fillMaxWidth(),
        onClick = { /* TODO: Show actions */ }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Título de la descarga", // TODO: Get from source
                        style = androidx.compose.material3.Typography.bodyMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Badge(text = download.sourceType.uppercase(), color = colors.primary)
                        Badge(text = formatBytes(download.totalBytes), color = colors.onSurfaceVariant)
                    }
                }
                // Status Icon
                when (download.status) {
                    "downloading" -> {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            progress = progress,
                            color = colors.primary
                        )
                    }
                    "paused" -> {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.PauseCircle,
                            contentDescription = "Pausado",
                            tint = colors.warning,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    "completed" -> {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.CheckCircle,
                            contentDescription = "Completado",
                            tint = colors.success,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    "failed" -> {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Error,
                            contentDescription = "Error",
                            tint = colors.error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Schedule,
                            contentDescription = "En cola",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Progress Bar
            if (download.status in listOf("downloading", "paused")) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = if (download.status == "downloading") colors.primary else colors.warning,
                    trackColor = colors.surfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = androidx.compose.material3.Typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "${formatBytes(download.downloadedBytes)} / ${formatBytes(download.totalBytes)}",
                        style = androidx.compose.material3.Typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            // Actions
            if (download.status == "failed") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.TextButton(
                        onClick = { /* TODO: Retry */ }
                    ) {
                        Text(text = "Reintentar")
                    }
                    androidx.compose.material3.TextButton(
                        onClick = { /* TODO: Show error */ }
                    ) {
                        Text(text = "Ver error")
                    }
                    androidx.compose.material3.TextButton(
                        onClick = { /* TODO: Delete */ }
                    ) {
                        Text(text = "Eliminar")
                    }
                }
            } else if (download.status == "completed") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.TextButton(
                        onClick = { /* TODO: Open file */ }
                    ) {
                        Text(text = "Abrir")
                    }
                    androidx.compose.material3.TextButton(
                        onClick = { /* TODO: Delete */ }
                    ) {
                        Text(text = "Eliminar")
                    }
                }
            }
        }
    }
}

// =============================================================================
// Badge Component
// =============================================================================
@Composable
fun Badge(text: String, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = text, style = androidx.compose.material3.Typography.labelSmall, color = color)
    }
}

// =============================================================================
// Helpers
// =============================================================================
private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1_000_000_000 -> String.format("%.1f GB", bytes / 1_000_000_000.0)
        bytes >= 1_000_000 -> String.format("%.1f MB", bytes / 1_000_000.0)
        bytes >= 1_000 -> String.format("%.1f KB", bytes / 1_000.0)
        else -> "$bytes B"
    }
}