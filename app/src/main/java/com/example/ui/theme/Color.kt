package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Functional Status Colors
val ChargeDCColor = Color(0xFF00629E)
val ChargeACColor = Color(0xFF006D3B)
val ChargeACColorDark = Color(0xFF4ADE80)
val CostOrange = Color(0xFFD97706)
val CostOrangeDark = Color(0xFFFBBF24)
val RangeCyan = Color(0xFF0284C7)
val WarningRed = Color(0xFFDC2626)
val WarningRedDark = Color(0xFFF87171)
val SuccessGreen = Color(0xFF059669)
val SuccessGreenDark = Color(0xFF34D399)

// Accent Seed Preview Colors (also used in Theme swatches)
val GeometricTeal = Color(0xFF006A6A)
val ElectricBlue = Color(0xFF00629E)
val EcoMint = Color(0xFF006D3B)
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
    primaryContainer = Color(0xFF9CF1F0), onPrimaryContainer = Color(0xFF002020),
    secondary = Color(0xFF4A6363), onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E7), onSecondaryContainer = Color(0xFF051F1F),
    tertiary = Color(0xFF4B607C), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD3E4FF), onTertiaryContainer = Color(0xFF041C35),
    surface = Color(0xFFF4FBFA), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEEF5F4), surfaceContainer = Color(0xFFE8EFEE),
    surfaceContainerHigh = Color(0xFFE2E9E8), surfaceContainerHighest = Color(0xFFDCE4E3),
    onSurface = Color(0xFF161D1D), onSurfaceVariant = Color(0xFF3F4948),
    outline = Color(0xFF6F7979), outlineVariant = Color(0xFFBEC9C8)
)

val TealDarkPalette = M3TonalPalette(
    primary = Color(0xFF80D5D4), onPrimary = Color(0xFF003737),
    primaryContainer = Color(0xFF004F4F), onPrimaryContainer = Color(0xFF9CF1F0),
    secondary = Color(0xFFB0CCCB), onSecondary = Color(0xFF1B3534),
    secondaryContainer = Color(0xFF324B4B), onSecondaryContainer = Color(0xFFCCE8E7),
    tertiary = Color(0xFFB3C8E8), onTertiary = Color(0xFF1C314B),
    tertiaryContainer = Color(0xFF334863), onTertiaryContainer = Color(0xFFD3E4FF),
    surface = Color(0xFF0E1514), surfaceContainerLowest = Color(0xFF090F0F),
    surfaceContainerLow = Color(0xFF161D1C), surfaceContainer = Color(0xFF1A2120),
    surfaceContainerHigh = Color(0xFF252B2A), surfaceContainerHighest = Color(0xFF2F3635),
    onSurface = Color(0xFFDDE4E3), onSurfaceVariant = Color(0xFFBEC9C8),
    outline = Color(0xFF899392), outlineVariant = Color(0xFF3F4948)
)

// 2. Tech Blue
val BlueLightPalette = M3TonalPalette(
    primary = Color(0xFF00629E), onPrimary = Color.White,
    primaryContainer = Color(0xFFCFE5FF), onPrimaryContainer = Color(0xFF001D34),
    secondary = Color(0xFF526070), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5E4F7), onSecondaryContainer = Color(0xFF0E1D2A),
    tertiary = Color(0xFF695779), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0DBFF), onTertiaryContainer = Color(0xFF231533),
    surface = Color(0xFFF6FAFE), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEFF4FA), surfaceContainer = Color(0xFFE9EEF4),
    surfaceContainerHigh = Color(0xFFE3E9EF), surfaceContainerHighest = Color(0xFFDDE3EA),
    onSurface = Color(0xFF181C20), onSurfaceVariant = Color(0xFF42474E),
    outline = Color(0xFF72777F), outlineVariant = Color(0xFFC2C7CF)
)

val BlueDarkPalette = M3TonalPalette(
    primary = Color(0xFF9ACBFF), onPrimary = Color(0xFF003255),
    primaryContainer = Color(0xFF004978), onPrimaryContainer = Color(0xFFCFE5FF),
    secondary = Color(0xFFB9C8DA), onSecondary = Color(0xFF243240),
    secondaryContainer = Color(0xFF3A4857), onSecondaryContainer = Color(0xFFD5E4F7),
    tertiary = Color(0xFFD4BEE6), onTertiary = Color(0xFF392A49),
    tertiaryContainer = Color(0xFF504060), onTertiaryContainer = Color(0xFFF0DBFF),
    surface = Color(0xFF0F1419), surfaceContainerLowest = Color(0xFF0A0F14),
    surfaceContainerLow = Color(0xFF171C21), surfaceContainer = Color(0xFF1B2025),
    surfaceContainerHigh = Color(0xFF262B30), surfaceContainerHighest = Color(0xFF31363B),
    onSurface = Color(0xFFDFE3E8), onSurfaceVariant = Color(0xFFC2C7CF),
    outline = Color(0xFF8C9199), outlineVariant = Color(0xFF42474E)
)

// 3. Eco Mint
val MintLightPalette = M3TonalPalette(
    primary = Color(0xFF006D3B), onPrimary = Color.White,
    primaryContainer = Color(0xFF99F6B8), onPrimaryContainer = Color(0xFF00210E),
    secondary = Color(0xFF4F6353), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E8D5), onSecondaryContainer = Color(0xFF0C1F12),
    tertiary = Color(0xFF3A6470), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBFE9F7), onTertiaryContainer = Color(0xFF001F27),
    surface = Color(0xFFF5FBF5), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFEFF5EF), surfaceContainer = Color(0xFFE9EFE9),
    surfaceContainerHigh = Color(0xFFE3EAE3), surfaceContainerHighest = Color(0xFFDCE4DC),
    onSurface = Color(0xFF171D18), onSurfaceVariant = Color(0xFF404942),
    outline = Color(0xFF707971), outlineVariant = Color(0xFFC0C9C0)
)

val MintDarkPalette = M3TonalPalette(
    primary = Color(0xFF7DD99E), onPrimary = Color(0xFF00391C),
    primaryContainer = Color(0xFF00522B), onPrimaryContainer = Color(0xFF99F6B8),
    secondary = Color(0xFFB6CCB9), onSecondary = Color(0xFF223527),
    secondaryContainer = Color(0xFF374B3C), onSecondaryContainer = Color(0xFFD1E8D5),
    tertiary = Color(0xFFA3CDDB), onTertiary = Color(0xFF023641),
    tertiaryContainer = Color(0xFF214C58), onTertiaryContainer = Color(0xFFBFE9F7),
    surface = Color(0xFF0F1510), surfaceContainerLowest = Color(0xFF0A100B),
    surfaceContainerLow = Color(0xFF171D18), surfaceContainer = Color(0xFF1B211C),
    surfaceContainerHigh = Color(0xFF252B26), surfaceContainerHighest = Color(0xFF303630),
    onSurface = Color(0xFFDFE4DD), onSurfaceVariant = Color(0xFFC0C9C0),
    outline = Color(0xFF8A938B), outlineVariant = Color(0xFF404942)
)

// 4. Amber Sunset
val AmberLightPalette = M3TonalPalette(
    primary = Color(0xFF944B00), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDCC1), onPrimaryContainer = Color(0xFF301400),
    secondary = Color(0xFF745944), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC2), onSecondaryContainer = Color(0xFF2A1707),
    tertiary = Color(0xFF5D6234), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE3E7AD), onTertiaryContainer = Color(0xFF1A1E00),
    surface = Color(0xFFFFF8F4), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF2EC), surfaceContainer = Color(0xFFF5ECE6),
    surfaceContainerHigh = Color(0xFFEFE6E0), surfaceContainerHighest = Color(0xFFE9E0DA),
    onSurface = Color(0xFF221A14), onSurfaceVariant = Color(0xFF52443A),
    outline = Color(0xFF847469), outlineVariant = Color(0xFFD7C3B6)
)

val AmberDarkPalette = M3TonalPalette(
    primary = Color(0xFFFFB77C), onPrimary = Color(0xFF4F2500),
    primaryContainer = Color(0xFF703700), onPrimaryContainer = Color(0xFFFFDCC1),
    secondary = Color(0xFFE3C0A6), onSecondary = Color(0xFF422B19),
    secondaryContainer = Color(0xFF5B412E), onSecondaryContainer = Color(0xFFFFDCC2),
    tertiary = Color(0xFFC7CB93), onTertiary = Color(0xFF2F330A),
    tertiaryContainer = Color(0xFF454A1F), onTertiaryContainer = Color(0xFFE3E7AD),
    surface = Color(0xFF19120C), surfaceContainerLowest = Color(0xFF130D08),
    surfaceContainerLow = Color(0xFF221A14), surfaceContainer = Color(0xFF261E18),
    surfaceContainerHigh = Color(0xFF312821), surfaceContainerHighest = Color(0xFF3C332C),
    onSurface = Color(0xFFF0DFD4), onSurfaceVariant = Color(0xFFD7C3B6),
    outline = Color(0xFF9F8D81), outlineVariant = Color(0xFF52443A)
)

// 5. Neon Violet
val VioletLightPalette = M3TonalPalette(
    primary = Color(0xFF6B4FA2), onPrimary = Color.White,
    primaryContainer = Color(0xFFEBDCFF), onPrimaryContainer = Color(0xFF250059),
    secondary = Color(0xFF635B70), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9DEF8), onSecondaryContainer = Color(0xFF1F182B),
    tertiary = Color(0xFF7F525E), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9E2), onTertiaryContainer = Color(0xFF32101B),
    surface = Color(0xFFFDF7FF), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F1FA), surfaceContainer = Color(0xFFF0EBF5),
    surfaceContainerHigh = Color(0xFFEBE5EF), surfaceContainerHighest = Color(0xFFE5E0E9),
    onSurface = Color(0xFF1D1B20), onSurfaceVariant = Color(0xFF49454E),
    outline = Color(0xFF7A757F), outlineVariant = Color(0xFFCBC4CF)
)

val VioletDarkPalette = M3TonalPalette(
    primary = Color(0xFFD4BBFF), onPrimary = Color(0xFF3B1D70),
    primaryContainer = Color(0xFF523688), onPrimaryContainer = Color(0xFFEBDCFF),
    secondary = Color(0xFFCDC2DB), onSecondary = Color(0xFF342D41),
    secondaryContainer = Color(0xFF4B4358), onSecondaryContainer = Color(0xFFE9DEF8),
    tertiary = Color(0xFFF1B8C6), onTertiary = Color(0xFF4B2530),
    tertiaryContainer = Color(0xFF643B46), onTertiaryContainer = Color(0xFFFFD9E2),
    surface = Color(0xFF141218), surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20), surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930), surfaceContainerHighest = Color(0xFF36343B),
    onSurface = Color(0xFFE6E1E8), onSurfaceVariant = Color(0xFFCBC4CF),
    outline = Color(0xFF948F99), outlineVariant = Color(0xFF49454E)
)

// 6. Graphite Dark
val GraphiteLightPalette = M3TonalPalette(
    primary = Color(0xFF40484C), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4E9), onPrimaryContainer = Color(0xFF121D22),
    secondary = Color(0xFF566066), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDAE4EB), onSecondaryContainer = Color(0xFF131D22),
    tertiary = Color(0xFF4B607C), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD2E4FF), onTertiaryContainer = Color(0xFF031C35),
    surface = Color(0xFFF8F9FA), surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F4F5), surfaceContainer = Color(0xFFECEEEF),
    surfaceContainerHigh = Color(0xFFE6E8EA), surfaceContainerHighest = Color(0xFFE0E3E5),
    onSurface = Color(0xFF191C1E), onSurfaceVariant = Color(0xFF44474A),
    outline = Color(0xFF74777B), outlineVariant = Color(0xFFC4C7CA)
)

val GraphiteDarkPalette = M3TonalPalette(
    primary = Color(0xFFC0C8CD), onPrimary = Color(0xFF2A3236),
    primaryContainer = Color(0xFF40484C), onPrimaryContainer = Color(0xFFDCE4E9),
    secondary = Color(0xFFBEC8CE), onSecondary = Color(0xFF283237),
    secondaryContainer = Color(0xFF3E484E), onSecondaryContainer = Color(0xFFDAE4EB),
    tertiary = Color(0xFFB2C8E8), onTertiary = Color(0xFF1B314B),
    tertiaryContainer = Color(0xFF334863), onTertiaryContainer = Color(0xFFD2E4FF),
    surface = Color(0xFF121415), surfaceContainerLowest = Color(0xFF0D0F10),
    surfaceContainerLow = Color(0xFF1A1C1E), surfaceContainer = Color(0xFF1E2022),
    surfaceContainerHigh = Color(0xFF282B2D), surfaceContainerHighest = Color(0xFF333638),
    onSurface = Color(0xFFE2E3E5), onSurfaceVariant = Color(0xFFC4C7CA),
    outline = Color(0xFF8E9194), outlineVariant = Color(0xFF44474A)
)
