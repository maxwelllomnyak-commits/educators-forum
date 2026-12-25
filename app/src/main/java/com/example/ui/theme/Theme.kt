package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val EducatorsDarkColorScheme = darkColorScheme(
    primary = ElectricGreen,
    onPrimary = DeepBlack,
    primaryContainer = ElectricGreenContainer,
    onPrimaryContainer = ElectricGreen,
    secondary = AcademicGold,
    onSecondary = DeepBlack,
    secondaryContainer = AcademicGoldContainer,
    onSecondaryContainer = AcademicGold,
    tertiary = InfoSky,
    onTertiary = DeepBlack,
    background = DeepBlack,
    onBackground = PureWhite,
    surface = CharcoalSurface,
    onSurface = PureWhite,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = SoftSage,
    surfaceContainerLowest = DeepBlack,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = ColorBorderHighlight,
    outline = CharcoalOutline,
    outlineVariant = CharcoalElevated,
    error = ErrorCoral,
    onError = DeepBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorCoral
)

private val ColorBorderHighlight get() = androidx.compose.ui.graphics.Color(0xFF28302A)

val EducatorsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EducatorsForumTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = EducatorsDarkColorScheme,
        typography = EducatorsTypography,
        shapes = EducatorsShapes,
        content = content
    )
}
