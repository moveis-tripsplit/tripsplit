package com.imd.tripsplit.domain.repository

import com.imd.tripsplit.domain.model.Cobranca
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de acesso às cobranças (CU06 - Cobrar dívida).
 * As cobranças são salvas no aparelho e enviadas ao backend, para a pessoa cobrada
 * receber o aviso no próprio aparelho.
 */
interface CobrancaRepository {
    val cobrancas: StateFlow<List<Cobranca>>

    /**
     * Envia as cobranças ainda não sincronizadas e busca as do backend.
     * Em caso de falha, os dados locais são mantidos e o resultado traz uma
     * [com.imd.tripsplit.domain.error.FalhaDeRede].
     */
    suspend fun atualizar(): Result<Unit>

    /**
     * Salva a cobrança no aparelho e tenta enviá-la ao backend. A cobrança continua salva
     * (e é reenviada no próximo [atualizar]) quando o envio falha.
     */
    suspend fun salvar(cobranca: Cobranca): Result<Cobranca>
}
