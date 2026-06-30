package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val NaturalDarkColorScheme =
  darkColorScheme(
    primary = NaturalPrimaryDark,
    secondary = NaturalSecondaryDark,
    tertiary = NaturalTertiaryDark,
    background = NaturalBgDark,
    surface = NaturalSurfaceDark,
    surfaceVariant = NaturalSurfaceVariantDark,
    onPrimary = NaturalBgDark,
    onSecondary = NaturalBgDark,
    onTertiary = NaturalBgDark,
    onBackground = NaturalTextLight,
    onSurface = NaturalTextLight,
    onSurfaceVariant = NaturalTextMutedLight,
    outline = NaturalOutlineDark
  )

private val NaturalLightColorScheme =
  lightColorScheme(
    primary = NaturalPrimaryLight,
    secondary = NaturalSecondaryLight,
    tertiary = NaturalTertiaryLight,
    background = NaturalBgLight,
    surface = NaturalSurfaceLight,
    surfaceVariant = NaturalSurfaceVariantLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = NaturalTextDark,
    onSurface = NaturalTextDark,
    onSurfaceVariant = NaturalTextMuted,
    outline = NaturalOutlineLight
  )

private val VibrantDarkColorScheme =
  darkColorScheme(
    primary = VibrantPrimaryDark,
    secondary = VibrantSecondaryDark,
    tertiary = VibrantTertiaryDark,
    background = VibrantBgDark,
    surface = VibrantSurfaceDark,
    surfaceVariant = VibrantSurfaceVariantDark,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = VibrantTextLight,
    onSurface = VibrantTextLight,
    onSurfaceVariant = VibrantTextMutedLight,
    outline = VibrantOutlineDark
  )

private val VibrantLightColorScheme =
  lightColorScheme(
    primary = VibrantPrimaryLight,
    secondary = VibrantSecondaryLight,
    tertiary = VibrantTertiaryLight,
    background = VibrantBgLight,
    surface = VibrantSurfaceLight,
    surfaceVariant = VibrantSurfaceVariantLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = VibrantTextDark,
    onSurface = VibrantTextDark,
    onSurfaceVariant = VibrantTextMuted,
    outline = VibrantOutlineLight
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  themeStyle: String = "natural", // "natural" or "vibrant"
  // Force our custom brand colors so they match the professional bank theme consistently
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> {
        if (themeStyle == "vibrant") VibrantDarkColorScheme else NaturalDarkColorScheme
      }
      else -> {
        if (themeStyle == "vibrant") VibrantLightColorScheme else NaturalLightColorScheme
      }
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
