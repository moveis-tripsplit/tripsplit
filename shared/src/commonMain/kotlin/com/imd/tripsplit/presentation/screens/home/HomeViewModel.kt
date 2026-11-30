package com.imd.tripsplit.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripFilter
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.CobrancaRepository
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import com.imd.tripsplit.presentation.state.UiState
import com.imd.tripsplit.presentation.state.mensagemAoCarregar
import com.imd.tripsplit.presentation.state.toUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val tripRepository: TripRepository,
    private val userRepository: UserRepository,
    private val cobrancaRepository: CobrancaRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var carregamento: Job? = null

    /** Andamento da busca no backend, combinado com os dados locais para montar o estado da tela. */
    private val sincronizacao = MutableStateFlow<Sincronizacao>(Sincronizacao.Pendente)

    init {
        carregarViagens()
        observarPendencias()
    }

    /**
     * Mantém na tela as pendências do usuário (cobranças em que ele é a pessoa cobrada),
     * para o aviso aparecer assim que ele entra no aplicativo.
     */
    private fun observarPendencias() {
        viewModelScope.launch {
            combine(tripRepository.trips, userRepository.currentUser, cobrancaRepository.cobrancas) { trips, user, cobrancas ->
                RegrasDeCobranca.pendenciasDoUsuario(user, filterTripsForUser(trips, user), cobrancas)
            }.collect { pendencias ->
                _uiState.update { it.copy(pendencias = pendencias) }
            }
        }
    }

    /**
     * Carrega (ou recarrega) as viagens do usuário numa corrotina do [viewModelScope]:
     * busca os dados no backend e exibe os salvos no aparelho.
     *
     * - Com dados no aparelho, a lista aparece mesmo se o backend falhar, com um aviso da falha.
     * - Sem dados no aparelho, a falha vira o estado de erro, com uma mensagem por tipo de falha.
     *
     * Também é usada pelas ações "Tentar de novo".
     */
    fun carregarViagens() {
        carregamento?.cancel()
        sincronizacao.value = Sincronizacao.Pendente
        _uiState.update { it.copy(viagens = UiState.Carregando, avisoDeRede = null) }

        carregamento =
            viewModelScope.launch {
                // As cobranças vêm do backend junto com as viagens; se falhar, ficam as salvas no
                // aparelho e o aviso de rede das viagens já informa o problema.
                launch { cobrancaRepository.atualizar() }

                launch {
                    sincronizacao.value =
                        tripRepository.refreshTrips().fold(
                            onSuccess = { Sincronizacao.Concluida },
                            onFailure = { Sincronizacao.Falhou(it) },
                        )
                }

                combine(tripRepository.trips, userRepository.currentUser, sincronizacao) { allTrips, user, sync ->
                    estadoDaTela(filterTripsForUser(allTrips, user), sync)
                }.catch { erro ->
                    emit(UiState.Erro(erro.message ?: "Não foi possível carregar suas viagens.") to null)
                }.collect { (viagens, aviso) ->
                    _uiState.update { it.copy(viagens = viagens, avisoDeRede = aviso) }
                }
            }
    }

    private fun estadoDaTela(
        viagens: List<Trip>,
        sync: Sincronizacao,
    ): Pair<UiState<List<Trip>>, String?> {
        val falha = (sync as? Sincronizacao.Falhou)?.erro
        return when {
            viagens.isNotEmpty() -> viagens.toUiState() to falha?.let(::mensagemAoCarregar)
            falha != null -> UiState.Erro(mensagemAoCarregar(falha)) to null
            sync == Sincronizacao.Pendente -> UiState.Carregando to null
            else -> UiState.Vazio to null
        }
    }

    private sealed interface Sincronizacao {
        data object Pendente : Sincronizacao

        data object Concluida : Sincronizacao

        data class Falhou(
            val erro: Throwable,
        ) : Sincronizacao
    }

    fun onFilterSelected(filter: TripFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onShowTripSummary(trip: Trip) {
        _uiState.update { it.copy(summaryTrip = trip) }
    }

    fun onDismissTripSummary() {
        _uiState.update { it.copy(summaryTrip = null) }
    }

    private fun filterTripsForUser(
        allTrips: List<Trip>,
        user: User?,
    ): List<Trip> {
        if (user == null) return allTrips

        val uid = user.id
        val uEmail = user.email.trim()

        return allTrips.filter { trip ->
            trip.userId == uid ||
                trip.userId.isBlank() ||
                trip.participants.any { p ->
                    (p.userId != null && p.userId == uid) ||
                        (
                            !p.email.isNullOrBlank() &&
                                p.email.trim().equals(
                                    uEmail,
                                    ignoreCase = true
                                )
                        )
                }
        }
    }
}
