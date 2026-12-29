package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalGlassTokens = staticCompositionLocalOf { glassTokensFor(GlassThemeMode.AURORA) }

val LexiconShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LexiconOsTheme(
  glassThemeMode: GlassThemeMode = GlassThemeMode.AURORA,
  content: @Composable () -> Unit,
) {
  val tokens = glassTokensFor(glassThemeMode)
  val colorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = AuroraBase,
    primaryContainer = CyanGlow.copy(alpha = 0.20f),
    onPrimaryContainer = SkySoft,
    secondary = VioletGlow,
    onSecondary = AuroraBase,
    secondaryContainer = VioletGlow.copy(alpha = 0.20f),
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldGlow,
    onTertiary = AuroraBase,
    tertiaryContainer = EmeraldGlow.copy(alpha = 0.18f),
    onTertiaryContainer = EmeraldSoft,
    background = tokens.baseBackground,
    onBackground = TextPrimary,
    surface = tokens.glassFillStrong,
    onSurface = TextPrimary,
    surfaceVariant = tokens.glassFill,
    onSurfaceVariant = TextMuted,
    outline = tokens.glassBorder,
    outlineVariant = tokens.glassBorderGlow,
    error = RoseGlow,
    onError = AuroraBase,
    errorContainer = RoseGlow.copy(alpha = 0.20f),
    onErrorContainer = RoseSoft,
  )

  CompositionLocalProvider(LocalGlassTokens provides tokens) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = LexiconTypography,
      shapes = LexiconShapes,
      content = content,
    )
  }
}

object LexiconTheme {
  val glass: GlassTokens
    @Composable get() = LocalGlassTokens.current
}
