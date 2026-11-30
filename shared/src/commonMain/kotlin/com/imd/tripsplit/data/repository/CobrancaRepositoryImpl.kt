package com.imd.tripsplit.data.repository

import com.imd.tripsplit.data.local.LocalDataManager
import com.imd.tripsplit.data.remote.CobrancaApiClient
import com.imd.tripsplit.data.remote.dto.toCobranca
import com.imd.tripsplit.data.remote.dto.toDto
import com.imd.tripsplit.data.remote.traduzirFalhaDeRede
import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.repository.CobrancaRepository
import kotlinx.coroutines.flow.StateFlow

/**
 * Cobranças salvas primeiro no aparelho ([LocalDataManager]) e depois enviadas ao backend.
 * As que não puderam ser enviadas ficam marcadas e são reenviadas em [atualizar].
 */
class CobrancaRepositoryImpl(
    apiClientProvider: () -> CobrancaApiClient = { CobrancaApiClient() },
) : CobrancaRepository {
    private val apiClient by lazy(apiClientProvider)

    override val cobrancas: StateFlow<List<Cobranca>> = LocalDataManager.cobrancas

    override suspend fun atualizar(): Result<Unit> {
        LocalDataManager.cobrancasPendentesDeEnvio().forEach { enviar(it) }

        return apiClient
            .getCobrancas()
            .map { remotas -> LocalDataManager.mergeRemoteCobrancas(remotas.map { it.toCobranca() }) }
            .traduzirFalhaDeRede()
    }

    override suspend fun salvar(cobranca: Cobranca): Result<Cobranca> {
        LocalDataManager.salvarCobranca(cobranca)
        return enviar(cobranca)
    }

    private suspend fun enviar(cobranca: Cobranca): Result<Cobranca> =
        apiClient
            .salvar(cobranca.toDto())
            .map { it.toCobranca() }
            .onSuccess { LocalDataManager.marcarCobrancaEnviada(it) }
            .traduzirFalhaDeRede()
}
