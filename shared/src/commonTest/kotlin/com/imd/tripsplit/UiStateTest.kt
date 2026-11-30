package com.imd.tripsplit

import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripFilter
import com.imd.tripsplit.domain.model.TripStatus
import com.imd.tripsplit.presentation.screens.home.filteredBy
import com.imd.tripsplit.presentation.state.UiState
import com.imd.tripsplit.presentation.state.toUiState
import kotlin.test.Test
import kotlin.test.assertEquals

class UiStateTest {
    private fun trip(
        id: String,
        status: TripStatus,
    ) = Trip(
        id = id,
        title = "Viagem $id",
        destination = "Destino",
        status = status,
        totalAmount = 0.0,
        myBalance = 0.0,
        startDate = "01/01/2027",
        endDate = "02/01/2027",
    )

    /** Descreve o estado com um `when` sem `else`: deixa de compilar se surgir um quinto estado. */
    private fun descrever(estado: UiState<List<Trip>>): String =
        when (estado) {
            UiState.Carregando -> "carregando"
            UiState.Vazio -> "vazio"
            is UiState.Sucesso -> "sucesso:${estado.dados.size}"
            is UiState.Erro -> "erro:${estado.mensagem}"
        }

    @Test
    fun listaVaziaViraEstadoVazio() {
        assertEquals(UiState.Vazio, emptyList<Trip>().toUiState())
    }

    @Test
    fun listaComItensViraSucesso() {
        val viagens = listOf(trip("1", TripStatus.UPCOMING))
        assertEquals(UiState.Sucesso(viagens), viagens.toUiState())
    }

    @Test
    fun cadaEstadoTemSuaDescricao() {
        assertEquals("carregando", descrever(UiState.Carregando))
        assertEquals("vazio", descrever(UiState.Vazio))
        assertEquals("sucesso:1", descrever(UiState.Sucesso(listOf(trip("1", TripStatus.ONGOING)))))
        assertEquals("erro:falhou", descrever(UiState.Erro("falhou")))
    }

    @Test
    fun filtroDeStatusMantemApenasViagensDoStatus() {
        val viagens =
            listOf(
                trip("1", TripStatus.ONGOING),
                trip("2", TripStatus.UPCOMING),
                trip("3", TripStatus.FINISHED),
            )

        assertEquals(viagens, viagens.filteredBy(TripFilter.ALL))
        assertEquals(listOf("1"), viagens.filteredBy(TripFilter.ONGOING).map { it.id })
        assertEquals(listOf("2"), viagens.filteredBy(TripFilter.UPCOMING).map { it.id })
        assertEquals(listOf("3"), viagens.filteredBy(TripFilter.FINISHED).map { it.id })
    }
}
