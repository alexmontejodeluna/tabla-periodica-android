/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import es.tablaperiodica.app.R
import es.tablaperiodica.app.domain.model.PtableTab
import es.tablaperiodica.app.ui.theme.ThemeMode

@Composable
fun TopNavigationBar(
    activeTab: PtableTab,
    wideLayout: Boolean,
    showWideToggle: Boolean,
    colorBlindPalette: Boolean,
    themeMode: ThemeMode,
    isCompact: Boolean,
    onSelectTab: (PtableTab) -> Unit,
    onOpenSearch: () -> Unit,
    onToggleWideLayout: () -> Unit,
    onToggleColorBlind: () -> Unit,
    onCycleTheme: () -> Unit,
    onShowSources: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isCompact) 12.dp else 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Tabla Periódica",
                            style = if (isCompact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!isCompact) {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "IUPAC · Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = "por ${stringResource(R.string.app_author)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.semantics { contentDescription = "Buscar elemento" },
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    }

                    if (showWideToggle) {
                        IconToggleButton(
                            checked = wideLayout,
                            onCheckedChange = { onToggleWideLayout() },
                            modifier = Modifier.semantics {
                                contentDescription = if (wideLayout) {
                                    "Cambiar a vista estándar de 18 columnas"
                                } else {
                                    "Cambiar a vista ancha de 32 columnas"
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewColumn,
                                contentDescription = null,
                                tint = if (wideLayout) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    IconToggleButton(
                        checked = colorBlindPalette,
                        onCheckedChange = { onToggleColorBlind() },
                        modifier = Modifier.semantics {
                            contentDescription = if (colorBlindPalette) {
                                "Desactivar paleta para daltonismo"
                            } else {
                                "Activar paleta accesible para daltonismo"
                            }
                        },
                    ) {
                        Icon(
                            imageVector = if (colorBlindPalette) Icons.Rounded.Visibility else Icons.Rounded.Contrast,
                            contentDescription = null,
                            tint = if (colorBlindPalette) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    IconButton(
                        onClick = onCycleTheme,
                        modifier = Modifier.semantics {
                            contentDescription = "Cambiar tema. Actual: ${themeMode.labelEs}"
                        },
                    ) {
                        val icon = when (themeMode) {
                            ThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                            ThemeMode.LIGHT -> Icons.Rounded.LightMode
                            ThemeMode.DARK -> Icons.Rounded.DarkMode
                        }
                        Icon(icon, contentDescription = null)
                    }

                    IconButton(
                        onClick = onShowSources,
                        modifier = Modifier.semantics { contentDescription = "Fuentes científicas y capacidades del sistema" },
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null)
                    }
                }
            }

            SecondaryScrollableTabRow(
                selectedTabIndex = activeTab.ordinal,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                PtableTab.entries.forEach { tab ->
                    Tab(
                        selected = tab == activeTab,
                        onClick = { onSelectTab(tab) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = tab.titleEs,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (tab == activeTab) FontWeight.SemiBold else FontWeight.Normal,
                                )
                                if (!tab.isImplemented) {
                                    Text(
                                        text = "·",
                                        color = MaterialTheme.colorScheme.outline,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        },
                        modifier = Modifier.semantics {
                            contentDescription = if (tab.isImplemented) {
                                "Pestaña ${tab.titleEs}"
                            } else {
                                "Pestaña ${tab.titleEs}, próxima fase"
                            }
                        },
                    )
                }
            }
        }
    }
}
