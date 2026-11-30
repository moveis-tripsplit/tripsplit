package com.imd.tripsplit.presentation.screens.home.trip.despesas

import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant

/**
 * Estado imutável da tela de acertos de uma despesa.
 */
data class TelaDeAcertosUiState(
    val despesa: Despesa? = null,
    val participantes: List<Participant> = emptyList(),
    /** O usuário logado é quem pagou a despesa e, portanto, pode cobrar (CU06). */
    val souResponsavel: Boolean = false,
    /** Situação da cobrança de cada participante da divisão, pelo id do participante. */
    val cobrancas: Map<String, EstadoDaCobranca> = emptyMap(),
    /** Mensagem de resultado de uma ação (cobrar, confirmar…), exibida uma vez numa snackbar. */
    val mensagem: String? = null,
)

/** Situação da cobrança de um participante numa despesa. */
data class EstadoDaCobranca(
    val cobranca: Cobranca?,
    /** Por que não dá para cobrar agora; `null` quando a cobrança está liberada. */
    val impedimento: RegrasDeCobranca.Impedimento?,
    /** Texto pronto para o responsável enviar por fora do aplicativo. */
    val textoParaCompartilhar: String,
    /** Instante usado no cálculo, para descrever quanto falta para poder cobrar de novo. */
    val agora: Long,
)
