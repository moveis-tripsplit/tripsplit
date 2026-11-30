package com.imd.tripsplit.data.remote.dto

import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.StatusCobranca
import kotlinx.serialization.Serializable

/** Contrato JSON de /api/v1/cobrancas (equivalente ao CobrancaDto do módulo :server). */
@Serializable
data class CobrancaDto(
    val id: String,
    val tripId: String,
    val despesaId: String,
    val activityId: String? = null,
    val descricao: String,
    val credorId: String,
    val devedorId: String,
    val valor: Double,
    val criadaEm: Long,
    val status: String = StatusCobranca.PENDENTE.name,
)

fun Cobranca.toDto(): CobrancaDto =
    CobrancaDto(
        id = id,
        tripId = tripId,
        despesaId = despesaId,
        activityId = activityId,
        descricao = descricao,
        credorId = credorId,
        devedorId = devedorId,
        valor = valor,
        criadaEm = criadaEm,
        status = status.name,
    )

/** Status desconhecidos (de uma versão mais nova do servidor) são tratados como pendentes. */
fun CobrancaDto.toCobranca(): Cobranca =
    Cobranca(
        id = id,
        tripId = tripId,
        despesaId = despesaId,
        activityId = activityId,
        descricao = descricao,
        credorId = credorId,
        devedorId = devedorId,
        valor = valor,
        criadaEm = criadaEm,
        status = StatusCobranca.entries.find { it.name == status } ?: StatusCobranca.PENDENTE,
    )
