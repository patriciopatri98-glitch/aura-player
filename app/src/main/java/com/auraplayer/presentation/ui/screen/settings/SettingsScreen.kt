package com.auraplayer.presentation.ui.screen.settings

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
import androidx.compose.material3.Switch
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
import com.auraplayer.presentation.ui.components.*
import com.auraplayer.presentation.ui.theme.auraColorScheme

// =============================================================================
// Settings Screen
// =============================================================================

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val colors = auraColorScheme()
    // TODO: Connect to SettingsViewModel

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Account / Profile
        item {
            AuraCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(colors.primaryContainer)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Filled.Person,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                                .size(28.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .weight(1f)
                    ) {
                        Text(text = "Aura Player", style = androidx.compose.material3.Typography.titleMedium, color = colors.onSurface)
                        Text(text = "Versión 1.0.0", style = androidx.compose.material3.Typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        }

        // Appearance
        SettingsSection(title = "Apariencia") {
            SettingItem(
                title = "Tema",
                subtitle = "Sistema (Oscuro)",
                icon = androidx.compose.material.icons.Icons.Filled.Palette,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Color de acento",
                subtitle = "Dinámico (Material You)",
                icon = androidx.compose.material.icons.Icons.Filled.ColorLens,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Modo compacto",
                subtitle = "Listas más densas",
                icon = androidx.compose.material.icons.Icons.Filled.ViewCompact,
                trailing = {
                    Switch(checked = false, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Estilo de reproducción",
                subtitle = "Pantalla completa",
                icon = androidx.compose.material.icons.Icons.Filled.Fullscreen,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Tamaño de fuente",
                subtitle = "100%",
                icon = androidx.compose.material.icons.Icons.Filled.FormatSize,
                onClick = { /* TODO */ }
            )
        }

        // Playback
        SettingsSection(title = "Reproducción") {
            SettingItem(
                title = "Crossfade",
                subtitle = "Desactivado",
                icon = androidx.compose.material.icons.Icons.Filled.MergeType,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Reproducción sin pausas",
                subtitle = "Activado",
                icon = androidx.compose.material.icons.Icons.Filled.SkipNext,
                trailing = {
                    Switch(checked = true, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Ecualizador",
                subtitle = "Desactivado",
                icon = androidx.compose.material.icons.Icons.Filled.Equalizer,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Normalización de volumen",
                subtitle = "Desactivado",
                icon = androidx.compose.material.icons.Icons.Filled.VolumeUp,
                trailing = {
                    Switch(checked = false, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Temporizador de apagado",
                subtitle = "Desactivado",
                icon = androidx.compose.material.icons.Icons.Filled.Timer,
                onClick = { /* TODO */ }
            )
        }

        // Downloads
        SettingsSection(title = "Descargas") {
            SettingItem(
                title = "Calidad de música",
                subtitle = "Original",
                icon = androidx.compose.material.icons.Icons.Filled.HighQuality,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Calidad de podcasts",
                subtitle = "Original",
                icon = androidx.compose.material.icons.Icons.Filled.Podcasts,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Solo Wi-Fi",
                subtitle = "Evita usar datos móviles",
                icon = androidx.compose.material.icons.Icons.Filled.Wifi,
                trailing = {
                    Switch(checked = true, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Límite de almacenamiento",
                subtitle = "80% del espacio libre",
                icon = androidx.compose.material.icons.Icons.Filled.Storage,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Auto-eliminar reproducidos",
                subtitle = "Activado",
                icon = androidx.compose.material.icons.Icons.Filled.DeleteSweep,
                trailing = {
                    Switch(checked = true, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Descargar solo cargando",
                subtitle = "Desactivado",
                icon = androidx.compose.material.icons.Icons.Filled.BatteryChargingFull,
                trailing = {
                    Switch(checked = false, onCheckedChange = { /* TODO */ })
                }
            )
        }

        // Podcasts
        SettingsSection(title = "Podcasts") {
            SettingItem(
                title = "Auto-descargar nuevos episodios",
                subtitle = "Activado (solo Wi-Fi y cargando)",
                icon = androidx.compose.material.icons.Icons.Filled.GetApp,
                trailing = {
                    Switch(checked = true, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Saltar silencios",
                subtitle = "Desactivado",
                icon = androidx.compose.material.icons.Icons.Filled.VolumeOff,
                trailing = {
                    Switch(checked = false, onCheckedChange = { /* TODO */ })
                }
            )
            SettingItem(
                title = "Velocidad por defecto",
                subtitle = "1.0x",
                icon = androidx.compose.material.icons.Icons.Filled.Speed,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Idioma de transcripciones",
                subtitle = "Automático",
                icon = androidx.compose.material.icons.Icons.Filled.ClosedCaption,
                onClick = { /* TODO */ }
            )
        }

        // Storage
        SettingsSection(title = "Almacenamiento") {
            SettingItem(
                title = "Carpetas de música",
                subtitle = "1 carpeta seleccionada",
                icon = androidx.compose.material.icons.Icons.Filled.Folder,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Escanear biblioteca",
                subtitle = "Buscar archivos nuevos",
                icon = androidx.compose.material.icons.Icons.Filled.Refresh,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Limpiar caché",
                subtitle = "Liberar espacio temporal",
                icon = androidx.compose.material.icons.Icons.Filled.CleaningServices,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Eliminar todas las descargas",
                subtitle = "Liberar ${formatBytes(0)}",
                icon = androidx.compose.material.icons.Icons.Filled.DeleteForever,
                textColor = colors.error,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Exportar biblioteca (JSON)",
                subtitle = "Copia de seguridad completa",
                icon = androidx.compose.material.icons.Icons.Filled.FileDownload,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Importar biblioteca (JSON)",
                subtitle = "Restaurar desde copia",
                icon = androidx.compose.material.icons.Icons.Filled.FileUpload,
                onClick = { /* TODO */ }
            )
        }

        // Advanced
        SettingsSection(title = "Avanzado") {
            SettingItem(
                title = "Permisos",
                subtitle = "Gestionar permisos de la app",
                icon = androidx.compose.material.icons.Icons.Filled.Security,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Registros de depuración",
                subtitle = "Ver logs internos",
                icon = androidx.compose.material.icons.Icons.Filled.BugReport,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Restablecer ajustes",
                subtitle = "Volver a valores de fábrica",
                icon = androidx.compose.material.icons.Icons.Filled.Restore,
                textColor = colors.error,
                onClick = { /* TODO */ }
            )
        }

        // About
        SettingsSection(title = "Acerca de") {
            SettingItem(
                title = "Versión",
                subtitle = "1.0.0 (build 1)",
                icon = androidx.compose.material.icons.Icons.Filled.Info,
            )
            SettingItem(
                title = "Licencias de código abierto",
                subtitle = "Ver licencias",
                icon = androidx.compose.material.icons.Icons.Filled.Description,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Política de privacidad",
                subtitle = "Leer política",
                icon = androidx.compose.material.icons.Icons.Filled.PrivacyTip,
                onClick = { /* TODO */ }
            )
            SettingItem(
                title = "Enviar comentarios",
                subtitle = "Reportar error o sugerencia",
                icon = androidx.compose.material.icons.Icons.Filled.Feedback,
                onClick = { /* TODO */ }
            )
        }
    }
}

// =============================================================================
// Settings Section
// =============================================================================
@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            style = androidx.compose.material3.Typography.labelSmall.copy(
                letterSpacing = 1.5.dp
            ),
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp, bottom = 4.dp)
        )
        AuraCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                content()
            }
        }
    }
}

// =============================================================================
// Setting Item
// =============================================================================
@Composable
fun SettingItem(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: @Composable () -> Unit = {},
    textColor: androidx.compose.ui.graphics.Color? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = auraColorScheme()
    val itemColor = textColor ?: colors.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .then(
                Modifier
                    .pointerInput(Unit) {
                        androidx.compose.foundation.gestures.detectTapGestures(onTap = onClick)
                    }
                    .background(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(0.dp)
                    )
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceContainer)
            ) {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center)
                        .size(20.dp)
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = androidx.compose.material3.Typography.bodyMedium,
                color = itemColor
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = androidx.compose.material3.Typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        trailing()
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant
        )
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