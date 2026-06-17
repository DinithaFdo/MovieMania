package com.moviemania.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NetflixRed,
    secondary = NetflixMediumGray,
    tertiary = NetflixLightGray,
    background = NetflixBlack,
    surface = NetflixDarkGray,
    onPrimary = NetflixWhite,
    onSecondary = NetflixWhite,
    onTertiary = NetflixWhite,
    onBackground = NetflixWhite,
    onSurface = NetflixWhite,
    error = ErrorRed
)

@Composable
fun MovieManiaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
