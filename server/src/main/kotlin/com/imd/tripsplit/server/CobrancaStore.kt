package com.imd.tripsplit.server

/**
 * Armazenamento em memória das cobranças (CU06 - Cobrar dívida).
 * Valida as cobranças contra as viagens do [tripStore].
 */
class CobrancaStore(
    private val tripStore: TripStore,
) {
    private val cobrancas = LinkedHashMap<String, CobrancaDto>()

    @Synchronized
    fun all(tripId: String? = null): List<CobrancaDto> {
        val todas = cobrancas.values
        return if (tripId == null) todas.toList() else todas.filter { it.tripId == tripId }
    }

    /**
     * Cria ou atualiza a cobrança com o id informado.
     * Falha com [NoSuchElementException] quando a viagem não existe e com
     * [IllegalArgumentException] quando a cobrança não é válida.
     */
    @Synchronized
    fun upsert(cobranca: CobrancaDto): Result<CobrancaDto> {
        val trip = tripStore.find(cobranca.tripId)
        val erro = trip?.let { validar(cobranca, it) }
        return when {
            trip == null -> Result.failure(NoSuchElementException("Viagem não encontrada."))
            erro != null -> Result.failure(IllegalArgumentException(erro))
            else -> {
                cobrancas[cobranca.id] = cobranca
                Result.success(cobranca)
            }
        }
    }

    private fun validar(
        cobranca: CobrancaDto,
        trip: TripDto,
    ): String? {
        val participantIds = trip.participants.map { it.id }.toSet()
        return when {
            cobranca.status !in STATUS_VALIDOS -> "Status de cobrança inválido."
            cobranca.valor <= 0.0 -> "O valor da cobrança deve ser maior que zero."
            cobranca.credorId == cobranca.devedorId -> "O responsável não pode cobrar a si mesmo."
            cobranca.credorId !in participantIds -> "O responsável não participa da viagem."
            cobranca.devedorId !in participantIds -> "A pessoa cobrada não participa da viagem."
            else -> null
        }
    }

    private companion object {
        val STATUS_VALIDOS = setOf("PENDENTE", "AGUARDANDO_CONFIRMACAO", "PAGA", "CANCELADA")
    }
}
