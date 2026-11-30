package com.imd.tripsplit.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ==========================================
// 🎨 TripSplit Design System - Tema Principal
// ==========================================

private val LightColorScheme =
    lightColorScheme(
        // Primary - Azul principal
        primary = Color(0xFF2563EB),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E40AF),
        // Secondary - Verde para sucesso
        secondary = Color(0xFF16A34A),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDCFCE7),
        onSecondaryContainer = Color(0xFF166534),
        // Tertiary - Laranja para destaques
        tertiary = Color(0xFFF97316),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFEDD5),
        onTertiaryContainer = Color(0xFF9A3412),
        // Background - Fundo principal
        background = Color(0xFFF8FAFC),
        onBackground = Color(0xFF0F172A),
        // Surface - Cards e componentes
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0F172A),
        // Surface Variant - Superfícies secundárias
        surfaceVariant = Color(0xFFF1F5F9),
        onSurfaceVariant = Color(0xFF475569),
        // Outlines - Bordas e divisores
        outline = Color(0xFFCBD5E1),
        outlineVariant = Color(0xFFE2E8F0),
        // Error - Erros e alertas
        error = Color(0xFFDC2626),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFEE2E2),
        onErrorContainer = Color(0xFF991B1B),
        // Inverse
        inverseSurface = Color(0xFF1E293B),
        inverseOnSurface = Color(0xFFF1F5F9),
        inversePrimary = Color(0xFF93C5FD),
        // Scrim
        scrim = Color(0xFF000000)
    )

private val DarkColorScheme =
    darkColorScheme(
        // Primary - Azul principal
        primary = Color(0xFF3B82F6),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF1E3A8A),
        onPrimaryContainer = Color(0xFFDBEAFE),
        // Secondary - Verde para sucesso
        secondary = Color(0xFF22C55E),
        onSecondary = Color(0xFF052E16),
        secondaryContainer = Color(0xFF14532D),
        onSecondaryContainer = Color(0xFFBBF7D0),
        // Tertiary - Laranja para destaques
        tertiary = Color(0xFFF97316),
        onTertiary = Color(0xFF1C1917),
        tertiaryContainer = Color(0xFF7C2D12),
        onTertiaryContainer = Color(0xFFFFEDD5),
        // Background - Fundo principal
        background = Color(0xFF0B1120),
        onBackground = Color(0xFFF1F5F9),
        // Surface - Cards e componentes
        surface = Color(0xFF111C2E),
        onSurface = Color(0xFFF1F5F9),
        // Surface Variant - Superfícies secundárias
        surfaceVariant = Color(0xFF1E293B),
        onSurfaceVariant = Color(0xFFCBD5E1),
        // Outlines - Bordas e divisores
        outline = Color(0xFF334155),
        outlineVariant = Color(0xFF263449),
        // Error - Erros e alertas
        error = Color(0xFFEF4444),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFEE2E2),
        // Inverse
        inverseSurface = Color(0xFFE2E8F0),
        inverseOnSurface = Color(0xFF0F172A),
        inversePrimary = Color(0xFF1D4ED8),
        // Scrim
        scrim = Color(0xFF000000)
    )

@Composable
fun TripSplitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = TripSplitShapes,
        typography = TripSplitTypography,
        content = content,
    )
}
