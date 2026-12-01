package com.imd.tripsplit.presentation.screens.home.trip

import com.imd.tripsplit.domain.cobranca.Pendencia

/**
 * Estado imutável completo da tela de Cadastro/Edição de Viagem.
 *
 * O formulário continua representado por [CreateTripUiState] (com seu reducer puro);
 * este estado agrega as informações de permissão, totais financeiros e o andamento
 * das operações de salvamento que antes ficavam em `remember` na tela.
 */
data class CreateTripScreenState(
    val form: CreateTripUiState = CreateTripUiState(),
    val editingTripId: String? = null,
    val currentUserId: String? = null,
    val isUserCreator: Boolean = true,
    val isUserOrganizer: Boolean = true,
    val totalGastos: Double = 0.0,
    val totalPagoOrganizador: Double = 0.0,
    val isLoadingActivities: Boolean = false,
    val activityLoadError: String? = null,
    val isSavingParticipant: Boolean = false,
    val isSavingTrip: Boolean = false,
    val tripDateSaveError: String? = null,
    val participantSaveError: String? = null,
    val activitySyncError: String? = null,
    val locallySavedTripId: String? = null,
    /** Preenchido quando a viagem foi salva e sincronizada; a tela navega e consome o evento. */
    val completedTripId: String? = null,
    val viagemParaExcluir: String? = null,
    val erroAoExcluirViagem: String? = null,
    val viagemExcluida: Boolean = false,
    /** Cobranças ativas em que o usuário é a pessoa cobrada nesta viagem (CU06 - Cobrar dívida). */
    val minhasPendencias: List<Pendencia> = emptyList(),
) {
    val isEditing: Boolean
        get() = editingTripId != null
}
