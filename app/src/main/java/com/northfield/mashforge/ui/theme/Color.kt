package com.northfield.mashforge.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Verified >= 4.5:1 WCAG AA Light & Dark Palette for MashForge (Tactile Instrument)
val CopperPrimaryLight = Color(0xFFA34818)
val OnCopperLight = Color(0xFFFFFFFF)
val CopperContainerLight = Color(0xFFF6DFD3)
val OnCopperContainerLight = Color(0xFF471A04)

val HopSecondaryLight = Color(0xFF2A6B5D)
val OnHopLight = Color(0xFFFFFFFF)
val HopContainerLight = Color(0xFFD5EBE5)
val OnHopContainerLight = Color(0xFF0A332B)

val MaltTertiaryLight = Color(0xFF7B5420)
val OnMaltLight = Color(0xFFFFFFFF)

val ParchmentBgLight = Color(0xFFFAF6F0)
val LedgerSurfaceLight = Color(0xFFFAF6F0)
val LedgerContainerLowLight = Color(0xFFF4EDE3)
val LedgerContainerLight = Color(0xFFECE3D6)
val LedgerContainerHighLight = Color(0xFFE3D8C8)
val InkOnSurfaceLight = Color(0xFF1C1612)
val InkMutedLight = Color(0xFF574B42)
val HairlineOutlineLight = Color(0xFF847568)
val HairlineSubtleLight = Color(0xFFD4C8B8)
val ErrorLight = Color(0xFFB3261E)

val CopperPrimaryDark = Color(0xFFEC8E5C)
val OnCopperDark = Color(0xFF240D03)
val CopperContainerDark = Color(0xFFA34818)
val OnCopperContainerDark = Color(0xFFFFFFFF)

val HopSecondaryDark = Color(0xFF5AB8A3)
val OnHopDark = Color(0xFF06211B)
val HopContainerDark = Color(0xFF2A6B5D)
val OnHopContainerDark = Color(0xFFFFFFFF)

val MaltTertiaryDark = Color(0xFFE0B370)
val OnMaltDark = Color(0xFF261704)

val RoastBgDark = Color(0xFF120F0C)
val RoastSurfaceDark = Color(0xFF120F0C)
val RoastContainerLowDark = Color(0xFF1C1712)
val RoastContainerDark = Color(0xFF251E17)
val RoastContainerHighDark = Color(0xFF30271F)
val CreamOnSurfaceDark = Color(0xFFF5EFE6)
val CreamMutedDark = Color(0xFFCBBFB2)
val BrassOutlineDark = Color(0xFF8D7F72)
val BrassSubtleDark = Color(0xFF3B3128)
val ErrorDark = Color(0xFFF2B8B5)

val MashForgeLightColorScheme = lightColorScheme(
    primary = CopperPrimaryLight,
    onPrimary = OnCopperLight,
    primaryContainer = CopperContainerLight,
    onPrimaryContainer = OnCopperContainerLight,
    secondary = HopSecondaryLight,
    onSecondary = OnHopLight,
    secondaryContainer = HopContainerLight,
    onSecondaryContainer = OnHopContainerLight,
    tertiary = MaltTertiaryLight,
    onTertiary = OnMaltLight,
    background = ParchmentBgLight,
    onBackground = InkOnSurfaceLight,
    surface = LedgerSurfaceLight,
    onSurface = InkOnSurfaceLight,
    surfaceVariant = LedgerContainerLight,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = LedgerContainerLowLight,
    surfaceContainer = LedgerContainerLight,
    surfaceContainerHigh = LedgerContainerHighLight,
    outline = HairlineOutlineLight,
    outlineVariant = HairlineSubtleLight,
    error = ErrorLight,
    onError = Color(0xFFFFFFFF),
)

val MashForgeDarkColorScheme = darkColorScheme(
    primary = CopperPrimaryDark,
    onPrimary = OnCopperDark,
    primaryContainer = CopperContainerDark,
    onPrimaryContainer = OnCopperContainerDark,
    secondary = HopSecondaryDark,
    onSecondary = OnHopDark,
    secondaryContainer = HopContainerDark,
    onSecondaryContainer = OnHopContainerDark,
    tertiary = MaltTertiaryDark,
    onTertiary = OnMaltDark,
    background = RoastBgDark,
    onBackground = CreamOnSurfaceDark,
    surface = RoastSurfaceDark,
    onSurface = CreamOnSurfaceDark,
    surfaceVariant = RoastContainerDark,
    onSurfaceVariant = CreamMutedDark,
    surfaceContainerLowest = Color(0xFF0C0A08),
    surfaceContainerLow = RoastContainerLowDark,
    surfaceContainer = RoastContainerDark,
    surfaceContainerHigh = RoastContainerHighDark,
    outline = BrassOutlineDark,
    outlineVariant = BrassSubtleDark,
    error = ErrorDark,
    onError = Color(0xFF601410),
)
