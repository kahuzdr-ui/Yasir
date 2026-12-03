package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorTokenHighest = androidx.compose.ui.graphics.Color(0xFF282C3A)

private val YasirDarkColorScheme = darkColorScheme(
    primary = BrushedGold,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = ChampagneGold,
    secondary = ChampagneGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedCharcoal,
    onSecondaryContainer = IvoryText,
    tertiary = AntiqueGold,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = DeepOnyx,
    onSurface = IvoryText,
    surfaceVariant = CharcoalSurface,
    onSurfaceVariant = SoftSilverText,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepOnyx,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = ElevatedCharcoal,
    surfaceContainerHighest = ColorTokenHighest,
    outline = SubtleBorder,
    outlineVariant = WarmGoldBorder,
    error = CrimsonError,
    onError = ObsidianBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = CrimsonError
)

val YasirShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YasirEditorTheme(
    isUrdu: Boolean = false,
    content: @Composable () -> Unit
) {
    val typography = androidx.compose.runtime.remember(isUrdu) {
        yasirTypography(isUrdu = isUrdu)
    }
    MaterialTheme(
        colorScheme = YasirDarkColorScheme,
        typography = typography,
        shapes = YasirShapes,
        content = content
    )
}
