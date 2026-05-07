package com.nammayantra.share.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EarthGreen,
    onPrimary = Color.White,
    secondary = FieldBrown,
    onSecondary = Color.White,
    tertiary = LeafGreen,
    background = WarmWhite,
    onBackground = SoilBrown,
    surface = Color.White,
    onSurface = SoilBrown,
    surfaceVariant = Cream,
    onSurfaceVariant = SoilBrown,
    error = ErrorRed
)

@Composable
fun NammaYantraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(6.dp),
            medium = RoundedCornerShape(8.dp),
            large = RoundedCornerShape(8.dp),
            extraLarge = RoundedCornerShape(8.dp)
        ),
        content = content
    )
}
