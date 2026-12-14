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
    primary = MintPrimaryDark,
    onPrimary = OnMintPrimaryDark,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = OnMintContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = OnSageSecondaryDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = CoralTertiaryDark,
    onTertiary = OnCoralTertiaryDark,
    tertiaryContainer = CoralContainerDark,
    onTertiaryContainer = OnCoralContainerDark,
    background = DarkBackground,
    onBackground = androidx.compose.ui.graphics.Color(0xFFEAEFEA),
    surface = DarkSurface,
    onSurface = androidx.compose.ui.graphics.Color(0xFFEAEFEA),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFBAC8C0),
    outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = MintPrimaryLight,
    onPrimary = OnMintPrimaryLight,
    primaryContainer = MintContainerLight,
    onPrimaryContainer = OnMintContainerLight,
    secondary = SageSecondaryLight,
    onSecondary = OnSageSecondaryLight,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = OnSageContainerLight,
    tertiary = CoralTertiaryLight,
    onTertiary = OnCoralTertiaryLight,
    tertiaryContainer = CoralContainerLight,
    onTertiaryContainer = OnCoralContainerLight,
    background = LightBackground,
    onBackground = androidx.compose.ui.graphics.Color(0xFF151E19),
    surface = LightSurface,
    onSurface = androidx.compose.ui.graphics.Color(0xFF151E19),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF3E4B44),
    outline = LightOutline
)

private val OceanDarkColorScheme = darkColorScheme(
    primary = OceanPrimaryDark,
    onPrimary = OceanOnPrimaryDark,
    primaryContainer = OceanContainerDark,
    onPrimaryContainer = OceanOnContainerDark,
    secondary = OceanSecondaryDark,
    secondaryContainer = OceanContainerSecDark,
    tertiary = OceanTertiaryDark,
    background = OceanBgDark,
    surface = OceanSurfaceDark
)

private val OceanLightColorScheme = lightColorScheme(
    primary = OceanPrimaryLight,
    primaryContainer = OceanContainerLight,
    onPrimaryContainer = OceanOnContainerLight,
    secondary = OceanSecondaryLight,
    tertiary = OceanTertiaryLight,
    background = OceanBgLight,
    surface = OceanBgLight
)

private val EmeraldDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = EmeraldSecondaryDark,
    tertiary = EmeraldTertiaryDark,
    background = EmeraldBgDark,
    surface = EmeraldSurfaceDark
)

private val EmeraldLightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    background = EmeraldBgLight,
    surface = EmeraldBgLight
)

private val SunsetDarkColorScheme = darkColorScheme(
    primary = SunsetPrimaryDark,
    onPrimary = SunsetOnPrimaryDark,
    primaryContainer = SunsetContainerDark,
    onPrimaryContainer = SunsetOnContainerDark,
    secondary = SunsetSecondaryDark,
    tertiary = SunsetTertiaryDark,
    background = SunsetBgDark,
    surface = SunsetSurfaceDark
)

private val SunsetLightColorScheme = lightColorScheme(
    primary = SunsetPrimaryLight,
    primaryContainer = SunsetContainerLight,
    onPrimaryContainer = SunsetOnContainerLight,
    background = SunsetBgLight,
    surface = SunsetBgLight
)

private val VioletDarkColorScheme = darkColorScheme(
    primary = VioletPrimaryDark,
    onPrimary = VioletOnPrimaryDark,
    primaryContainer = VioletContainerDark,
    onPrimaryContainer = VioletOnContainerDark,
    secondary = VioletSecondaryDark,
    tertiary = VioletTertiaryDark,
    background = VioletBgDark,
    surface = VioletSurfaceDark
)

private val VioletLightColorScheme = lightColorScheme(
    primary = VioletPrimaryLight,
    primaryContainer = VioletContainerLight,
    onPrimaryContainer = VioletOnContainerLight,
    background = VioletBgLight,
    surface = VioletBgLight
)

val VolnaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun VolnaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    accentPreset: String = "dynamic",
    content: @Composable () -> Unit
) {
    val colorScheme = when (accentPreset) {
        "ocean" -> if (darkTheme) OceanDarkColorScheme else OceanLightColorScheme
        "emerald" -> if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
        "sunset" -> if (darkTheme) SunsetDarkColorScheme else SunsetLightColorScheme
        "violet" -> if (darkTheme) VioletDarkColorScheme else VioletLightColorScheme
        else -> when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = VolnaShapes,
        content = content
    )
}

