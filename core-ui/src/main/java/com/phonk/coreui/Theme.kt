package com.phonk.coreui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PhonkColorScheme = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFFFF2D55),
    secondary = androidx.compose.ui.graphics.Color(0xFF7A5CFF),
    tertiary = androidx.compose.ui.graphics.Color(0xFF00D4FF),
    background = androidx.compose.ui.graphics.Color(0xFF0A0A0A),
    surface = androidx.compose.ui.graphics.Color(0xFF1A1A1A),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onBackground = androidx.compose.ui.graphics.Color.White,
    onSurface = androidx.compose.ui.graphics.Color.White,
)

@Composable
fun PhonkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PhonkColorScheme,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
