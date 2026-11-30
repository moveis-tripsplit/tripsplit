package com.imd.tripsplit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.domain.error.FalhaDeRede
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripStatus
import com.imd.tripsplit.fakes.FakeCobrancaRepository
import com.imd.tripsplit.fakes.FakeDespesasRepository
import com.imd.tripsplit.fakes.FakeTripRepository
import com.imd.tripsplit.fakes.FakeUserRepository
import com.imd.tripsplit.presentation.screens.home.HomeViewModel
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripAction
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripViewModel
import com.imd.tripsplit.presentation.state.UiState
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
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Testa, com dublês de repositório, que cada falha de rede leva a uma mensagem própria
 * e que os dados continuam na tela quando o backend falha.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FalhaDeRedeViewModelTest {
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

    private val viagemLocal =
        Trip(
            id = "trip-local",
            title = "Viagem salva no aparelho",
            destination = "Natal",
            status = TripStatus.UPCOMING,
            totalAmount = 0.0,
            myBalance = 0.0,
            startDate = "12/02/2027",
            endDate = "14/02/2027",
        )

    private fun homeCom(
        falha: Throwable?,
        viagens: List<Trip> = emptyList(),
    ): HomeViewModel {
        val repository =
            FakeTripRepository(viagens).apply {
                refreshResult = falha?.let { Result.failure(it) }
            }
        return track(HomeViewModel(repository, FakeUserRepository(), FakeDespesasRepository(), FakeCobrancaRepository()))
    }

    // --- HOME: CARREGAR ---

    @Test
    fun semConexaoComDadosLocaisMantemAListaEMostraAviso() {
        val state = homeCom(FalhaDeRede.SemConexao(), listOf(viagemLocal)).uiState.value

        assertEquals(listOf(viagemLocal), assertIs<UiState.Sucesso<List<Trip>>>(state.viagens).dados)
        assertTrue(state.avisoDeRede.orEmpty().contains("Sem conexão"))
    }

    @Test
    fun backendParadoEResposta500MostramMensagensDiferentes() {
        val semConexao = homeCom(FalhaDeRede.SemConexao(), listOf(viagemLocal)).uiState.value.avisoDeRede
        val erro500 = homeCom(FalhaDeRede.RespostaInvalida(statusCode = 500), listOf(viagemLocal)).uiState.value.avisoDeRede

        assertNotNull(semConexao)
        assertNotNull(erro500)
        assertNotEquals(semConexao, erro500)
        assertTrue(erro500.contains("HTTP 500"))
    }

    @Test
    fun semDadosLocaisCadaFalhaViraEstadoDeErroComMensagemPropria() {
        val semConexao = homeCom(FalhaDeRede.SemConexao()).uiState.value.viagens
        val respostaInvalida = homeCom(FalhaDeRede.RespostaInvalida()).uiState.value.viagens

        val mensagemSemConexao = assertIs<UiState.Erro>(semConexao).mensagem
        val mensagemRespostaInvalida = assertIs<UiState.Erro>(respostaInvalida).mensagem
        assertTrue(mensagemSemConexao.contains("Sem conexão"))
        assertTrue(mensagemRespostaInvalida.contains("resposta inválida"))
    }

    @Test
    fun backendRespondendoNaoMostraAviso() {
        val state = homeCom(falha = null, viagens = listOf(viagemLocal)).uiState.value

        assertIs<UiState.Sucesso<List<Trip>>>(state.viagens)
        assertNull(state.avisoDeRede)
    }

    @Test
    fun semDadosEBackendRespondendoMostraEstadoVazio() {
        assertEquals(UiState.Vazio, homeCom(falha = null).uiState.value.viagens)
    }

    @Test
    fun tentarDeNovoComBackendDeVoltaRemoveOAviso() {
        val repository =
            FakeTripRepository(listOf(viagemLocal)).apply {
                refreshResult = Result.failure(FalhaDeRede.SemConexao())
            }
        val viewModel = track(HomeViewModel(repository, FakeUserRepository(), FakeDespesasRepository(), FakeCobrancaRepository()))
        assertNotNull(viewModel.uiState.value.avisoDeRede)

        repository.refreshResult = null
        viewModel.carregarViagens()

        assertNull(viewModel.uiState.value.avisoDeRede)
        assertEquals(2, repository.refreshCalls)
    }

    // --- CRIAR VIAGEM: SALVAR ---

    private fun salvarViagemCom(falha: Throwable): CreateTripViewModel {
        val repository = FakeTripRepository().apply { syncResult = Result.failure(falha) }
        val viewModel = track(CreateTripViewModel(repository, FakeUserRepository(), FakeDespesasRepository(), FakeCobrancaRepository()))
        viewModel.onAction(CreateTripAction.UpdateTitle("Recife"))
        viewModel.onAction(CreateTripAction.UpdateStartDate("01/03/2027"))
        viewModel.onAction(CreateTripAction.UpdateEndDate("05/03/2027"))
        viewModel.submit(onNotAllowed = {})
        return viewModel
    }

    @Test
    fun salvarSemConexaoMantemOsDadosNaTelaEMostraAviso() {
        val state = salvarViagemCom(FalhaDeRede.SemConexao()).uiState.value

        assertEquals("Recife", state.form.title)
        assertEquals("01/03/2027", state.form.startDate)
        assertTrue(state.activitySyncError.orEmpty().contains("não há conexão"))
        assertNull(state.completedTripId)
        assertEquals(false, state.isSavingTrip)
    }

    @Test
    fun salvarComResposta500MostraAvisoDiferenteDeSemConexao() {
        val semConexao = salvarViagemCom(FalhaDeRede.SemConexao()).uiState.value.activitySyncError
        val erro500 = salvarViagemCom(FalhaDeRede.RespostaInvalida(statusCode = 500)).uiState.value

        assertEquals("Recife", erro500.form.title)
        assertTrue(erro500.activitySyncError.orEmpty().contains("HTTP 500"))
        assertNotEquals(semConexao, erro500.activitySyncError)
    }
}
