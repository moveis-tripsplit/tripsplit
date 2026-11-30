package com.imd.tripsplit.data.repository

import com.imd.tripsplit.data.local.LocalDataManager
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.repository.DespesasRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DespesasRepositoryImpl : DespesasRepository {
    override fun observarDespesas(tripId: String): Flow<List<Despesa>> =
        LocalDataManager.observarDespesas(tripId)

    override suspend fun temDespesas(tripId: String): Boolean =
        LocalDataManager.despesas.value.any { it.tripId == tripId }

    override fun observarTotaisPorViagem(): Flow<Map<String, Double>> =
        LocalDataManager.despesas.map { despesas ->
            despesas.groupBy { it.tripId }
                .mapValues { (_, despesasDaViagem) ->
                    despesasDaViagem.sumOf { it.valorTotal }
                }
        }

    override suspend fun buscarPorId(id: String): Despesa? =
        LocalDataManager.buscarDespesaPorId(id)

    override suspend fun adicionar(despesa: Despesa) {
        LocalDataManager.adicionarDespesa(despesa)
    }

    override suspend fun atualizar(despesa: Despesa) {
        LocalDataManager.atualizarDespesa(despesa)
    }

    override suspend fun excluir(id: String) {
        LocalDataManager.excluirDespesa(id)
    }
}