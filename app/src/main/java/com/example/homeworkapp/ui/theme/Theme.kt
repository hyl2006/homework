package com.example.homeworkapp.ui.theme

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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── 轻奢配色：香槟金 + 奶白 + 深棕 ──

// 核心色板
private val ChampagneGold = Color(0xFFC9A96E)
private val ChampagneGoldDark = Color(0xFFB8955A)
private val CreamWhite = Color(0xFFFAF7F2)
private val WarmCream = Color(0xFFFFFBF5)
private val DeepBrown = Color(0xFF3E2723)
private val SoftBrown = Color(0xFF5D4037)
private val WarmTaupe = Color(0xFF8D7B6A)
private val LightChampagne = Color(0xFFF5EDDC)
private val PaleLinen = Color(0xFFF3EDE5)
private val WarmIvory = Color(0xFFF8F4EE)
private val DustyRose = Color(0xFFC9443A)
private val AshBrown = Color(0xFF6B5E52)
private val MochaBorder = Color(0xFFD4C5B5)

// 磨砂表面色彩（半透明）
private val FrostedGold = Color(0x1AC9A96E)
private val MatteBrown = Color(0x0D3E2723)

private val LightLuxuryScheme = lightColorScheme(
    primary = ChampagneGold,
    onPrimary = Color.White,
    primaryContainer = LightChampagne,
    onPrimaryContainer = DeepBrown,
    secondary = WarmTaupe,
    onSecondary = Color.White,
    secondaryContainer = PaleLinen,
    onSecondaryContainer = DeepBrown,
    tertiary = Color(0xFFA0897C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0E8DC),
    onTertiaryContainer = DeepBrown,
    error = DustyRose,
    errorContainer = Color(0xFFFCE8E6),
    onError = Color.White,
    onErrorContainer = Color(0xFF5F2120),
    surface = CreamWhite,
    onSurface = DeepBrown,
    surfaceVariant = WarmIvory,
    onSurfaceVariant = AshBrown,
    background = WarmCream,
    onBackground = DeepBrown,
    outline = MochaBorder,
    outlineVariant = Color(0xFFE8DDD0),
    inverseSurface = DeepBrown,
    inverseOnSurface = CreamWhite,
    inversePrimary = LightChampagne,
    surfaceTint = ChampagneGold.copy(alpha = 0.05f)
)

private val DarkLuxuryScheme = darkColorScheme(
    primary = Color(0xFFD4B98A),
    onPrimary = Color(0xFF2B1B0E),
    primaryContainer = Color(0xFF5A4328),
    onPrimaryContainer = Color(0xFFF5EDDC),
    secondary = Color(0xFFC4B5A0),
    onSecondary = Color(0xFF2B1B0E),
    secondaryContainer = Color(0xFF4A3F32),
    onSecondaryContainer = Color(0xFFF0E8DC),
    tertiary = Color(0xFFC4AFA0),
    onTertiary = Color(0xFF2B1B0E),
    tertiaryContainer = Color(0xFF4A3F32),
    onTertiaryContainer = Color(0xFFF0E8DC),
    error = Color(0xFFF28B82),
    errorContainer = Color(0xFF5F2120),
    onError = Color(0xFF2B1B0E),
    onErrorContainer = Color(0xFFFCE8E6),
    surface = Color(0xFF1E1814),
    onSurface = Color(0xFFE8DDD0),
    surfaceVariant = Color(0xFF2B2420),
    onSurfaceVariant = Color(0xFFC4B5A0),
    background = Color(0xFF1A1410),
    onBackground = Color(0xFFE8DDD0),
    outline = Color(0xFF6B5E52),
    outlineVariant = Color(0xFF3E3328),
    inverseSurface = Color(0xFFE8DDD0),
    inverseOnSurface = Color(0xFF1E1814),
    inversePrimary = ChampagneGold,
    surfaceTint = Color(0xFFD4B98A).copy(alpha = 0.08f)
)

val AppScreenHorizontalPadding = 20.dp
val AppSectionSpacing = 20.dp
val AppCardCornerRadius = 22.dp
val AppInnerCornerRadius = 16.dp
val AppHeroCornerRadius = 28.dp
val AppPrimaryButtonHeight = 54.dp
val AppSurfaceTintStrong = ChampagneGold.copy(alpha = 0.14f)
val AppSurfaceTintSoft = ChampagneGold.copy(alpha = 0.07f)

val LuxuryTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Light,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Light,
        fontSize = 45.sp,
        lineHeight = 52.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun HomeworkAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkLuxuryScheme
        else -> LightLuxuryScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LuxuryTypography,
        content = content
    )
}
