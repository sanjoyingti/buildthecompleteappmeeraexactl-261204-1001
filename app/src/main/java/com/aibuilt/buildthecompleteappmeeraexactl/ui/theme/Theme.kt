package com.aibuilt.buildthecompleteappmeeraexactl.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

val MeeraPink = Color(0xFFE75A8C)
val MeeraPinkDeep = Color(0xFFB03A66)
val MeeraPeach = Color(0xFFFFE0EA)
val MeeraCream = Color(0xFFFFF6F8)
val MeeraInk = Color(0xFF2B1A22)
val MeeraMist = Color(0xFFF4D8E2)

private val LightScheme = lightColorScheme(
    primary = MeeraPink,
    onPrimary = Color.White,
    primaryContainer = MeeraPeach,
    onPrimaryContainer = MeeraPinkDeep,
    secondary = Color(0xFF9C6BB0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF2E2F7),
    onSecondaryContainer = Color(0xFF3F2A48),
    tertiary = Color(0xFFE8905A),
    onTertiary = Color.White,
    background = MeeraCream,
    onBackground = MeeraInk,
    surface = Color.White,
    onSurface = MeeraInk,
    surfaceVariant = MeeraMist,
    onSurfaceVariant = Color(0xFF5C4450),
    outline = Color(0xFFA98A97),
    error = Color(0xFFC43A54),
    onError = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFFF8FB4),
    onPrimary = Color(0xFF44102A),
    primaryContainer = Color(0xFF6E2748),
    onPrimaryContainer = Color(0xFFFFD9E5),
    secondary = Color(0xFFD6A8E6),
    onSecondary = Color(0xFF36203F),
    secondaryContainer = Color(0xFF4A2C56),
    onSecondaryContainer = Color(0xFFF4DEFB),
    tertiary = Color(0xFFFFB384),
    onTertiary = Color(0xFF4A2410),
    background = Color(0xFF170F13),
    onBackground = Color(0xFFF7E6EC),
    surface = Color(0xFF211720),
    onSurface = Color(0xFFF7E6EC),
    surfaceVariant = Color(0xFF3A2A33),
    onSurfaceVariant = Color(0xFFDCC4CE),
    outline = Color(0xFFA78A96),
    error = Color(0xFFFF8A9C),
    onError = Color(0xFF4B0A16)
)

private val MeeraTypography = Typography(
    displayLarge = TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun MeeraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkScheme else LightScheme
    val context = LocalContext.current
    SideEffect {
        (context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = colors, typography = MeeraTypography, content = content)
}
