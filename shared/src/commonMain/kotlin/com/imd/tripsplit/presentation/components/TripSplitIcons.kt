package com.imd.tripsplit.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

// ==========================================
// 🛡️ TripSplit Design System - Ícones em Vetor
// ==========================================

object TripSplitIcons {
    private fun createVector(
        name: String,
        pathData: String,
        viewportSize: Float = 24f,
        defaultFillColor: Color = Color.Black,
    ): ImageVector {
        val nodes = PathParser().parsePathString(pathData).toNodes()
        return ImageVector.Builder(
            name = name,
            defaultWidth = viewportSize.dp,
            defaultHeight = viewportSize.dp,
            viewportWidth = viewportSize,
            viewportHeight = viewportSize,
        ).addPath(
            pathData = nodes,
            fill = SolidColor(defaultFillColor),
        ).build()
    }

    // Envelope para campo de E-mail
    val Email: ImageVector by lazy {
        createVector(
            name = "Email",
            pathData = "M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z",
        )
    }

    // Cadeado para campo de Senha
    val Lock: ImageVector by lazy {
        createVector(
            name = "Lock",
            pathData = "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z",
        )
    }

    // Olho aberto (mostrar senha)
    val Visibility: ImageVector by lazy {
        createVector(
            name = "Visibility",
            pathData = "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z",
        )
    }

    // Olho fechado / cortado (ocultar senha)
    val VisibilityOff: ImageVector by lazy {
        createVector(
            name = "VisibilityOff",
            pathData = "M12 7c2.76 0 5 2.24 5 5 0 .65-.13 1.26-.36 1.83l2.92 2.92c1.51-1.26 2.7-2.89 3.44-4.75-1.73-4.39-6-7.5-11-7.5-1.4 0-2.74.25-3.98.7l2.16 2.16C10.74 7.13 11.35 7 12 7zM2 4.27l2.28 2.28.46.46C3.08 8.3 1.78 10.02 1 12c1.73 4.39 6 7.5 11 7.5 1.55 0 3.03-.3 4.38-.84l.42.42L19.73 22 21 20.73 3.27 3 2 4.27zM7.53 9.8l1.55 1.55c-.05.21-.08.43-.08.65 0 1.66 1.34 3 3 3 .22 0 .44-.03.65-.08l1.55 1.55c-.67.33-1.41.53-2.2.53-2.76 0-5-2.24-5-5 0-.79.2-1.53.53-2.2zm4.31-.78l3.15 3.15.02-.16c0-1.66-1.34-3-3-3l-.17.01z",
        )
    }

    // Escudo com check para o rodapé de segurança
    val ShieldCheck: ImageVector by lazy {
        createVector(
            name = "ShieldCheck",
            pathData = "M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-2 16l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z",
            defaultFillColor = Color(0xFF16A34A),
        )
    }

    // Person Icon para colocar no campo nome do user!
    val User: ImageVector by lazy {
        createVector(
            name = "User",
            pathData = "M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"
        )
    }

    // Icon para calendário:
    val Calendar: ImageVector by lazy {
        createVector(
            name = "Calendar",
            pathData = "M19 4h-1V2h-2v2H8V2H6v2H5C3.9 4 3 4.9 3 6v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V9h14v11zM5 7V6h14v1H5zm2 4h3v3H7zm5 0h3v3h-3zm5 0h2v3h-2z"
        )
    }

    // Ícone de Edição (Lápis)
    val Edit: ImageVector by lazy {
        createVector(
            name = "Edit",
            pathData = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
        )
    }

    // Ícone de Lixeira / Exclusão
    val Delete: ImageVector by lazy {
        createVector(
            name = "Delete",
            pathData = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z",
        )
    }

    // Ícone de Adicionar (+)
    val Add: ImageVector by lazy {
        createVector(
            name = "Add",
            pathData = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
        )
    }

    // Ícone de Informação (i)
    val Info: ImageVector by lazy {
        createVector(
            name = "Info",
            pathData = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z",
        )
    }

    // Ícone de Fechar (✕)
    val Close: ImageVector by lazy {
        createVector(
            name = "Close",
            pathData = "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
        )
    }
}
