package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VillageLightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = SoftCreamText,
    primaryContainer = MustardSoft,
    onPrimaryContainer = CharcoalInk,
    secondary = NeemGreen,
    onSecondary = SoftCreamText,
    secondaryContainer = ColorTokens.NeemContainer,
    onSecondaryContainer = CharcoalInk,
    tertiary = PondTeal,
    onTertiary = SoftCreamText,
    background = LimeCream,
    onBackground = CharcoalInk,
    surface = ParchmentCard,
    onSurface = CharcoalInk,
    surfaceVariant = ColorTokens.SurfaceVariantWarm,
    onSurfaceVariant = MudBrown,
    outline = ParchmentBorder,
    error = ErrorCrimson,
    onError = SoftCreamText
)

private val VillageDarkColors = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = CharcoalInk,
    primaryContainer = TerracottaDark,
    onPrimaryContainer = SoftCreamText,
    secondary = NeemGreenLight,
    onSecondary = CharcoalInk,
    tertiary = MustardGold,
    onTertiary = CharcoalInk,
    background = NightIndigo,
    onBackground = SoftCreamText,
    surface = ColorTokens.DarkSurface,
    onSurface = SoftCreamText,
    outline = DarkGlassBorder,
    error = ErrorCrimson,
    onError = SoftCreamText
)

private object ColorTokens {
    val NeemContainer = androidx.compose.ui.graphics.Color(0xFFD5E6CC)
    val SurfaceVariantWarm = androidx.compose.ui.graphics.Color(0xFFEAD9BC)
    val DarkSurface = androidx.compose.ui.graphics.Color(0xFF282018)
}

val VillageShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun MeraGaonTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) VillageDarkColors else VillageLightColors,
        typography = AppTypography,
        shapes = VillageShapes,
        content = content
    )
}
