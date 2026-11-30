package com.imd.tripsplit.presentation.screens.home.perfil

import com.imd.tripsplit.domain.model.User

/**
 * Estado imutável da tela de perfil.
 */
data class PerfilUiState(
    val currentUser: User? = null,
)
