package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Core Futuristic Neon Accents
val CyanGlow = Color(0xFF38BDF8)
val SkySoft = Color(0xFFE0F2FE)
val SkyBorder = Color(0xFF7DD3FC)
val VioletGlow = Color(0xFFA78BFA)
val VioletDeep = Color(0xFF7C3AED)
val EmeraldGlow = Color(0xFF34D399)
val EmeraldSoft = Color(0xFFA7F3D0)
val RoseGlow = Color(0xFFFB7185)
val RoseSoft = Color(0xFFFECDD3)
val AmberGlow = Color(0xFFFBBF24)

// Text Colors
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFFCBD5E1)
val TextMuted = Color(0xFF94A3B8)
val TextDim = Color(0xFF64748B)

// Theme Backgrounds
val AuroraBase = Color(0xFF040814)
val AuroraMid = Color(0xFF071225)
val AuroraEnd = Color(0xFF040D1C)

val CrystalBase = Color(0xFF071426)
val CrystalMid = Color(0xFF0B223F)
val CrystalEnd = Color(0xFF061529)

val ObsidianBase = Color(0xFF03050A)
val ObsidianMid = Color(0xFF070B14)
val ObsidianEnd = Color(0xFF03060C)

enum class GlassThemeMode(val displayName: String, val key: String) {
  AURORA("Aurora Glass", "aurora"),
  CRYSTAL("Crystal Clear", "crystal"),
  OBSIDIAN("Obsidian Glass", "obsidian");

  companion object {
    fun fromKey(key: String?): GlassThemeMode =
      entries.firstOrNull { it.key == key } ?: AURORA
  }
}

@Immutable
data class GlassTokens(
  val mode: GlassThemeMode,
  val baseBackground: Color,
  val gradientMid: Color,
  val gradientEnd: Color,
  val glassFill: Color,
  val glassFillElevated: Color,
  val glassFillStrong: Color,
  val glassBorder: Color,
  val glassBorderGlow: Color,
  val glassHighlightTop: Color,
  val finishedCardFillStart: Color,
  val finishedCardFillEnd: Color,
  val finishedBorder: Color,
  val orbCyan: Color,
  val orbViolet: Color,
  val orbEmerald: Color,
  val gridLine: Color,
)

fun glassTokensFor(mode: GlassThemeMode): GlassTokens =
  when (mode) {
    GlassThemeMode.AURORA ->
      GlassTokens(
        mode = mode,
        baseBackground = AuroraBase,
        gradientMid = AuroraMid,
        gradientEnd = AuroraEnd,
        glassFill = Color(0x14FFFFFF),
        glassFillElevated = Color(0x20FFFFFF),
        glassFillStrong = Color(0xB80E172E),
        glassBorder = Color(0x28FFFFFF),
        glassBorderGlow = CyanGlow.copy(alpha = 0.50f),
        glassHighlightTop = Color(0x24FFFFFF),
        finishedCardFillStart = Color(0x2210B981),
        finishedCardFillEnd = Color(0x10FFFFFF),
        finishedBorder = EmeraldGlow.copy(alpha = 0.48f),
        orbCyan = Color(0x520EA5E9),
        orbViolet = Color(0x4A7C3AED),
        orbEmerald = Color(0x3C10B981),
        gridLine = Color(0x1294A3B8),
      )

    GlassThemeMode.CRYSTAL ->
      GlassTokens(
        mode = mode,
        baseBackground = CrystalBase,
        gradientMid = CrystalMid,
        gradientEnd = CrystalEnd,
        glassFill = Color(0x0DFFFFFF),
        glassFillElevated = Color(0x18FFFFFF),
        glassFillStrong = Color(0x880A1A30),
        glassBorder = Color(0x42BAE6FD),
        glassBorderGlow = Color(0x9938BDF8),
        glassHighlightTop = Color(0x33E0F2FE),
        finishedCardFillStart = Color(0x1E10B981),
        finishedCardFillEnd = Color(0x0CBAE6FD),
        finishedBorder = EmeraldGlow.copy(alpha = 0.56f),
        orbCyan = Color(0x6638BDF8),
        orbViolet = Color(0x448B5CF6),
        orbEmerald = Color(0x4234D399),
        gridLine = Color(0x1A7DD3FC),
      )

    GlassThemeMode.OBSIDIAN ->
      GlassTokens(
        mode = mode,
        baseBackground = ObsidianBase,
        gradientMid = ObsidianMid,
        gradientEnd = ObsidianEnd,
        glassFill = Color(0xB80F172A),
        glassFillElevated = Color(0xCC1E293B),
        glassFillStrong = Color(0xE8090D18),
        glassBorder = Color(0x20FFFFFF),
        glassBorderGlow = VioletGlow.copy(alpha = 0.48f),
        glassHighlightTop = Color(0x14FFFFFF),
        finishedCardFillStart = Color(0x30064E3B),
        finishedCardFillEnd = Color(0xC00F172A),
        finishedBorder = EmeraldGlow.copy(alpha = 0.42f),
        orbCyan = Color(0x2B0284C7),
        orbViolet = Color(0x2E6D28D9),
        orbEmerald = Color(0x22059669),
        gridLine = Color(0x0B94A3B8),
      )
  }
