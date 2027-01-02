package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Functional Status Colors
val ChargeDCColor = Color(0xFF0284C7)
val ChargeACColor = Color(0xFF059669)
val ChargeACColorDark = Color(0xFF10B981)
val CostOrange = Color(0xFFD97706)
val CostOrangeDark = Color(0xFFF59E0B)
val RangeCyan = Color(0xFF0284C7)
val WarningRed = Color(0xFFDC2626)
val WarningRedDark = Color(0xFFF87171)
val SuccessGreen = Color(0xFF059669)
val SuccessGreenDark = Color(0xFF34D399)

// v3.0 Precision EV Cockpit Semantic Colors
val ElectricCyan = Color(0xFF0284C7)
val ElectricCyanDark = Color(0xFF38BDF8)
val EnergyEmerald = Color(0xFF059669)
val EnergyEmeraldDark = Color(0xFF10B981)
val ThermalAmber = Color(0xFFD97706)
val ThermalAmberDark = Color(0xFFF59E0B)

// Obsidian Dark & Daylight Ceramic Surface Tokens
val ObsidianBg = Color(0xFF090E1A)
val ObsidianSurfaceLow = Color(0xFF111827)
val ObsidianSurface = Color(0xFF162033)
val ObsidianSurfaceHigh = Color(0xFF1E293B)
val ObsidianSurfaceHighest = Color(0xFF273449)

val CeramicBg = Color(0xFFF4F7FA)
val CeramicSurfaceLow = Color(0xFFFFFFFF)
val CeramicSurface = Color(0xFFF8FAFC)
val CeramicSurfaceHigh = Color(0xFFF1F5F9)
val CeramicSurfaceHighest = Color(0xFFE2E8F0)

// Accent Seed Preview Colors (also used in Theme swatches)
val GeometricTeal = Color(0xFF006A6A)
val ElectricBlue = Color(0xFF0284C7)
val EcoMint = Color(0xFF059669)
val AmberSunset = Color(0xFF944B00)
val NeonViolet = Color(0xFF6B4FA2)
val GraphiteDark = Color(0xFF40484C)

data class M3TonalPalette(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val surface: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color
)

// 1. Geometric Teal
val TealLightPalette = M3TonalPalette(
    primary = Color(0xFF006A6A), onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1), onPrimaryContainer = Color(0xFF002020),
    secondary = Color(0xFF4A6363), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2F1), onSecondaryContainer = Color(0xFF051F1F),
    tertiary = ElectricCyan, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE), onTertiaryContainer = Color(0xFF041C35),
    surface = CeramicBg, surfaceContainerLowest = CeramicSurfaceLow,
    surfaceContainerLow = CeramicSurfaceLow, surfaceContainer = CeramicSurface,
    surfaceContainerHigh = CeramicSurfaceHigh, surfaceContainerHighest = CeramicSurfaceHighest,
    onSurface = Color(0xFF0F172A), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = CeramicSurfaceHighest
)

val TealDarkPalette = M3TonalPalette(
    primary = Color(0xFF2DD4BF), onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59), onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF99F6E4), onSecondary = Color(0xFF134E4A),
    secondaryContainer = Color(0xFF1E293B), onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = ElectricCyanDark, onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E), onTertiaryContainer = Color(0xFFE0F2FE),
    surface = ObsidianBg, surfaceContainerLowest = Color(0xFF060A12),
    surfaceContainerLow = ObsidianSurfaceLow, surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh, surfaceContainerHighest = ObsidianSurfaceHighest,
    onSurface = Color(0xFFF8FAFC), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569), outlineVariant = Color(0xFF243047)
)

// 2. Tech Blue
val BlueLightPalette = M3TonalPalette(
    primary = ElectricCyan, onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE), onPrimaryContainer = Color(0xFF082F49),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E8F0), onSecondaryContainer = Color(0xFF0F172A),
    tertiary = EnergyEmerald, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5), onTertiaryContainer = Color(0xFF064E3B),
    surface = CeramicBg, surfaceContainerLowest = CeramicSurfaceLow,
    surfaceContainerLow = CeramicSurfaceLow, surfaceContainer = CeramicSurface,
    surfaceContainerHigh = CeramicSurfaceHigh, surfaceContainerHighest = CeramicSurfaceHighest,
    onSurface = Color(0xFF0F172A), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = CeramicSurfaceHighest
)

val BlueDarkPalette = M3TonalPalette(
    primary = ElectricCyanDark, onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF0C4A6E), onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF94A3B8), onSecondary = Color(0xFF1E293B),
    secondaryContainer = Color(0xFF1E293B), onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = EnergyEmeraldDark, onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF065F46), onTertiaryContainer = Color(0xFFD1FAE5),
    surface = ObsidianBg, surfaceContainerLowest = Color(0xFF060A12),
    surfaceContainerLow = ObsidianSurfaceLow, surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh, surfaceContainerHighest = ObsidianSurfaceHighest,
    onSurface = Color(0xFFF8FAFC), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569), outlineVariant = Color(0xFF243047)
)

// 3. Eco Mint (Energy Emerald — v3.0 Obsidian Cockpit Signature)
val MintLightPalette = M3TonalPalette(
    primary = EnergyEmerald, onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5), onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF0F766E), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1), onSecondaryContainer = Color(0xFF042F2E),
    tertiary = ElectricCyan, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE), onTertiaryContainer = Color(0xFF082F49),
    surface = CeramicBg, surfaceContainerLowest = CeramicSurfaceLow,
    surfaceContainerLow = CeramicSurfaceLow, surfaceContainer = CeramicSurface,
    surfaceContainerHigh = CeramicSurfaceHigh, surfaceContainerHighest = CeramicSurfaceHighest,
    onSurface = Color(0xFF0F172A), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = CeramicSurfaceHighest
)

val MintDarkPalette = M3TonalPalette(
    primary = EnergyEmeraldDark, onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF064E3B), onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF6EE7B7), onSecondary = Color(0xFF064E3B),
    secondaryContainer = Color(0xFF1E293B), onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = ElectricCyanDark, onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E), onTertiaryContainer = Color(0xFFE0F2FE),
    surface = ObsidianBg, surfaceContainerLowest = Color(0xFF060A12),
    surfaceContainerLow = ObsidianSurfaceLow, surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh, surfaceContainerHighest = ObsidianSurfaceHighest,
    onSurface = Color(0xFFF8FAFC), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569), outlineVariant = Color(0xFF243047)
)

// 4. Amber Sunset
val AmberLightPalette = M3TonalPalette(
    primary = Color(0xFFB45309), onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7), onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFF78350F), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFDE68A), onSecondaryContainer = Color(0xFF451A03),
    tertiary = ElectricCyan, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE), onTertiaryContainer = Color(0xFF082F49),
    surface = CeramicBg, surfaceContainerLowest = CeramicSurfaceLow,
    surfaceContainerLow = CeramicSurfaceLow, surfaceContainer = CeramicSurface,
    surfaceContainerHigh = CeramicSurfaceHigh, surfaceContainerHighest = CeramicSurfaceHighest,
    onSurface = Color(0xFF0F172A), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = CeramicSurfaceHighest
)

val AmberDarkPalette = M3TonalPalette(
    primary = ThermalAmberDark, onPrimary = Color(0xFF451A03),
    primaryContainer = Color(0xFF78350F), onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = Color(0xFFFCD34D), onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF1E293B), onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = ElectricCyanDark, onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E), onTertiaryContainer = Color(0xFFE0F2FE),
    surface = ObsidianBg, surfaceContainerLowest = Color(0xFF060A12),
    surfaceContainerLow = ObsidianSurfaceLow, surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh, surfaceContainerHighest = ObsidianSurfaceHighest,
    onSurface = Color(0xFFF8FAFC), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569), outlineVariant = Color(0xFF243047)
)

// 5. Neon Violet
val VioletLightPalette = M3TonalPalette(
    primary = Color(0xFF6D28D9), onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE), onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF5B21B6), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDD6FE), onSecondaryContainer = Color(0xFF2E1065),
    tertiary = ElectricCyan, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE), onTertiaryContainer = Color(0xFF082F49),
    surface = CeramicBg, surfaceContainerLowest = CeramicSurfaceLow,
    surfaceContainerLow = CeramicSurfaceLow, surfaceContainer = CeramicSurface,
    surfaceContainerHigh = CeramicSurfaceHigh, surfaceContainerHighest = CeramicSurfaceHighest,
    onSurface = Color(0xFF0F172A), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = CeramicSurfaceHighest
)

val VioletDarkPalette = M3TonalPalette(
    primary = Color(0xFFA78BFA), onPrimary = Color(0xFF2E1065),
    primaryContainer = Color(0xFF4C1D95), onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFFC4B5FD), onSecondary = Color(0xFF2E1065),
    secondaryContainer = Color(0xFF1E293B), onSecondaryContainer = Color(0xFFEDE9FE),
    tertiary = ElectricCyanDark, onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E), onTertiaryContainer = Color(0xFFE0F2FE),
    surface = ObsidianBg, surfaceContainerLowest = Color(0xFF060A12),
    surfaceContainerLow = ObsidianSurfaceLow, surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh, surfaceContainerHighest = ObsidianSurfaceHighest,
    onSurface = Color(0xFFF8FAFC), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569), outlineVariant = Color(0xFF243047)
)

// 6. Graphite Dark
val GraphiteLightPalette = M3TonalPalette(
    primary = Color(0xFF334155), onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0), onPrimaryContainer = Color(0xFF0F172A),
    secondary = Color(0xFF475569), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F5F9), onSecondaryContainer = Color(0xFF0F172A),
    tertiary = ElectricCyan, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE), onTertiaryContainer = Color(0xFF082F49),
    surface = CeramicBg, surfaceContainerLowest = CeramicSurfaceLow,
    surfaceContainerLow = CeramicSurfaceLow, surfaceContainer = CeramicSurface,
    surfaceContainerHigh = CeramicSurfaceHigh, surfaceContainerHighest = CeramicSurfaceHighest,
    onSurface = Color(0xFF0F172A), onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8), outlineVariant = CeramicSurfaceHighest
)

val GraphiteDarkPalette = M3TonalPalette(
    primary = Color(0xFFCBD5E1), onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF334155), onPrimaryContainer = Color(0xFFF8FAFC),
    secondary = Color(0xFF94A3B8), onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B), onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = ElectricCyanDark, onTertiary = Color(0xFF082F49),
    tertiaryContainer = Color(0xFF0C4A6E), onTertiaryContainer = Color(0xFFE0F2FE),
    surface = ObsidianBg, surfaceContainerLowest = Color(0xFF060A12),
    surfaceContainerLow = ObsidianSurfaceLow, surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh, surfaceContainerHighest = ObsidianSurfaceHighest,
    onSurface = Color(0xFFF8FAFC), onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569), outlineVariant = Color(0xFF243047)
)
