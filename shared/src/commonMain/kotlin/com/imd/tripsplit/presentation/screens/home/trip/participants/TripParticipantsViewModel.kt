package com.imd.tripsplit.presentation.screens.home.trip.participants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import com.imd.tripsplit.presentation.mapper.toParticipant
import com.imd.tripsplit.presentation.mapper.toTripParticipant
import com.imd.tripsplit.presentation.screens.home.trip.TripParticipant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class TripParticipantsViewModel(
    private val repository: TripRepository,
    private val userRepository: UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TripParticipantsUiState())
    val uiState: StateFlow<TripParticipantsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.currentUser.collect { user ->
                _uiState.update { it.withAccess(it.trip, user) }
            }
        }
    }

    private fun TripParticipantsUiState.withAccess(
        trip: Trip?,
        user: User?,
    ): TripParticipantsUiState =
        copy(
            trip = trip,
            currentUserId = user?.id,
            isUserCreator = trip != null && trip.isUserCreator(user?.id, user?.email),
            isUserOrganizer = trip != null && trip.isUserOrganizer(user?.id, user?.email),
        )

    /** Procura um usuário cadastrado pelo e-mail (usado pelo diálogo de adicionar viajante). */
    fun findUserByEmail(email: String): User? = repository.findUserByEmail(email)

    fun onAction(action: TripParticipantsAction) {
        when (action) {
            is TripParticipantsAction.Load -> load(action.tripId)
            is TripParticipantsAction.OpenAddModal -> {
                val trip = repository.getTrip(_uiState.value.tripId)
                val currentUser = userRepository.currentUser.value
                if (trip != null && currentUser != null && !trip.isUserCreator(currentUser.id, currentUser.email)) {
                    _uiState.update { it.copy(errorMessage = "Apenas o criador da viagem pode adicionar participantes.") }
                } else {
                    _uiState.update { it.copy(isAddModalOpen = true, errorMessage = null) }
                }
            }
            is TripParticipantsAction.CloseAddModal -> _uiState.update { it.copy(isAddModalOpen = false) }
            is TripParticipantsAction.OpenEditModal -> {
                val trip = repository.getTrip(_uiState.value.tripId)
                val currentUser = userRepository.currentUser.value
                if (trip != null && currentUser != null && !trip.isUserOrganizer(currentUser.id, currentUser.email)) {
                    _uiState.update { it.copy(errorMessage = "Participantes não têm permissão para editar participantes. Apenas organizadores têm essa permissão.") }
                } else {
                    _uiState.update { it.copy(editingParticipant = action.participant, errorMessage = null) }
                }
            }
            is TripParticipantsAction.CloseEditModal -> _uiState.update { it.copy(editingParticipant = null) }
            is TripParticipantsAction.OpenDeleteConfirmation -> {
                val trip = repository.getTrip(_uiState.value.tripId)
                val currentUser = userRepository.currentUser.value
                if (trip != null && currentUser != null && !trip.isUserOrganizer(currentUser.id, currentUser.email)) {
                    _uiState.update { it.copy(errorMessage = "Apenas organizadores podem excluir participantes da viagem.") }
                } else if (action.participant.isCreator || (trip != null && trip.isCreator(action.participant.toParticipant()))) {
                    _uiState.update { it.copy(errorMessage = "O criador da viagem não pode ser excluído da viagem.") }
                } else {
                    _uiState.update { it.copy(deletingParticipant = action.participant, errorMessage = null) }
                }
            }
            is TripParticipantsAction.CloseDeleteConfirmation -> _uiState.update { it.copy(deletingParticipant = null) }
            is TripParticipantsAction.AddParticipant -> addParticipant(action)
            is TripParticipantsAction.UpdateParticipant -> updateParticipant(action.participant)
            is TripParticipantsAction.DeleteParticipant -> deleteParticipant(action.participantId, action.hasFinancialPending)
            is TripParticipantsAction.ClearError -> _uiState.update { it.copy(errorMessage = null) }
            is TripParticipantsAction.ClearSuccess -> _uiState.update { it.copy(successMessage = null) }
        }
    }

    private fun load(tripId: String) {
        val trip = repository.getTrip(tripId)
        val currentParticipants =
            repository.getParticipants(tripId).map { p ->
                val isCreator = trip?.isCreator(p) == true || p.isCreator
                p.toTripParticipant().copy(
                    isCreator = isCreator,
                    isOrganizer = if (isCreator) true else p.isOrganizer,
                    role = if (isCreator) "Organizador" else p.role,
                )
            }
        _uiState.update {
            it
                .copy(
                    tripId = tripId,
                    participants = currentParticipants,
                    isLoading = false,
                ).withAccess(trip, userRepository.currentUser.value)
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            repository.syncParticipants(tripId)
            val updatedTrip = repository.getTrip(tripId)
            val updated =
                repository.getParticipants(tripId).map { p ->
                    val isCreator = updatedTrip?.isCreator(p) == true || p.isCreator
                    p.toTripParticipant().copy(
                        isCreator = isCreator,
                        isOrganizer = if (isCreator) true else p.isOrganizer,
                        role = if (isCreator) "Organizador" else p.role,
                    )
                }
            _uiState.update { it.copy(participants = updated, isSyncing = false) }
        }
    }

    private fun addParticipant(action: TripParticipantsAction.AddParticipant) {
        val tripId = _uiState.value.tripId
        val trip = repository.getTrip(tripId)
        val currentUser = userRepository.currentUser.value
        val isCreator = trip?.isUserCreator(currentUser?.id, currentUser?.email) == true

        if (!isCreator && currentUser != null) {
            _uiState.update {
                it.copy(
                    errorMessage = "Apenas o criador da viagem pode adicionar participantes."
                )
            }
            return
        }

        if (action.role.equals("Organizador", ignoreCase = true) && !isCreator) {
            _uiState.update {
                it.copy(
                    errorMessage = "Apenas o criador da viagem pode definir participantes como organizador."
                )
            }
            return
        }

        val newParticipant =
            Participant(
                id = "part-${Random.nextInt(1000, 9999)}",
                name = action.name.trim(),
                email = action.email?.trim()?.ifBlank { null },
                role = action.role.trim().ifBlank { "Participante" },
                isOrganizer = action.role.equals("Organizador", ignoreCase = true),
                contactOrPix = action.contactOrPix?.trim()?.ifBlank { null },
                hasAccount = action.hasAccount,
            )

        viewModelScope.launch {
            val result =
                repository.addParticipant(
                    tripId = tripId,
                    participant = newParticipant,
                    requesterUserId = currentUser?.id,
                    requesterEmail = currentUser?.email,
                )
            if (result.isSuccess) {
                val list = repository.getParticipants(tripId).map { it.toTripParticipant() }
                _uiState.update {
                    it.copy(
                        participants = list,
                        isAddModalOpen = false,
                        successMessage = "Viajante adicionado com sucesso!",
                        errorMessage = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        errorMessage = result.exceptionOrNull()?.message ?: "Erro ao adicionar participante."
                    )
                }
            }
        }
    }

    private fun updateParticipant(participant: TripParticipant) {
        val tripId = _uiState.value.tripId
        val trip = repository.getTrip(tripId)
        val currentUser = userRepository.currentUser.value
        val isCreator = participant.isCreator || (trip != null && trip.isCreator(participant.toParticipant()))

        if (isCreator && !participant.isOrganizer) {
            _uiState.update {
                it.copy(
                    errorMessage = "O criador da viagem sempre será o organizador e não pode ter seu papel alterado.",
                    editingParticipant = null,
                )
            }
            return
        }

        val targetInTrip = trip?.participants?.find { it.id == participant.id }
        val isRequesterCreator = trip?.isUserCreator(currentUser?.id) == true
        if (participant.isOrganizer && targetInTrip?.isOrganizer != true && !isRequesterCreator) {
            _uiState.update {
                it.copy(
                    errorMessage = "Apenas o criador da viagem pode definir participantes como organizador.",
                )
            }
            return
        }

        val safeParticipant =
            if (isCreator) {
                participant.copy(isCreator = true, isOrganizer = true, role = "Organizador")
            } else {
                participant
            }
        val domain = safeParticipant.toParticipant()

        viewModelScope.launch {
            val result =
                repository.updateParticipant(
                    tripId = tripId,
                    participant = domain,
                    requesterUserId = currentUser?.id,
                    requesterEmail = currentUser?.email,
                )
            if (result.isSuccess) {
                val updatedTrip = repository.getTrip(tripId)
                val list =
                    repository.getParticipants(tripId).map { p ->
                        val creator = updatedTrip?.isCreator(p) == true || p.isCreator
                        p.toTripParticipant().copy(
                            isCreator = creator,
                            isOrganizer = if (creator) true else p.isOrganizer,
                            role = if (creator) "Organizador" else p.role,
                        )
                    }
                _uiState.update {
                    it.copy(
                        participants = list,
                        editingParticipant = null,
                        successMessage = "Viajante atualizado com sucesso!",
                        errorMessage = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        errorMessage = result.exceptionOrNull()?.message ?: "Erro ao atualizar participante."
                    )
                }
            }
        }
    }

    private fun deleteParticipant(
        participantId: String,
        hasFinancialPending: Boolean
    ) {
        val tripId = _uiState.value.tripId
        val trip = repository.getTrip(tripId)
        val currentUser = userRepository.currentUser.value
        val target = trip?.participants?.find { it.id == participantId }

        if (target != null && trip.isCreator(target)) {
            _uiState.update {
                it.copy(
                    errorMessage = "O criador da viagem não pode ser excluído da viagem.",
                    deletingParticipant = null,
                )
            }
            return
        }

        viewModelScope.launch {
            val result =
                repository.removeParticipant(
                    tripId = tripId,
                    participantId = participantId,
                    requesterUserId = currentUser?.id,
                    requesterEmail = currentUser?.email,
                    hasFinancialPending = hasFinancialPending,
                )
            if (result.isSuccess) {
                val updatedTrip = repository.getTrip(tripId)
                val list =
                    repository.getParticipants(tripId).map { p ->
                        val creator = updatedTrip?.isCreator(p) == true || p.isCreator
                        p.toTripParticipant().copy(
                            isCreator = creator,
                            isOrganizer = if (creator) true else p.isOrganizer,
                            role = if (creator) "Organizador" else p.role,
                        )
                    }
                _uiState.update {
                    it.copy(
                        participants = list,
                        deletingParticipant = null,
                        successMessage = "Viajante removido com sucesso!",
                        errorMessage = null,
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        errorMessage = result.exceptionOrNull()?.message ?: "Erro ao remover participante."
                    )
                }
            }
        }
    }
}
