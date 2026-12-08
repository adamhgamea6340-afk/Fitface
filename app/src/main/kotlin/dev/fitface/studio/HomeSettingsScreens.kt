
package dev.fitface.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onOpenLibrary: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = .12f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = .06f),
                        ),
                    ),
                ),
        ) {
            val wide = maxWidth >= 700.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (wide) 36.dp else 20.dp,
                        vertical = 24.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "FITFACE STUDIO",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.app_home_title),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = stringResource(R.string.app_home_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(if (wide) 30.dp else 22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_home_browse),
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = stringResource(R.string.app_home_browse_desc),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Button(onClick = onOpenLibrary) {
                            Text(stringResource(R.string.app_home_browse))
                        }
                    }
                }

                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        HomeActionCard(
                            title = stringResource(R.string.app_home_projects),
                            description = stringResource(R.string.app_home_projects_desc),
                            action = stringResource(R.string.app_home_projects_action),
                            onClick = onOpenProjects,
                            modifier = Modifier.weight(1f),
                        )
                        HomeActionCard(
                            title = stringResource(R.string.app_home_settings),
                            description = stringResource(R.string.app_home_settings_desc),
                            action = stringResource(R.string.app_nav_settings),
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    HomeActionCard(
                        title = stringResource(R.string.app_home_projects),
                        description = stringResource(R.string.app_home_projects_desc),
                        action = stringResource(R.string.app_home_projects_action),
                        onClick = onOpenProjects,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HomeActionCard(
                        title = stringResource(R.string.app_home_settings),
                        description = stringResource(R.string.app_home_settings_desc),
                        action = stringResource(R.string.app_nav_settings),
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    themeMode: String,
    selectedLanguage: String,
    onThemeModeChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onBack) {
                        Text("‹  ${stringResource(R.string.app_nav_home)}")
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_settings_appearance),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.app_settings_theme),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        val themes = listOf(
                            THEME_SYSTEM to R.string.app_settings_system,
                            THEME_LIGHT to R.string.app_settings_light,
                            THEME_DARK to R.string.app_settings_dark,
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            themes.forEach { (value, label) ->
                                FilterChip(
                                    selected = themeMode == value,
                                    onClick = { onThemeModeChange(value) },
                                    label = { Text(stringResource(label)) },
                                )
                            }
                        }
                    }
                }

                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.app_settings_language),
                            style = MaterialTheme.typography.titleLarge,
                        )

                        LanguageChoice(
                            label = stringResource(R.string.app_settings_language_system),
                            selected = selectedLanguage == "system",
                            onClick = { onLanguageChange("system") },
                        )

                        LanguageChoice(
                            label = stringResource(R.string.app_settings_english),
                            selected = selectedLanguage == "en",
                            onClick = { onLanguageChange("en") },
                        )

                        LanguageChoice(
                            label = stringResource(R.string.app_settings_arabic),
                            selected = selectedLanguage == "ar",
                            onClick = { onLanguageChange("ar") },
                        )

                        Text(
                            text = stringResource(R.string.app_settings_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageChoice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = .08f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = .35f)
                },
                RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    description: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassPanel(modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = onClick) {
                Text(action)
            }
        }
    }
}

@Composable
private fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = .82f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        content = { content() },
    )
}
