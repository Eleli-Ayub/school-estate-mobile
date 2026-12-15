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
    val primary = parseHexColor(branding?.primaryColor ?: "#1d4ed8", Color(0xFF1D4ED8))
    val secondary = parseHexColor(branding?.secondaryColor ?: "#0f172a", Color(0xFF0F172A))
    val tertiary = parseHexColor(branding?.accentColor ?: "#10b981", Color(0xFF10B981))

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = primary,
            secondary = secondary,
            tertiary = tertiary,
            background = Color(0xFFF8FAFC),
            surface = Color.White,
        ),
        content = content,
    )
}
