package com.imd.tripsplit.ui.screens.home.perfil

import com.imd.tripsplit.model.User

/**
 * Estado imutável da tela de perfil.
 */
data class PerfilUiState(
    val currentUser: User? = null,
)
