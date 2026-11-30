package com.imd.tripsplit.domain.cobranca

import com.imd.tripsplit.domain.model.Despesa
import kotlin.math.roundToLong

/**
 * Valores de uma despesa por participante, em centavos para evitar erros de arredondamento.
 *
 * Quando a despesa não traz [Despesa.valoresPorParticipante], o total é dividido igualmente
 * entre [Despesa.participantesIds], e os centavos que sobram vão para os primeiros da lista.
 */
object CalculoDeAcertos {
    fun devidoCentavos(
        despesa: Despesa,
        participanteId: String,
    ): Long {
        if (despesa.valoresPorParticipante.isNotEmpty()) {
            return paraCentavos(despesa.valoresPorParticipante[participanteId] ?: 0.0)
        }
        return divisaoIgual(paraCentavos(despesa.valorTotal), despesa.participantesIds)[participanteId] ?: 0L
    }

    fun pagoCentavos(
        despesa: Despesa,
        participanteId: String,
    ): Long =
        despesa.pagamentos
            .filter { it.participanteId == participanteId }
            .sumOf { paraCentavos(it.valor) }

    /** Quanto o participante ainda deve ao pagador da despesa (nunca negativo). */
    fun pendenteCentavos(
        despesa: Despesa,
        participanteId: String,
    ): Long {
        if (participanteId == despesa.pagadorId) return 0L
        return (devidoCentavos(despesa, participanteId) - pagoCentavos(despesa, participanteId)).coerceAtLeast(0L)
    }

    fun divisaoIgual(
        totalCentavos: Long,
        participantesIds: List<String>,
    ): Map<String, Long> {
        if (participantesIds.isEmpty()) return emptyMap()

        val base = totalCentavos / participantesIds.size
        val sobra = totalCentavos % participantesIds.size
        return participantesIds
            .mapIndexed { index, id -> id to (base + if (index < sobra) 1 else 0) }
            .toMap()
    }

    fun paraCentavos(valor: Double): Long = (valor * 100).roundToLong()
}
