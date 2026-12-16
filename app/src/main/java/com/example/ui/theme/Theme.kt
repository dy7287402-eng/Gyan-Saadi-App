package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalIndigo,
    onPrimary = OnRoyalIndigo,
    primaryContainer = RoyalIndigoContainer,
    onPrimaryContainer = OnRoyalIndigoContainer,
    secondary = WarmSaffron,
    onSecondary = OnWarmSaffron,
    secondaryContainer = WarmSaffronContainer,
    onSecondaryContainer = OnWarmSaffronContainer,
    tertiary = LabEmerald,
    onTertiary = OnLabEmerald,
    tertiaryContainer = LabEmeraldContainer,
    onTertiaryContainer = OnLabEmeraldContainer,
    background = WarmParchment,
    onBackground = InkSlate,
    surface = PureIvory,
    onSurface = InkSlate,
    surfaceVariant = WarmSandSurface,
    onSurfaceVariant = MutedSlate,
    outline = ParchmentOutline,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousIndigo,
    onPrimary = OnLuminousIndigo,
    primaryContainer = DarkIndigoContainer,
    onPrimaryContainer = OnDarkIndigoContainer,
    secondary = AmberSaffron,
    onSecondary = OnAmberSaffron,
    secondaryContainer = DarkSaffronContainer,
    onSecondaryContainer = OnDarkSaffronContainer,
    tertiary = MintEmerald,
    onTertiary = OnMintEmerald,
    tertiaryContainer = DarkEmeraldContainer,
    onTertiaryContainer = OnDarkEmeraldContainer,
    background = DeepAcademicNavy,
    onBackground = OffWhiteText,
    surface = SlateCardSurface,
    onSurface = OffWhiteText,
    surfaceVariant = ElevatedSlateSurface,
    onSurfaceVariant = SoftSlateText,
    outline = NavyOutline,
    error = LightRedError,
    onError = DeepAcademicNavy,
    errorContainer = DarkRedContainer,
    onErrorContainer = OnDarkRedContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GyanSaathiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
