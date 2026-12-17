package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CraftMintDark,
    onPrimary = CraftMintOnDark,
    primaryContainer = CraftMintContainerDark,
    onPrimaryContainer = CraftMintOnContainerDark,
    secondary = CoralDark,
    onSecondary = CoralOnDark,
    secondaryContainer = CoralContainerDark,
    onSecondaryContainer = CoralOnContainerDark,
    tertiary = BrassDark,
    onTertiary = BrassOnDark,
    tertiaryContainer = BrassContainerDark,
    onTertiaryContainer = BrassOnContainerDark,
    background = WorkshopDarkBg,
    onBackground = InkLight,
    surface = WorkshopDarkSurface,
    onSurface = InkLight,
    surfaceVariant = WorkshopDarkCard,
    onSurfaceVariant = InkLightMuted,
    outline = WorkshopOutline,
    outlineVariant = WorkshopOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = CraftEmerald,
    onPrimary = CraftEmeraldOn,
    primaryContainer = CraftEmeraldContainer,
    onPrimaryContainer = CraftEmeraldOnContainer,
    secondary = TerracottaCoral,
    onSecondary = TerracottaOn,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = BrassAmber,
    onTertiary = BrassOn,
    tertiaryContainer = BrassContainer,
    onTertiaryContainer = BrassOnContainer,
    background = StudioCream,
    onBackground = InkCharcoal,
    surface = StudioPaper,
    onSurface = InkCharcoal,
    surfaceVariant = StudioWarmTint,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = StudioWarmTint,
    surfaceContainer = StudioCardElevated,
    outline = StudioOutline,
    outlineVariant = StudioOutlineVariant
)

val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CutCraftStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = StudioShapes,
        content = content
    )
}
