package com.imd.tripsplit.presentation.screens.home.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.StatusCobranca
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.TripStatus
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.CobrancaRepository
import com.imd.tripsplit.domain.repository.DespesasRepository
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import com.imd.tripsplit.domain.validation.activityDateError
import com.imd.tripsplit.domain.validation.tripDateRange
import com.imd.tripsplit.presentation.mapper.toParticipant
import com.imd.tripsplit.presentation.mapper.toUiState
import com.imd.tripsplit.presentation.state.mensagemAoSalvar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class CreateTripViewModel(
    private val tripRepository: TripRepository,
    private val userRepository: UserRepository,
    private val despesasRepository: DespesasRepository,
    private val cobrancaRepository: CobrancaRepository,
    tripId: String? = null,
) : ViewModel() {
    private val editingTrip: Trip? = tripId?.let { tripRepository.getTrip(it) }

    private val _uiState =
        MutableStateFlow(
            CreateTripScreenState(
                form =
                    editingTrip?.toUiState()
                        ?: CreateTripUiState(participants = initialParticipants(userRepository.currentUser.value)),
                editingTripId = editingTrip?.id,
            ).withUser(userRepository.currentUser.value),
        )
    val uiState: StateFlow<CreateTripScreenState> = _uiState.asStateFlow()

    /** IDs de atividades remotas removidas que ainda precisam ser excluídas no servidor. */
    private val pendingRemoteDeletions = mutableSetOf<String>()

    /** IDs de atividades criadas/alteradas que ainda precisam ser enviadas ao servidor. */
    private val changedActivityIds = mutableSetOf<String>()

    init {
        val despesasFlow =
            if (tripId != null) {
                despesasRepository.observarDespesas(tripId)
            } else {
                flowOf<List<Despesa>>(emptyList())
            }

        viewModelScope.launch {
            combine(userRepository.currentUser, despesasFlow) { user, despesas -> user to despesas }
                .collect { (user, despesas) ->
                    val organizerIds = organizerParticipantIds(user?.id)
                    _uiState.update { current ->
                        current.withUser(user).copy(
                            totalGastos = despesas.sumOf { it.valorTotal },
                            totalPagoOrganizador =
                                despesas
                                    .filter { despesa ->
                                        despesa.pagadorId != null &&
                                            despesa.pagadorId in organizerIds
                                    }
                                    .sumOf { it.valorTotal },
                        )
                    }
                }
        }

        if (tripId != null) observarPendencias(tripId)
    }

    // ------------------------------------------------------------------
    // Cobranças (CU06 - Cobrar dívida)
    // ------------------------------------------------------------------

    /** Ao entrar na viagem, busca as cobranças e mantém as pendências do usuário nesta viagem. */
    private fun observarPendencias(tripId: String) {
        viewModelScope.launch { cobrancaRepository.atualizar() }
        viewModelScope.launch {
            combine(tripRepository.trips, userRepository.currentUser, cobrancaRepository.cobrancas) { trips, user, cobrancas ->
                RegrasDeCobranca
                    .pendenciasDoUsuario(user, trips, cobrancas)
                    .filter { it.cobranca.tripId == tripId }
            }.collect { pendencias ->
                _uiState.update { it.copy(minhasPendencias = pendencias) }
            }
        }
    }

    /** A pessoa cobrada informa que pagou; o responsável ainda precisa confirmar o recebimento. */
    fun informarPagamento(cobrancaId: String) {
        val cobranca = cobrancaRepository.cobrancas.value.find { it.id == cobrancaId } ?: return
        if (cobranca.status != StatusCobranca.PENDENTE) return
        viewModelScope.launch {
            cobrancaRepository.salvar(cobranca.copy(status = StatusCobranca.AGUARDANDO_CONFIRMACAO))
        }
    }

    // ------------------------------------------------------------------
    // Eventos do formulário
    // ------------------------------------------------------------------

    fun onAction(action: CreateTripAction) {
        updateForm { it.reduce(action) }
    }

    fun onRetryLoadActivities() {
        _uiState.update { it.copy(activityLoadError = null) }
    }

    // ------------------------------------------------------------------
    // Atividades
    // ------------------------------------------------------------------

    fun onActivityConfirmed(activity: TripActivity) {
        val action =
            if (_uiState.value.form.editingActivityId == null) {
                CreateTripAction.AddActivity(activity)
            } else {
                CreateTripAction.UpdateActivity(activity)
            }

        changedActivityIds.add(activity.id)
        onAction(action)
    }

    fun onConfirmRemoveActivity(activity: TripActivity) {
        changedActivityIds.remove(activity.id)
        activity.remoteId?.let { remoteId -> pendingRemoteDeletions.add(remoteId) }
        onAction(CreateTripAction.RemoveActivity(activity.id))
    }

    // ------------------------------------------------------------------
    // Participantes
    // ------------------------------------------------------------------

    /** Procura um usuário cadastrado pelo e-mail (usado pelo diálogo de adicionar viajante). */
    fun findUserByEmail(email: String): User? = tripRepository.findUserByEmail(email)

    fun onDismissAddParticipant() {
        if (!_uiState.value.isSavingParticipant) onAction(CreateTripAction.CloseAddParticipantModal)
    }

    fun onDismissEditParticipant() {
        if (!_uiState.value.isSavingParticipant) onAction(CreateTripAction.CloseEditParticipantModal)
    }

    fun onDismissDeleteParticipant() {
        if (!_uiState.value.isSavingParticipant) onAction(CreateTripAction.CloseDeleteParticipantModal)
    }

    fun addParticipant(participant: TripParticipant) {
        applyParticipantChange(CreateTripAction.AddParticipant(participant)) { trip ->
            val user = userRepository.currentUser.value
            tripRepository.addParticipant(
                tripId = trip.id,
                participant = participant.toParticipant(),
                requesterUserId = user?.id,
                requesterEmail = user?.email,
            )
        }
    }

    fun updateParticipant(participant: TripParticipant) {
        applyParticipantChange(CreateTripAction.UpdateParticipant(participant)) { trip ->
            val user = userRepository.currentUser.value
            tripRepository.updateParticipant(
                tripId = trip.id,
                participant = participant.toParticipant(),
                requesterUserId = user?.id,
                requesterEmail = user?.email,
            )
        }
    }

    fun deleteParticipant(participantId: String) {
        applyParticipantChange(CreateTripAction.ConfirmDeleteParticipant(participantId)) { trip ->
            val user = userRepository.currentUser.value
            tripRepository.removeParticipant(
                tripId = trip.id,
                participantId = participantId,
                requesterUserId = user?.id,
                requesterEmail = user?.email,
            )
        }
    }

    fun onDismissParticipantSaveError() {
        _uiState.update { it.copy(participantSaveError = null) }
    }

    // ------------------------------------------------------------------
    // Salvamento da viagem
    // ------------------------------------------------------------------

    fun onDismissTripDateSaveError() {
        _uiState.update { it.copy(tripDateSaveError = null) }
    }

    fun onRetryActivitySync() {
        val savedId = _uiState.value.locallySavedTripId ?: return
        _uiState.update { it.copy(activitySyncError = null) }
        finishTripSave(savedId)
    }

    fun onCompletedTripHandled() {
        _uiState.update { it.copy(completedTripId = null) }
    }

    /**
     * Valida e salva a viagem. [onNotAllowed] é chamado quando o usuário está editando
     * uma viagem da qual não é o criador (nesse caso a tela apenas volta).
     */
    fun submit(onNotAllowed: () -> Unit) {
        val screen = _uiState.value
        if (screen.isSavingTrip || screen.isSavingParticipant || screen.activitySyncError != null) return

        if (editingTrip != null && !screen.isUserCreator) {
            onNotAllowed()
            return
        }

        val state = screen.form
        val period = tripDateRange(state.startDate, state.endDate)

        if (period == null) {
            _uiState.update { it.copy(tripDateSaveError = "Confira as datas de início e término da viagem.") }
            return
        }

        for (activity in state.activities) {
            val error = activityDateError(activity.dateHour, period)

            if (error != null) {
                _uiState.update { it.copy(tripDateSaveError = "Confira a atividade “${activity.title}”. $error") }
                return
            }
        }

        if (editingTrip != null) {
            saveExistingTrip(editingTrip, state)
        } else {
            saveNewTrip(state)
        }
    }

    private fun saveExistingTrip(
        editingTrip: Trip,
        state: CreateTripUiState,
    ) {
        val currentUser = userRepository.currentUser.value
        val latestTrip = tripRepository.getTrip(editingTrip.id) ?: editingTrip
        val presentIds = state.activities.map { it.id }.toSet()

        val updateResult =
            tripRepository.updateTrip(
                latestTrip.copy(
                    title = state.title.trim(),
                    description = state.description.trim(),
                    startDate = state.startDate,
                    endDate = state.endDate,
                    participants =
                        state.participants.map { p ->
                            val isCreator =
                                p.isCreator ||
                                    (
                                        editingTrip.userId.isNotBlank() &&
                                            (
                                                p.userId == editingTrip.userId ||
                                                    p.id == editingTrip.userId
                                            )
                                    )

                            p.toParticipant().copy(
                                isCreator = isCreator,
                                isOrganizer = if (isCreator) true else p.isOrganizer,
                                role = if (isCreator) "Organizador" else p.role,
                            )
                        },
                    activities = state.activities,
                    pendingActivityUpsertIds =
                        (latestTrip.pendingActivityUpsertIds + changedActivityIds)
                            .distinct()
                            .filter { it in presentIds },
                    pendingActivityDeleteIds =
                        (latestTrip.pendingActivityDeleteIds + pendingRemoteDeletions)
                            .distinct(),
                ),
                requesterUserId = currentUser?.id,
                requesterEmail = currentUser?.email,
            )

        updateResult
            .onSuccess {
                finishTripSave(it.id)
            }
            .onFailure { error ->
                _uiState.update {
                    it.copy(tripDateSaveError = error.message ?: "Não foi possível salvar a viagem.")
                }
            }
    }

    private fun saveNewTrip(state: CreateTripUiState) {
        val current = userRepository.currentUser.value
        val newCurrentUserId = current?.id ?: ""

        val defaultParticipants =
            state.participants.map { p ->
                val isCreator =
                    p.isCreator ||
                        (
                            newCurrentUserId.isNotBlank() &&
                                (
                                    p.userId == newCurrentUserId ||
                                        p.id == newCurrentUserId
                                )
                        )

                p.toParticipant().copy(
                    isCreator = isCreator,
                    isOrganizer = if (isCreator) true else p.isOrganizer,
                    role = if (isCreator) "Organizador" else p.role,
                )
            }.let { list ->
                if (
                    current != null &&
                    list.none {
                        it.isCreator ||
                            (
                                newCurrentUserId.isNotBlank() &&
                                    (
                                        it.userId == newCurrentUserId ||
                                            it.id == newCurrentUserId
                                    )
                            )
                    }
                ) {
                    listOf(
                        Participant(
                            id = current.id,
                            name = current.name,
                            role = "Organizador",
                            isOrganizer = true,
                            email = current.email,
                            userId = current.id,
                            hasAccount = true,
                            isCreator = true,
                        ),
                    ) + list
                } else {
                    list
                }
            }

        val trip =
            Trip(
                id = "trip-${Random.nextInt(1000, 9999)}",
                userId = newCurrentUserId,
                title = state.title.trim(),
                description = state.description.trim(),
                destination = state.title.trim(),
                status = TripStatus.UPCOMING,
                totalAmount = state.activities.sumOf { it.estimatedCost ?: 0.0 },
                myBalance = 0.0,
                startDate = state.startDate,
                endDate = state.endDate,
                participants = defaultParticipants,
                activities = state.activities,
                pendingActivityUpsertIds =
                    state.activities.map { it.id }.distinct(),
            )

        tripRepository.addTrip(trip)
        finishTripSave(trip.id)
    }

    private fun finishTripSave(savedTripId: String) {
        _uiState.update { it.copy(isSavingTrip = true, locallySavedTripId = savedTripId) }

        viewModelScope.launch {
            try {
                val currentUser = userRepository.currentUser.value
                val result =
                    tripRepository.syncPendingActivities(
                        tripId = savedTripId,
                        requesterUserId = currentUser?.id,
                        requesterEmail = currentUser?.email,
                    )

                if (result.isSuccess) {
                    _uiState.update { it.copy(completedTripId = savedTripId) }
                } else {
                    // Os dados do formulário continuam na tela; o aviso depende do tipo de falha.
                    val erro = result.exceptionOrNull() ?: IllegalStateException()
                    _uiState.update { it.copy(activitySyncError = mensagemAoSalvar(erro)) }
                }
            } finally {
                _uiState.update { it.copy(isSavingTrip = false) }
            }
        }
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    private fun applyParticipantChange(
        action: CreateTripAction,
        persist: suspend (Trip) -> Result<*>,
    ) {
        if (_uiState.value.isSavingParticipant) return

        val nextForm = _uiState.value.form.reduce(action)

        if (editingTrip == null || nextForm.participantErrorMessage != null) {
            updateForm { nextForm }
            return
        }

        _uiState.update { it.copy(isSavingParticipant = true) }

        viewModelScope.launch {
            try {
                persist(editingTrip)
                    .onSuccess {
                        updateForm { it.reduce(action) }
                    }
                    .onFailure { error ->
                        _uiState.update {
                            it.copy(
                                participantSaveError =
                                    error.message
                                        ?: "Não foi possível salvar a alteração do participante.",
                            )
                        }
                    }
            } finally {
                _uiState.update { it.copy(isSavingParticipant = false) }
            }
        }
    }

    /**
     * Atualiza o formulário e aplica as regras de permissão: apenas o criador pode
     * adicionar participantes e apenas organizadores podem editar/excluir participantes.
     */
    private fun updateForm(transform: (CreateTripUiState) -> CreateTripUiState) {
        _uiState.update { screen ->
            screen.copy(form = enforcePermissions(transform(screen.form), screen))
        }
    }

    private fun enforcePermissions(
        form: CreateTripUiState,
        screen: CreateTripScreenState,
    ): CreateTripUiState {
        var result = form
        if (result.showAddParticipantModal && !screen.isUserCreator) {
            result =
                result.copy(
                    showAddParticipantModal = false,
                    participantErrorMessage = "Apenas o criador da viagem pode adicionar participantes.",
                )
        }
        if (result.editingParticipant != null && !screen.isUserOrganizer) {
            result =
                result.copy(
                    editingParticipant = null,
                    participantErrorMessage =
                        "Participantes não têm permissão para editar participantes. Apenas organizadores têm essa permissão.",
                )
        }
        if (result.deletingParticipant != null && !screen.isUserOrganizer) {
            result =
                result.copy(
                    deletingParticipant = null,
                    participantErrorMessage = "Apenas organizadores podem excluir participantes da viagem.",
                )
        }
        return result
    }

    fun solicitarExclusaoDaViagem() {
        viewModelScope.launch {
            validarExclusaoDaViagem().fold(
                onSuccess = { viagem ->
                    _uiState.update {
                        it.copy(
                            viagemParaExcluir = viagem.title,
                            erroAoExcluirViagem = null,
                        )
                    }
                },
                onFailure = { erro ->
                    _uiState.update {
                        it.copy(
                            viagemParaExcluir = null,
                            erroAoExcluirViagem =
                                erro.message ?: "Não foi possível verificar a viagem.",
                        )
                    }
                },
            )
        }
    }

    fun fecharAvisoDeExclusao() {
        _uiState.update {
            it.copy(viagemParaExcluir = null, erroAoExcluirViagem = null)
        }
    }

    fun confirmarExclusaoDaViagem() {
        val estado = _uiState.value
        val tripId = estado.editingTripId ?: return
        if (estado.viagemParaExcluir == null) return

        fecharAvisoDeExclusao()

        tripRepository.excluirViagem(tripId).fold(
            onSuccess = {
                _uiState.update { it.copy(viagemExcluida = true) }
            },
            onFailure = { erro ->
                _uiState.update {
                    it.copy(
                        erroAoExcluirViagem =
                            erro.message ?: "Não foi possível excluir a viagem.",
                    )
                }
            },
        )
    }

    fun marcarExclusaoComoTratada() {
        _uiState.update { it.copy(viagemExcluida = false) }
    }

    private suspend fun validarExclusaoDaViagem(): Result<Trip> {
        val tripId =
            _uiState.value.editingTripId
                ?: return Result.failure(
                    IllegalStateException("Salve a viagem antes de tentar excluí-la."),
                )

        val viagem =
            tripRepository.getTrip(tripId)
                ?: return Result.failure(
                    IllegalStateException("Viagem não encontrada."),
                )

        val usuario = userRepository.currentUser.value
        if (usuario == null || !viagem.isUserOrganizer(usuario.id, usuario.email)) {
            return Result.failure(
                IllegalStateException(
                    "Apenas o criador ou um organizador pode excluir esta viagem.",
                ),
            )
        }

        if (despesasRepository.temDespesas(tripId)) {
            return Result.failure(
                IllegalStateException(
                    "Esta viagem tem despesas cadastradas. " +
                        "Remova as despesas antes de excluir a viagem.",
                ),
            )
        }

        return Result.success(viagem)
    }

    private fun CreateTripScreenState.withUser(user: User?): CreateTripScreenState {
        val updated =
            copy(
                currentUserId = user?.id,
                isUserCreator = editingTrip == null || editingTrip.isUserCreator(user?.id, user?.email),
                isUserOrganizer = editingTrip == null || editingTrip.isUserOrganizer(user?.id, user?.email),
            )
        return updated.copy(form = enforcePermissions(updated.form, updated))
    }

    private fun organizerParticipantIds(currentUserId: String?): Set<String> =
        editingTrip?.participants
            .orEmpty()
            .filter { participant ->
                participant.isOrganizer ||
                    participant.isCreator ||
                    (
                        currentUserId != null &&
                            (
                                participant.userId == currentUserId ||
                                    participant.id == currentUserId
                            )
                    )
            }
            .map { it.id }
            .toSet()

    private companion object {
        fun initialParticipants(current: User?): List<TripParticipant> =
            if (current != null) {
                listOf(
                    TripParticipant(
                        id = current.id,
                        name = current.name,
                        initials =
                            current.name
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .map { it.first().uppercase() }
                                .take(2)
                                .joinToString("")
                                .ifEmpty { "O" },
                        role = "Organizador",
                        isOrganizer = true,
                        hasAccount = true,
                        email = current.email,
                        userId = current.id,
                        isCreator = true,
                    ),
                )
            } else {
                emptyList()
            }
    }
}
