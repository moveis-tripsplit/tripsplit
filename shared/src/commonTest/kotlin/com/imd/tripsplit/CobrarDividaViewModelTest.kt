package com.imd.tripsplit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.domain.error.FalhaDeRede
import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.StatusCobranca
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripStatus
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.fakes.FakeCobrancaRepository
import com.imd.tripsplit.fakes.FakeDespesasRepository
import com.imd.tripsplit.fakes.FakeTripRepository
import com.imd.tripsplit.fakes.FakeUserRepository
import com.imd.tripsplit.presentation.cobranca.mensagemDaPendencia
import com.imd.tripsplit.presentation.screens.home.HomeViewModel
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripViewModel
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeAcertosViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Fluxo do CU06 - Cobrar dívida nos ViewModels: o responsável cobra e a pessoa cobrada vê o aviso. */
@OptIn(ExperimentalCoroutinesApi::class)
class CobrarDividaViewModelTest {
    private val viewModels = mutableListOf<ViewModel>()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
        Dispatchers.resetMain()
    }

    private fun <T : ViewModel> track(viewModel: T): T = viewModel.also { viewModels += it }

    private val ana = User(id = "user-ana", name = "Ana", email = "ana@email.com", password = "")
    private val bruno = User(id = "user-bruno", name = "Bruno", email = "bruno@email.com", password = "")

    private val trip =
        Trip(
            id = "trip-1",
            title = "Praia 2027",
            destination = "Natal",
            status = TripStatus.UPCOMING,
            totalAmount = 100.0,
            myBalance = 0.0,
            startDate = "12/02/2027",
            endDate = "14/02/2027",
            participants =
                listOf(
                    Participant(id = "ana", name = "Ana", userId = "user-ana", hasAccount = true, contactOrPix = "ana@pix.com"),
                    Participant(id = "bruno", name = "Bruno", userId = "user-bruno", hasAccount = true),
                ),
        )

    private val despesa =
        Despesa(
            id = "desp-1",
            tripId = "trip-1",
            descricao = "Passeio de barco",
            valorTotal = 100.0,
            pagadorId = "ana",
            participantesIds = listOf("ana", "bruno"),
            data = "13/02/2027",
        )

    private fun telaDeAcertos(
        usuario: User,
        despesas: FakeDespesasRepository = FakeDespesasRepository(listOf(despesa)),
        cobrancas: FakeCobrancaRepository = FakeCobrancaRepository(),
        agora: Long = 1_000L,
    ) = track(
        TelaDeAcertosViewModel(
            tripId = "trip-1",
            despesaId = "desp-1",
            despesasRepository = despesas,
            tripRepository = FakeTripRepository(listOf(trip)),
            userRepository = FakeUserRepository(usuario),
            cobrancaRepository = cobrancas,
            relogio = { agora },
        ),
    )

    @Test
    fun responsavelCobraEAPessoaFicaComCobrancaPendente() {
        val cobrancas = FakeCobrancaRepository()
        val viewModel = telaDeAcertos(ana, cobrancas = cobrancas)

        assertTrue(viewModel.uiState.value.souResponsavel)
        assertNull(viewModel.uiState.value.cobrancas.getValue("bruno").impedimento)

        viewModel.cobrar("bruno")

        val cobranca = cobrancas.cobrancas.value.single()
        assertEquals("bruno", cobranca.devedorId)
        assertEquals(50.0, cobranca.valor)
        assertEquals(StatusCobranca.PENDENTE, cobranca.status)
        assertEquals("Cobrança de R$ 50,00 enviada para Bruno.", viewModel.uiState.value.mensagem)
        assertIs<RegrasDeCobranca.Impedimento.CobradaRecentemente>(viewModel.uiState.value.cobrancas.getValue("bruno").impedimento)
    }

    @Test
    fun quemNaoPagouADespesaNaoConsegueCobrar() {
        val cobrancas = FakeCobrancaRepository()
        val viewModel = telaDeAcertos(bruno, cobrancas = cobrancas)

        viewModel.cobrar("bruno")

        assertTrue(cobrancas.cobrancas.value.isEmpty())
        assertEquals(false, viewModel.uiState.value.souResponsavel)
        assertEquals("Só quem pagou a despesa pode cobrar.", viewModel.uiState.value.mensagem)
    }

    @Test
    fun cobrancaSemConexaoFicaSalvaNoAparelho() {
        val cobrancas = FakeCobrancaRepository().apply { falhaAoEnviar = FalhaDeRede.SemConexao() }
        val viewModel = telaDeAcertos(ana, cobrancas = cobrancas)

        viewModel.cobrar("bruno")

        assertEquals(1, cobrancas.cobrancas.value.size)
        assertEquals(
            "Cobrança salva no aparelho. Ela será enviada para Bruno quando a conexão voltar.",
            viewModel.uiState.value.mensagem,
        )
    }

    @Test
    fun confirmarRecebimentoRegistraOPagamentoEQuitaACobranca() {
        val aguardando =
            RegrasDeCobranca
                .cobrar(despesa, "ana", "bruno", emptyList(), 0L)
                .getOrThrow()
                .copy(status = StatusCobranca.AGUARDANDO_CONFIRMACAO)
        val despesas = FakeDespesasRepository(listOf(despesa))
        val cobrancas = FakeCobrancaRepository(listOf(aguardando))
        val viewModel = telaDeAcertos(ana, despesas = despesas, cobrancas = cobrancas)

        viewModel.confirmarRecebimento("bruno")

        assertEquals(50.0, despesas.despesas.value.single().pagamentos.single().valor)
        assertEquals(StatusCobranca.PAGA, cobrancas.cobrancas.value.single().status)
    }

    @Test
    fun naoRecebiVoltaACobrancaParaPendente() {
        val aguardando =
            RegrasDeCobranca
                .cobrar(despesa, "ana", "bruno", emptyList(), 0L)
                .getOrThrow()
                .copy(status = StatusCobranca.AGUARDANDO_CONFIRMACAO)
        val despesas = FakeDespesasRepository(listOf(despesa))
        val cobrancas = FakeCobrancaRepository(listOf(aguardando))
        val viewModel = telaDeAcertos(ana, despesas = despesas, cobrancas = cobrancas)

        viewModel.recusarPagamento("bruno")

        assertEquals(StatusCobranca.PENDENTE, cobrancas.cobrancas.value.single().status)
        assertTrue(despesas.despesas.value.single().pagamentos.isEmpty())
    }

    @Test
    fun marcarComoPagoNosAcertosQuitaACobranca() {
        val pendente = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), 0L).getOrThrow()
        val cobrancas = FakeCobrancaRepository(listOf(pendente))
        val viewModel = telaDeAcertos(ana, cobrancas = cobrancas)

        viewModel.atualizarDespesa(
            despesa.copy(pagamentos = listOf(com.imd.tripsplit.domain.model.PagamentoDespesa("p1", "bruno", 50.0))),
        )

        assertEquals(StatusCobranca.PAGA, cobrancas.cobrancas.value.single().status)
    }

    private fun cobrancaParaBruno(status: StatusCobranca = StatusCobranca.PENDENTE): Cobranca = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), 0L).getOrThrow().copy(status = status)

    @Test
    fun pessoaCobradaVeOAvisoNaPaginaInicialAoEntrar() {
        val cobrancas = FakeCobrancaRepository(listOf(cobrancaParaBruno()))
        val viewModel = track(HomeViewModel(FakeTripRepository(listOf(trip)), FakeUserRepository(bruno), FakeDespesasRepository(), cobrancas))

        val pendencia = viewModel.uiState.value.pendencias.single()
        assertEquals(
            "Você tem uma pendência de R$ 50,00 com Ana na viagem Praia 2027, na atividade Passeio de barco.",
            mensagemDaPendencia(pendencia),
        )
        assertEquals(mapOf("trip-1" to 50.0), viewModel.uiState.value.valorAPagarPorViagem)
        assertEquals(1, cobrancas.atualizarCalls)
    }

    @Test
    fun responsavelNaoVeAvisoDaPropriaCobranca() {
        val cobrancas = FakeCobrancaRepository(listOf(cobrancaParaBruno()))
        val viewModel = track(HomeViewModel(FakeTripRepository(listOf(trip)), FakeUserRepository(ana), FakeDespesasRepository(), cobrancas))

        assertTrue(viewModel.uiState.value.pendencias.isEmpty())
    }

    @Test
    fun aoEntrarNaViagemAPessoaVeAPendenciaEInformaOPagamento() {
        val cobrancas = FakeCobrancaRepository(listOf(cobrancaParaBruno()))
        val viewModel =
            track(
                CreateTripViewModel(
                    tripRepository = FakeTripRepository(listOf(trip)),
                    userRepository = FakeUserRepository(bruno),
                    despesasRepository = FakeDespesasRepository(),
                    cobrancaRepository = cobrancas,
                    tripId = "trip-1",
                ),
            )

        val pendencia = viewModel.uiState.value.minhasPendencias.single()
        assertEquals("ana@pix.com", pendencia.pixResponsavel)
        assertEquals(1, cobrancas.atualizarCalls)

        viewModel.informarPagamento(pendencia.cobranca.id)

        assertEquals(StatusCobranca.AGUARDANDO_CONFIRMACAO, cobrancas.cobrancas.value.single().status)
        assertNotNull(viewModel.uiState.value.minhasPendencias.single().takeIf { it.aguardandoConfirmacao })
    }

    @Test
    fun cobrancaPagaSomeDosAvisos() {
        val cobrancas = FakeCobrancaRepository(listOf(cobrancaParaBruno(StatusCobranca.PAGA)))
        val viewModel = track(HomeViewModel(FakeTripRepository(listOf(trip)), FakeUserRepository(bruno), FakeDespesasRepository(), cobrancas))

        assertTrue(viewModel.uiState.value.pendencias.isEmpty())
    }
}
