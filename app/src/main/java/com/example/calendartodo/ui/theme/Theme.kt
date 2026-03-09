package com.example.calendartodo.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * ========================================
 * 颜色定义 - 与原网页保持一致
 * ========================================
 */
// 主色调 (与原网页 #7eb8a8 一致)
val Primary = Color(0xFF7EB8A8)
val PrimaryVariant = Color(0xFF5A9D8A)
val OnPrimary = Color.White

// 次色调
val Secondary = Color(0xFFF39C12)
val SecondaryVariant = Color(0xFFE67E22)
val OnSecondary = Color.White

// 三色调 (优先级低)
val Tertiary = Color(0xFF3498DB)
val OnTertiary = Color.White

// 背景色
val Background = Color(0xFFFAFAFA)
val OnBackground = Color(0xFF2C3E50)

// 表面色
val Surface = Color.White
val OnSurface = Color(0xFF2C3E50)
val SurfaceVariant = Color(0xFFF5F6F7)
val OnSurfaceVariant = Color(0xFF546E7A)

// 错误色 (优先级高)
val Error = Color(0xFFE74C3C)
val OnError = Color.White

// 优先级颜色
val PriorityHigh = Color(0xFFE74C3C)
val PriorityMedium = Color(0xFFF39C12)
val PriorityLow = Color(0xFF3498DB)

// 状态颜色
val TodayHighlight = Color(0xFFE8F5E9)
val SelectedFill = Color(0xFF5A9D8A)
val CompletedStroke = Color(0xFF9E9E9E)
val ExpiredBackground = Color(0xFFF0F0F0)

// 渐变色
val GradientStart = Color(0xFFA8E6CF)
val GradientEnd = Color(0xFFDCEDC1)

// 边框色
val Border = Color(0xFFE8E8E8)
val BorderLight = Color(0xFFD0D7DE)

// ========================================
// 暗色主题配色
// ========================================
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryVariant,
    onSecondaryContainer = OnSecondary,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFB0B0B0),
    error = Error,
    onError = OnError
)

/**
 * ========================================
 * 亮色主题配色
 * ========================================
 */
private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryVariant,
    onSecondaryContainer = OnSecondary,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    error = Error,
    onError = OnError
)

/**
 * ========================================
 * 日历待办主题 - CalendarTodoTheme
 * ========================================
 * @param darkTheme 是否使用暗色主题
 * @param dynamicColor 是否使用动态颜色 (Material You)
 * @param content 主题内容
 */
@Composable
fun CalendarTodoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
