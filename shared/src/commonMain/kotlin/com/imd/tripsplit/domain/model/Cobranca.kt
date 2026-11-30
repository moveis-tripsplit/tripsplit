package com.imd.tripsplit.domain.model

import kotlinx.serialization.Serializable

/**
 * Andamento de uma cobrança:
 *
 * - [PENDENTE]: o responsável cobrou e a pessoa ainda não pagou.
 * - [AGUARDANDO_CONFIRMACAO]: a pessoa cobrada informou que pagou; falta o responsável confirmar.
 * - [PAGA]: o responsável confirmou o recebimento (ou a pendência foi quitada pelos acertos).
 * - [CANCELADA]: a cobrança deixou de valer.
 */
@Serializable
enum class StatusCobranca {
    PENDENTE,
    AGUARDANDO_CONFIRMACAO,
    PAGA,
    CANCELADA,
    ;

    /** Cobranças ativas aparecem para a pessoa cobrada e bloqueiam uma nova cobrança imediata. */
    val ativa: Boolean
        get() = this == PENDENTE || this == AGUARDANDO_CONFIRMACAO
}

/**
 * Cobrança de um valor pendente (CU06 - Cobrar dívida).
 *
 * O responsável pela despesa ([credorId]) cobra um participante da divisão ([devedorId]).
 * Ambos são ids de [Participant] da viagem. [descricao] e [valor] guardam o que foi cobrado
 * no momento da cobrança, para a pessoa cobrada ver a pendência mesmo sem ter a despesa no aparelho.
 */
@Serializable
data class Cobranca(
    val id: String,
    val tripId: String,
    val despesaId: String,
    val activityId: String? = null,
    val descricao: String,
    val credorId: String,
    val devedorId: String,
    val valor: Double,
    /** Momento da (última) cobrança, em milissegundos desde 1970 (UTC). */
    val criadaEm: Long,
    val status: StatusCobranca = StatusCobranca.PENDENTE,
) {
    companion object {
        /** Uma cobrança por despesa e pessoa cobrada: cobrar de novo atualiza a mesma cobrança. */
        fun idPara(
            despesaId: String,
            devedorId: String,
        ): String = "cob-$despesaId-$devedorId"
    }
}
