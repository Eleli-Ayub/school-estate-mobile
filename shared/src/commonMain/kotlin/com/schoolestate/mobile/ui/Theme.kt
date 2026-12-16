package com.schoolestate.mobile.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.schoolestate.mobile.model.Branding

fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val clean = hex.removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color((0xFF000000 or value).toInt())
            8 -> Color(value.toInt())
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun SchoolEstateTheme(branding: Branding?, content: @Composable () -> Unit) {
    // Akkhor default palette: Warm Gold (#FF9D01), Deep Navy (#042954), Teal Accent (#40DFCD), Ash Canvas (#F0F1F3)
    val primaryHex = branding?.primaryColor?.takeIf { it.isNotBlank() && it != "#1d4ed8" } ?: "#FF9D01"
    val secondaryHex = branding?.secondaryColor?.takeIf { it.isNotBlank() && it != "#0f172a" } ?: "#042954"
    val accentHex = branding?.accentColor?.takeIf { it.isNotBlank() && it != "#10b981" } ?: "#40DFCD"

    val primary = parseHexColor(primaryHex, Color(0xFFFF9D01))
    val secondary = parseHexColor(secondaryHex, Color(0xFF042954))
    val tertiary = parseHexColor(accentHex, Color(0xFF40DFCD))

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = Color.White,
            tertiary = tertiary,
            background = Color(0xFFF0F1F3),
            surface = Color.White,
            primaryContainer = Color(0xFFFFF2D8),
            onPrimaryContainer = Color(0xFF042954),
        ),
        content = content,
    )
}
