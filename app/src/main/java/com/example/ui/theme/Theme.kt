package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TeenPattiColorScheme = darkColorScheme(
    primary = GoldRich,
    onPrimary = CrimsonDeep,
    primaryContainer = CrimsonRich,
    onPrimaryContainer = GoldCream,
    secondary = EmeraldBright,
    onSecondary = CrimsonDeep,
    secondaryContainer = EmeraldDeep,
    onSecondaryContainer = TextWarmWhite,
    tertiary = GoldBright,
    onTertiary = CrimsonDeep,
    background = CrimsonDeep,
    onBackground = TextWarmWhite,
    surface = CrimsonSurface,
    onSurface = TextWarmWhite,
    surfaceVariant = CrimsonCard,
    onSurfaceVariant = TextMutedGold,
    outline = GoldDeep,
    error = RubyTop,
    onError = TextWarmWhite
)

private val CasinoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun TeenPattiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TeenPattiColorScheme,
        typography = Typography,
        shapes = CasinoShapes,
        content = content
    )
}
