package com.sms.mobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// A brighter school palette: deep ink blue, confident teal, and warm amber accents.
private val Teal = Color(0xFF087E82)
private val Navy = Color(0xFF173B57)
private val Amber = Color(0xFFF2A65A)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7F1EF),
    onPrimaryContainer = Color(0xFF073D40),
    secondary = Navy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE9F2),
    onSecondaryContainer = Color(0xFF19364C),
    tertiary = Amber,
    onTertiary = Color(0xFF3C240E),
    background = Color(0xFFF3F6F8),
    onBackground = Color(0xFF172633),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF172633),
    surfaceVariant = Color(0xFFE7EEF2),
    onSurfaceVariant = Color(0xFF536775),
    outline = Color(0xFFB9C8D0),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF75D2CE),
    onPrimary = Color(0xFF003738),
    primaryContainer = Color(0xFF145F61),
    onPrimaryContainer = Color(0xFFD7F1EF),
    secondary = Color(0xFFAACBE0),
    onSecondary = Color(0xFF102B40),
    secondaryContainer = Color(0xFF29485E),
    onSecondaryContainer = Color(0xFFD6E8F3),
    tertiary = Color(0xFFFFC27C),
    onTertiary = Color(0xFF452A0A),
    background = Color(0xFF101A22),
    onBackground = Color(0xFFE5EDF2),
    surface = Color(0xFF16232D),
    onSurface = Color(0xFFE5EDF2),
    surfaceVariant = Color(0xFF263641),
    onSurfaceVariant = Color(0xFFB7C6CF),
    outline = Color(0xFF536671),
)

private val SmsShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SmsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = SmsShapes,
        content = content,
    )
}
