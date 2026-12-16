package ai.antigem.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.antigem.data.preferences.AntiagyStudio
import ai.antigem.i18n.L
import ai.antigem.ui.components.mergedIntoRow
import ai.antigem.ui.components.toggleRowSemantics
import ai.antigem.ui.settings.search.SearchableSetting

/**
 * Settings → Antiagy Studio.
 *
 * The appearance settings Antiagy adds on top of the theme system: AMOLED black, a custom accent colour, how
 * translucent surfaces are, and motion. Every one of them is applied by [ai.antigem.theme.ThemeManager] (or, for
 * motion, exposed as [AntiagyStudio.motionDurationScale]) rather than repainted here, so they affect the whole app.
 *
 * The last two rows open the pages that already hold the rest of the look (Themes, Terminal) instead of duplicating
 * those controls, so there is one place to change each thing.
 */
@Composable
internal fun AntiagyStudioScreen(
    themeMode: String,
    onSetThemeMode: (String) -> Unit,
    cardBg: Color,
    cardBorder: BorderStroke,
    onOpenAppearance: () -> Unit,
    onOpenTerminal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------------------------------------------------------------- light / dark / system
        StudioCard(cardBg, cardBorder) {
            SearchableSetting(
                SettingsSection.STUDIO, L.settings.dialog.colorTheme,
                hint = L.settings.dialog.appearanceSubtitle,
                keywords = "light dark system auto theme mode"
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = L.settings.dialog.colorTheme,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        studioThemeModes().forEach { (mode, label) ->
                            val selected = themeMode.equals(mode, ignoreCase = true)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetThemeMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else cardBg,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---------------------------------------------------------------- AMOLED
        StudioCard(cardBg, cardBorder) {
            SearchableSetting(
                SettingsSection.STUDIO, L.settings.studio.amoled,
                hint = L.settings.studio.amoledDesc,
                keywords = "amoled black oled dark battery pure black"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleRowSemantics(AntiagyStudio.amoled, onCheckedChange = { AntiagyStudio.updateAmoled(it) }),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = L.settings.studio.amoled,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = L.settings.studio.amoledDesc,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Switch(
                        checked = AntiagyStudio.amoled,
                        modifier = Modifier.mergedIntoRow(),
                        onCheckedChange = { AntiagyStudio.updateAmoled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // ---------------------------------------------------------------- accent colour
        StudioCard(cardBg, cardBorder) {
            SearchableSetting(
                SettingsSection.STUDIO, L.settings.studio.accent,
                hint = L.settings.studio.accentDesc,
                keywords = "accent color colour theme tint primary"
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = L.settings.studio.accent,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = L.settings.studio.accentDesc,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ACCENT_SWATCHES.forEach { swatch ->
                            Swatch(
                                argb = swatch,
                                selected = AntiagyStudio.accent == swatch,
                                onClick = { AntiagyStudio.updateAccent(swatch) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    // back to the theme's own accent
                    Text(
                        text = L.settings.studio.accentTheme,
                        fontSize = 12.sp,
                        fontWeight = if (AntiagyStudio.accent == AntiagyStudio.ACCENT_THEME) FontWeight.SemiBold
                        else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { AntiagyStudio.updateAccent(AntiagyStudio.ACCENT_THEME) }
                            .padding(vertical = 6.dp)
                    )
                }
            }
        }

        // ---------------------------------------------------------------- glass
        StudioCard(cardBg, cardBorder) {
            SearchableSetting(
                SettingsSection.STUDIO, L.settings.studio.glass,
                hint = L.settings.studio.glassDesc,
                keywords = "glass translucent opacity transparency blur surface card"
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = L.settings.studio.glass,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = L.settings.studio.glassDesc,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = AntiagyStudio.glass,
                        onValueChange = { AntiagyStudio.updateGlass(it) },
                        valueRange = 0f..1f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = L.settings.studio.clear,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            text = L.settings.studio.solid,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // ---------------------------------------------------------------- motion
        StudioCard(cardBg, cardBorder) {
            SearchableSetting(
                SettingsSection.STUDIO, L.settings.studio.reducedMotion,
                hint = L.settings.studio.reducedMotionDesc,
                keywords = "reduced motion animation disable accessibility"
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleRowSemantics(AntiagyStudio.reducedMotion, onCheckedChange = { AntiagyStudio.updateReducedMotion(it) }),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = L.settings.studio.reducedMotion,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = L.settings.studio.reducedMotionDesc,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Switch(
                        checked = AntiagyStudio.reducedMotion,
                        modifier = Modifier.mergedIntoRow(),
                        onCheckedChange = { AntiagyStudio.updateReducedMotion(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            if (!AntiagyStudio.reducedMotion) {
                Spacer(modifier = Modifier.height(16.dp))
                SearchableSetting(
                    SettingsSection.STUDIO, L.settings.studio.animationSpeed,
                    hint = L.settings.studio.animationSpeedDesc,
                    keywords = "animation speed slow fast motion"
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = L.settings.studio.animationSpeed,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = L.settings.studio.animationSpeedDesc,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = AntiagyStudio.animationSpeed,
                            onValueChange = { AntiagyStudio.updateAnimationSpeed(it) },
                            valueRange = 0.5f..1.5f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = L.settings.studio.fast,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Text(
                                text = L.settings.studio.slow,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        // ---------------------------------------------------------------- the rest of the look
        StudioCard(cardBg, cardBorder) {
            StudioLink(
                title = L.settings.studio.moreAppearance,
                description = L.settings.studio.moreAppearanceDesc,
                cardBg = cardBg,
                cardBorder = cardBorder,
                onClick = onOpenAppearance
            )
            Spacer(modifier = Modifier.height(12.dp))
            StudioLink(
                title = L.settings.studio.terminalLook,
                description = L.settings.studio.terminalLookDesc,
                cardBg = cardBg,
                cardBorder = cardBorder,
                onClick = onOpenTerminal
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * The three theme modes the theme system already supports (Settings → Themes uses the same strings and setter), so
 * this page drives the same state instead of a second one.
 */
// A function, not a top-level val: reading the texts at class-load time would freeze whichever language was active
// then. Composable callers get the current language.
private fun studioThemeModes(): List<Pair<String, String>> = listOf(
    "SYSTEM" to L.settings.dialog.autoSystem,
    "LIGHT" to L.settings.dialog.light,
    "DARK" to L.settings.dialog.dark
)

/** Accent choices. Antiagy's own mint first, then a spread that stays readable on the graphite theme. */
private val ACCENT_SWATCHES: List<Long> = listOf(
    0xFFA5C8B8L, // Antiagy mint
    0xFF82A7A0L, // secondary mint
    0xFF7FB3E8L, // blue
    0xFFB49BE0L, // violet
    0xFFE89AA8L, // rose
    0xFFE8B87FL, // amber
    0xFF9ED18AL, // green
    0xFFCFCFD6L  // graphite
)

@Composable
private fun StudioCard(
    cardBg: Color,
    cardBorder: BorderStroke,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = cardBg,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) { content() }
    }
}

@Composable
private fun Swatch(argb: Long, selected: Boolean, onClick: () -> Unit) {
    val colour = Color(argb.toInt())
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(colour, CircleShape)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}

@Composable
private fun StudioLink(
    title: String,
    description: String,
    cardBg: Color,
    cardBorder: BorderStroke,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = cardBg,
        border = cardBorder,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "›",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
        }
    }
}
