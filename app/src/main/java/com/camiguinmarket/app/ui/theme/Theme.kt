package com.camiguinmarket.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Lagoon700,
    onPrimary = Sand50,
    secondary = Lanzones600,
    background = Sand50,
    surface = androidx.compose.ui.graphics.Color.White,
    onBackground = Volcanic900,
    onSurface = Volcanic900,
)

@Composable
fun CamiguinMarketTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = Typography, content = content)
}
