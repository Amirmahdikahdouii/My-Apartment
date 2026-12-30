package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class UtilitySemanticColors(
    val gasAccent: Color,
    val gasContainer: Color,
    val waterAccent: Color,
    val waterContainer: Color,
    val powerAccent: Color,
    val powerContainer: Color,
    val chargeAccent: Color,
    val chargeContainer: Color,
    val paidAccent: Color,
    val paidContainer: Color,
)

private val LightUtilityColors = UtilitySemanticColors(
    gasAccent = GasAccentLight,
    gasContainer = GasContainerLight,
    waterAccent = WaterAccentLight,
    waterContainer = WaterContainerLight,
    powerAccent = PowerAccentLight,
    powerContainer = PowerContainerLight,
    chargeAccent = ChargeAccentLight,
    chargeContainer = ChargeContainerLight,
    paidAccent = PaidSuccessLight,
    paidContainer = PaidSuccessContainerLight,
)

private val DarkUtilityColors = UtilitySemanticColors(
    gasAccent = GasAccentDark,
    gasContainer = GasContainerDark,
    waterAccent = WaterAccentDark,
    waterContainer = WaterContainerDark,
    powerAccent = PowerAccentDark,
    powerContainer = PowerContainerDark,
    chargeAccent = ChargeAccentDark,
    chargeContainer = ChargeContainerDark,
    paidAccent = PaidSuccessDark,
    paidContainer = PaidSuccessContainerDark,
)

val LocalUtilityColors = staticCompositionLocalOf { LightUtilityColors }

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = OnTealPrimaryDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = OnAmberSecondaryDark,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = OceanTertiaryDark,
    onTertiary = OnOceanTertiaryDark,
    tertiaryContainer = OceanContainerDark,
    onTertiaryContainer = OnOceanContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = OnTealPrimaryLight,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = OnTealContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = OnAmberSecondaryLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = OceanTertiaryLight,
    onTertiary = OnOceanTertiaryLight,
    tertiaryContainer = OceanContainerLight,
    onTertiaryContainer = OnOceanContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BuildingManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val utilityColors = if (darkTheme) DarkUtilityColors else LightUtilityColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalUtilityColors provides utilityColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
