package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
      primary = PrimaryIndigo,
      secondary = SecondaryPink,
      tertiary = AccentEmerald,
      background = BackgroundDark,
      surface = SurfaceDark,
      surfaceVariant = SurfaceVariant,
      onPrimary = Color.White,
      onSecondary = Color.White,
      onBackground = TextPrimary,
      onSurface = TextPrimary,
      onSurfaceVariant = TextSecondary
  )

private val HighContrastColorScheme =
  darkColorScheme(
      primary = Color(0xFF93C5FD),
      secondary = Color(0xFFF9A8D4),
      tertiary = Color(0xFF6EE7B7),
      background = Color(0xFF000000),
      surface = Color(0xFF121212),
      surfaceVariant = Color(0xFF262626),
      onPrimary = Color.Black,
      onSecondary = Color.Black,
      onBackground = Color.White,
      onSurface = Color.White,
      onSurfaceVariant = Color(0xFFE2E8F0)
  )

@Composable
fun CineSparkTheme(
  darkTheme: Boolean = true, // Force gorgeous dark mode by default for professional AI Studio
  dynamicColor: Boolean = false,
  highContrast: Boolean = false,
  content: @Composable () -> Unit,
) {
  val scheme = if (highContrast) HighContrastColorScheme else DarkColorScheme
  MaterialTheme(colorScheme = scheme, typography = Typography, content = content)
}

// Alias for template compatibility
@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  highContrast: Boolean = false,
  content: @Composable () -> Unit,
) {
  CineSparkTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, highContrast = highContrast, content = content)
}
