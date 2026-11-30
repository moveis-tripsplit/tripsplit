package com.imd.tripsplit.presentation.screens.home.trip.despesas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.cobranca.CalculoDeAcertos
import com.imd.tripsplit.domain.cobranca.CobrancaNaoPermitida
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.domain.cobranca.participanteDoUsuario
import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.PagamentoDespesa
import com.imd.tripsplit.domain.model.StatusCobranca
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.CobrancaRepository
import com.imd.tripsplit.domain.repository.DespesasRepository
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import com.imd.tripsplit.presentation.cobranca.mensagemParaCompartilhar
import com.imd.tripsplit.presentation.cobranca.textoDoImpedimento
import com.imd.tripsplit.presentation.components.toBrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Clock

class TelaDeAcertosViewModel(
    private val tripId: String,
    private val despesaId: String,
    private val despesasRepository: DespesasRepository,
    tripRepository: TripRepository,
    private val userRepository: UserRepository,
    private val cobrancaRepository: CobrancaRepository,
    /** Relógio em milissegundos desde 1970; substituído nos testes. */
    private val relogio: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : ViewModel() {
    private val _uiState = MutableStateFlow(TelaDeAcertosUiState())
    val uiState: StateFlow<TelaDeAcertosUiState> = _uiState.asStateFlow()

    private var trip: Trip? = null

    init {
        // Busca as cobranças para o responsável ver quem já informou o pagamento.
        viewModelScope.launch { cobrancaRepository.atualizar() }

        viewModelScope.launch {
            combine(
                tripRepository.trips,
                despesasRepository.observarDespesas(tripId),
                userRepository.currentUser,
                cobrancaRepository.cobrancas,
            ) { trips, despesas, user, cobrancas ->
                Dados(trips.find { it.id == tripId }, despesas.find { it.id == despesaId }, user, cobrancas)
            }.collect { dados ->
                trip = dados.trip
                _uiState.update { estadoCom(it, dados) }
            }
        }
    }

    private data class Dados(
        val trip: Trip?,
        val despesa: Despesa?,
        val user: User?,
        val cobrancas: List<Cobranca>,
    )

    private fun estadoCom(
        atual: TelaDeAcertosUiState,
        dados: Dados,
    ): TelaDeAcertosUiState {
        val despesa = dados.despesa
        val participantes = dados.trip?.participants.orEmpty()
        val eu = dados.trip?.participanteDoUsuario(dados.user?.id, dados.user?.email)
        val agora = relogio()

        val estados =
            despesa?.participantesIds.orEmpty().filter { it != despesa?.pagadorId }.associateWith { devedorId ->
                val devedor = participantes.find { it.id == devedorId }
                val responsavel = participantes.find { it.id == despesa?.pagadorId }
                EstadoDaCobranca(
                    cobranca = dados.cobrancas.find { it.id == Cobranca.idPara(despesaId, devedorId) },
                    impedimento =
                        despesa?.let {
                            RegrasDeCobranca.impedimentoParaCobrar(it, eu?.id, devedorId, dados.cobrancas, agora)
                        },
                    textoParaCompartilhar =
                        mensagemParaCompartilhar(
                            nomeDevedor = devedor?.name ?: "tudo bem",
                            nomeResponsavel = responsavel?.name.orEmpty(),
                            tituloViagem = dados.trip?.title.orEmpty(),
                            descricao = despesa?.descricao.orEmpty(),
                            valor = despesa?.let { CalculoDeAcertos.pendenteCentavos(it, devedorId) / 100.0 } ?: 0.0,
                            pix = responsavel?.contactOrPix,
                        ),
                    agora = agora,
                )
            }

        return atual.copy(
            despesa = despesa,
            participantes = participantes,
            souResponsavel = eu != null && eu.id == despesa?.pagadorId,
            cobrancas = estados,
        )
    }

    /**
     * Registra pagamentos manuais na despesa. Se a pendência de alguém cobrado foi quitada,
     * a cobrança passa a paga e o aviso some para essa pessoa.
     */
    fun atualizarDespesa(despesa: Despesa) {
        viewModelScope.launch {
            despesasRepository.atualizar(despesa)
            RegrasDeCobranca
                .cobrancasQuitadas(despesa, cobrancaRepository.cobrancas.value)
                .forEach { cobrancaRepository.salvar(it) }
        }
    }

    /** O responsável cobra o participante: a pessoa passa a ver o aviso ao entrar no aplicativo. */
    fun cobrar(devedorId: String) {
        val despesa = _uiState.value.despesa ?: return
        val eu = trip?.participanteDoUsuario(userRepository.currentUser.value?.id, userRepository.currentUser.value?.email)
        val agora = relogio()

        RegrasDeCobranca
            .cobrar(despesa, eu?.id, devedorId, cobrancaRepository.cobrancas.value, agora)
            .onSuccess { cobranca ->
                viewModelScope.launch {
                    val nome = nomeDe(devedorId)
                    val mensagem =
                        cobrancaRepository.salvar(cobranca).fold(
                            onSuccess = { "Cobrança de ${cobranca.valor.toBrl()} enviada para $nome." },
                            onFailure = { "Cobrança salva no aparelho. Ela será enviada para $nome quando a conexão voltar." },
                        )
                    _uiState.update { it.copy(mensagem = mensagem) }
                }
            }.onFailure { erro ->
                val impedimento = (erro as? CobrancaNaoPermitida)?.impedimento
                val mensagem = impedimento?.let { textoDoImpedimento(it, agora) } ?: "Não foi possível cobrar."
                _uiState.update { it.copy(mensagem = mensagem) }
            }
    }

    /**
     * O responsável confirma que recebeu: o valor informado entra nos pagamentos da despesa
     * (limitado ao que ainda falta) e a cobrança fica paga.
     */
    fun confirmarRecebimento(devedorId: String) {
        val despesa = _uiState.value.despesa ?: return
        val cobranca = _uiState.value.cobrancas[devedorId]?.cobranca ?: return
        if (cobranca.status != StatusCobranca.AGUARDANDO_CONFIRMACAO) return

        val centavos = minOf(CalculoDeAcertos.paraCentavos(cobranca.valor), CalculoDeAcertos.pendenteCentavos(despesa, devedorId))
        viewModelScope.launch {
            if (centavos > 0L) {
                val pagamento = PagamentoDespesa(id = Random.nextLong().toString(), participanteId = devedorId, valor = centavos / 100.0)
                despesasRepository.atualizar(despesa.copy(pagamentos = despesa.pagamentos + pagamento))
            }
            cobrancaRepository.salvar(cobranca.copy(status = StatusCobranca.PAGA))
            _uiState.update { it.copy(mensagem = "Recebimento de ${nomeDe(devedorId)} confirmado.") }
        }
    }

    /** O responsável não recebeu o valor: a cobrança volta a ficar pendente para a pessoa. */
    fun recusarPagamento(devedorId: String) {
        val cobranca = _uiState.value.cobrancas[devedorId]?.cobranca ?: return
        if (cobranca.status != StatusCobranca.AGUARDANDO_CONFIRMACAO) return

        viewModelScope.launch {
            cobrancaRepository.salvar(cobranca.copy(status = StatusCobranca.PENDENTE))
            _uiState.update { it.copy(mensagem = "A cobrança de ${nomeDe(devedorId)} voltou a ficar pendente.") }
        }
    }

    fun onMensagemExibida() {
        _uiState.update { it.copy(mensagem = null) }
    }

    private fun nomeDe(participanteId: String): String = _uiState.value.participantes.find { it.id == participanteId }?.name ?: "a pessoa"
}
