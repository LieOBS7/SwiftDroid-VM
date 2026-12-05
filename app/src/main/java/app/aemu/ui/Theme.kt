package app.aemu.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aemu.AppPrefs

/*
 * SwiftDroid VM — two selectable UI styles:
 *   0 MD3 / "Glacier" : Material You, icy cyan #4FB8D8, Space Grotesk light (default)
 *   1 MIUIX           : Xiaomi HyperOS / miuix design language (faithful port of
 *                       compose-miuix-ui/miuix tokens + components), primary #3482FF
 * Each style ships a full light+dark tonal scheme, its own shapes and its own typography.
 */

// ============================================================ MD3 / Glacier (default)
private val Light = lightColorScheme(
    primary = Color(0xFF00687A), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9BE9FF), onPrimaryContainer = Color(0xFF001F27),
    secondary = Color(0xFF4A626A), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE7EF), onSecondaryContainer = Color(0xFF061F26),
    tertiary = Color(0xFF565E7D), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDDE0FF), onTertiaryContainer = Color(0xFF131A35),
    background = Color(0xFFF5FCFF), onBackground = Color(0xFF171C1F),
    surface = Color(0xFFF5FCFF), onSurface = Color(0xFF171C1F),
    surfaceVariant = Color(0xFFDCE6EA), onSurfaceVariant = Color(0xFF3F4B50),
    surfaceContainer = Color(0xFFEAF3F7), surfaceContainerHigh = Color(0xFFE3EDF2),
    surfaceContainerHighest = Color(0xFFDCE7ED), surfaceContainerLow = Color(0xFFF0F7FA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    outline = Color(0xFF6B797F), outlineVariant = Color(0xFFBBC8CE),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF2B3134), inverseOnSurface = Color(0xFFEDF2F4),
    inversePrimary = Color(0xFF7BD4F2), scrim = Color(0xFF000000),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF7BD4F2), onPrimary = Color(0xFF003541),
    primaryContainer = Color(0xFF005566), onPrimaryContainer = Color(0xFF9BE9FF),
    secondary = Color(0xFFB2CBD4), onSecondary = Color(0xFF1D343B),
    secondaryContainer = Color(0xFF344B53), onSecondaryContainer = Color(0xFFCDE7EF),
    tertiary = Color(0xFFBFC5EB), onTertiary = Color(0xFF292F4C),
    tertiaryContainer = Color(0xFF3E4664), onTertiaryContainer = Color(0xFFDDE0FF),
    background = Color(0xFF0B1418), onBackground = Color(0xFFDCE4E7),
    surface = Color(0xFF0B1418), onSurface = Color(0xFFDCE4E7),
    surfaceVariant = Color(0xFF3F4B50), onSurfaceVariant = Color(0xFFBECBCD),
    surfaceContainer = Color(0xFF1A2429), surfaceContainerHigh = Color(0xFF242F34),
    surfaceContainerHighest = Color(0xFF2F3A3F), surfaceContainerLow = Color(0xFF131D22),
    surfaceContainerLowest = Color(0xFF070D10),
    outline = Color(0xFF89979C), outlineVariant = Color(0xFF3F4B50),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFDCE4E7), inverseOnSurface = Color(0xFF2B3134),
    inversePrimary = Color(0xFF00687A), scrim = Color(0xFF000000),
)

// ============================================================ MIUIX / HyperOS (miuix tokens)
/*
 * Faithful values from compose-miuix-ui/miuix theme/Colors.kt (lightColorScheme/darkColorScheme):
 *   light: primary #3482FF, secondary #E6E6E6, background #FFFFFF, surface #F7F7F7,
 *          surfaceContainer #FFFFFF, tertiaryContainer #EAF2FF, dividerLine #E0E0E0, error #E94634
 *   dark : primary #277AF7, secondary #505050, background #242424, surface #000000,
 *          surfaceContainer #242424, tertiaryContainer #2B3B54, dividerLine #393939, error #F12522
 * Text uses miuix alpha layers: primary text 0xCC, summary 0x99, actions 0x66 on light.
 */
private val MiuiLight = lightColorScheme(
    primary = Color(0xFF3482FF), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEAF2FF), onPrimaryContainer = Color(0xFF3482FF),
    secondary = Color(0xFFE6E6E6), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF0F0F0), onSecondaryContainer = Color(0xFFA9A9A9),
    tertiary = Color(0xFF0073DD), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEAF2FF), onTertiaryContainer = Color(0xFF3482FF),
    background = Color(0xFFF7F7F7), onBackground = Color(0xCC000000),
    surface = Color(0xFFF7F7F7), onSurface = Color(0xCC000000),
    surfaceVariant = Color(0xFFF0F0F0), onSurfaceVariant = Color(0x99000000),
    surfaceContainer = Color(0xFFFFFFFF), surfaceContainerHigh = Color(0xFFF7F7F7),
    surfaceContainerHighest = Color(0xFFE8E8E8), surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    outline = Color(0xFFD9D9D9), outlineVariant = Color(0xFFE0E0E0),
    error = Color(0xFFE94634), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDF6F4), onErrorContainer = Color(0xFF410002),
    inverseSurface = Color(0xFF2D2D2D), inverseOnSurface = Color(0xFFE9E9E9),
    inversePrimary = Color(0xFF99C7F1), scrim = Color(0x4D000000),
)

private val MiuiDark = darkColorScheme(
    primary = Color(0xFF277AF7), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF2B3B54), onPrimaryContainer = Color(0xFF4788FF),
    secondary = Color(0xFF505050), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF434343), onSecondaryContainer = Color(0xFF7C7C7C),
    tertiary = Color(0xFF4788FF), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF2B3B54), onTertiaryContainer = Color(0xFF4788FF),
    background = Color(0xFF1A1A1A), onBackground = Color(0xCCFFFFFF),
    surface = Color(0xFF1A1A1A), onSurface = Color(0xCCFFFFFF),
    surfaceVariant = Color(0xFF242424), onSurfaceVariant = Color(0x80FFFFFF),
    surfaceContainer = Color(0xFF242424), surfaceContainerHigh = Color(0xFF2D2D2D),
    surfaceContainerHighest = Color(0xFF3A3A3A), surfaceContainerLow = Color(0xFF202020),
    surfaceContainerLowest = Color(0xFF141414),
    outline = Color(0xFF404040), outlineVariant = Color(0xFF393939),
    error = Color(0xFFF12522), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF2E0603), onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFE9E9E9), inverseOnSurface = Color(0xFF2D2D2D),
    inversePrimary = Color(0xFF99C7F1), scrim = Color(0x99000000),
)

// ============================================================ Shapes per style
private val Md3Shapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp), small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp), large = RoundedCornerShape(32.dp),
    extraLarge = RoundedCornerShape(40.dp),
)
/** HyperOS / miuix: 卡片 20–28px, 控件胶囊化. */
private val MiuiShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp), small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// ============================================================ Typography per style
/** Space Grotesk light — MD3 Glacier's signature thin look. */
private val SpaceGrotesk = FontFamily(
    Font(app.aemu.R.font.space_grotesk, FontWeight.Light),
    Font(app.aemu.R.font.space_grotesk, FontWeight.Normal),
    Font(app.aemu.R.font.space_grotesk, FontWeight.Medium),
    Font(app.aemu.R.font.space_grotesk, FontWeight.SemiBold),
    Font(app.aemu.R.font.space_grotesk, FontWeight.Bold),
)

private fun text(
    family: FontFamily,
    weight: FontWeight,
    size: androidx.compose.ui.unit.TextUnit,
    line: androidx.compose.ui.unit.TextUnit,
) = TextStyle(fontFamily = family, fontWeight = weight, fontSize = size, lineHeight = line)

private fun md3Typography(): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = text(SpaceGrotesk, FontWeight.Light, 57.sp, 64.sp),
        displayMedium = text(SpaceGrotesk, FontWeight.Light, 45.sp, 52.sp),
        displaySmall = text(SpaceGrotesk, FontWeight.Light, 36.sp, 44.sp),
        headlineLarge = text(SpaceGrotesk, FontWeight.Light, 32.sp, 40.sp),
        headlineMedium = text(SpaceGrotesk, FontWeight.Light, 28.sp, 36.sp),
        headlineSmall = text(SpaceGrotesk, FontWeight.Light, 24.sp, 32.sp),
        titleLarge = text(SpaceGrotesk, FontWeight.Normal, 22.sp, 28.sp),
        titleMedium = text(SpaceGrotesk, FontWeight.Medium, 16.sp, 24.sp),
        titleSmall = text(SpaceGrotesk, FontWeight.Medium, 14.sp, 20.sp),
        bodyLarge = text(SpaceGrotesk, FontWeight.Normal, 16.sp, 24.sp),
        bodyMedium = text(SpaceGrotesk, FontWeight.Normal, 14.sp, 20.sp),
        bodySmall = text(SpaceGrotesk, FontWeight.Normal, 12.sp, 16.sp),
        labelLarge = text(SpaceGrotesk, FontWeight.Medium, 14.sp, 20.sp),
        labelMedium = text(SpaceGrotesk, FontWeight.Medium, 12.sp, 16.sp),
        labelSmall = text(SpaceGrotesk, FontWeight.Medium, 11.sp, 16.sp),
    )
}

/**
 * miuix TextStyles (theme/TextStyles.kt): main 17sp / body1 16sp / body2 14sp /
 * button 17sp / footnote1 13sp / footnote2 11sp / title1 32 / title2 24 / title3 20 /
 * title4 18 / subtitle 14sp Bold. MiSans → system sans stack, Medium/Bold weights.
 */
private fun miuiTypography(): Typography {
    val f = FontFamily.Default
    return Typography().copy(
        displayLarge = text(f, FontWeight.Normal, 32.sp, 40.sp),
        displayMedium = text(f, FontWeight.Normal, 28.sp, 36.sp),
        displaySmall = text(f, FontWeight.Normal, 24.sp, 32.sp),
        headlineLarge = text(f, FontWeight.Normal, 24.sp, 32.sp),
        headlineMedium = text(f, FontWeight.Normal, 20.sp, 28.sp),
        headlineSmall = text(f, FontWeight.Medium, 18.sp, 26.sp),
        titleLarge = text(f, FontWeight.Medium, 22.sp, 30.sp),
        titleMedium = text(f, FontWeight.Medium, 17.sp, 24.sp),
        titleSmall = text(f, FontWeight.Bold, 14.sp, 20.sp),
        bodyLarge = text(f, FontWeight.Normal, 17.sp, 24.sp),
        bodyMedium = text(f, FontWeight.Normal, 16.sp, 23.sp),
        bodySmall = text(f, FontWeight.Normal, 14.sp, 20.sp),
        labelLarge = text(f, FontWeight.Medium, 17.sp, 24.sp),
        labelMedium = text(f, FontWeight.Normal, 13.sp, 18.sp),
        labelSmall = text(f, FontWeight.Normal, 11.sp, 16.sp),
    )
}

val Md3Type = md3Typography()
val MiuiType = miuiTypography()

@Composable
fun SwiftTheme(forceDark: Boolean? = null, content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    // keep the main screen alive while settings changes the theme/style: follow the stored value
    val rev = androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.DisposableEffect(ctx) {
        val sp = AppPrefs.prefs(ctx)
        val l = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> rev.intValue++ }
        sp.registerOnSharedPreferenceChangeListener(l)
        onDispose { sp.unregisterOnSharedPreferenceChangeListener(l) }
    }
    rev.intValue
    val dark = forceDark ?: when (AppPrefs.theme(ctx)) {
        AppPrefs.THEME_LIGHT -> false
        AppPrefs.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }

    val style = AppPrefs.uiStyle(ctx)
    // Dynamic color is a Material You feature — only applies to the MD3 style.
    val dynamic = style == AppPrefs.STYLE_MD3 && Build.VERSION.SDK_INT >= 31 && AppPrefs.dynamicColor(ctx)
    val isMiui = style == AppPrefs.STYLE_MIUIX
    val scheme = when {
        isMiui -> if (dark) MiuiDark else MiuiLight
        dynamic -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> Dark
        else -> Light
    }
    val shapes = if (isMiui) MiuiShapes else Md3Shapes
    val type = if (isMiui) MiuiType else Md3Type
    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        shapes = shapes,
        typography = type,
        content = content,
    )
}

/** Kept as an alias so any missed call site keeps compiling. */
@Composable
fun AemuTheme(forceDark: Boolean? = null, content: @Composable () -> Unit) = SwiftTheme(forceDark, content)

/** True when the current UI style is HyperOS / miuix. Used by screens to pick their layout. */
@Composable
fun isHyperOS(): Boolean = AppPrefs.uiStyle(LocalContext.current) == AppPrefs.STYLE_MIUIX

val Mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 14.sp)
