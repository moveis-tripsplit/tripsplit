package com.imd.tripsplit.domain.cobranca

import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.StatusCobranca
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.User

/**
 * Regras do caso de uso CU06 - Cobrar dívida.
 *
 * - Só o responsável pela despesa (quem pagou a conta) pode cobrar.
 * - Só pode ser cobrado quem faz parte da divisão e ainda tem valor pendente.
 * - A mesma pessoa só pode ser cobrada de novo pela mesma despesa depois de [INTERVALO_ENTRE_COBRANCAS_MS].
 * - O aviso some quando o responsável confirma o recebimento ou quando a pendência é quitada nos acertos.
 */
object RegrasDeCobranca {
    /** Intervalo mínimo entre duas cobranças da mesma despesa à mesma pessoa (24 horas). */
    const val INTERVALO_ENTRE_COBRANCAS_MS: Long = 24L * 60 * 60 * 1000

    /** Motivo pelo qual uma cobrança não pode ser feita agora. */
    sealed interface Impedimento {
        data object NaoEResponsavel : Impedimento

        data object NaoParticipaDaDivisao : Impedimento

        data object SemValorPendente : Impedimento

        /** Já existe uma cobrança recente; uma nova fica liberada em [liberadaEm] (milissegundos desde 1970). */
        data class CobradaRecentemente(
            val liberadaEm: Long,
        ) : Impedimento
    }

    /**
     * Confere se [solicitanteId] pode cobrar [devedorId] pela [despesa] no instante [agora].
     * Devolve `null` quando pode, ou o [Impedimento].
     */
    fun impedimentoParaCobrar(
        despesa: Despesa,
        solicitanteId: String?,
        devedorId: String,
        cobrancas: List<Cobranca>,
        agora: Long,
    ): Impedimento? {
        val existente = cobrancas.find { it.id == Cobranca.idPara(despesa.id, devedorId) }
        return when {
            solicitanteId == null || solicitanteId != despesa.pagadorId -> Impedimento.NaoEResponsavel
            devedorId == despesa.pagadorId || devedorId !in despesa.participantesIds -> Impedimento.NaoParticipaDaDivisao
            CalculoDeAcertos.pendenteCentavos(despesa, devedorId) <= 0L -> Impedimento.SemValorPendente
            existente != null && existente.status.ativa && agora - existente.criadaEm < INTERVALO_ENTRE_COBRANCAS_MS ->
                Impedimento.CobradaRecentemente(liberadaEm = existente.criadaEm + INTERVALO_ENTRE_COBRANCAS_MS)
            else -> null
        }
    }

    /**
     * Monta a cobrança de [devedorId] pela [despesa], ou devolve o [Impedimento] numa falha
     * ([CobrancaNaoPermitida]). Cobrar de novo reaproveita o id e atualiza valor e data.
     */
    fun cobrar(
        despesa: Despesa,
        solicitanteId: String?,
        devedorId: String,
        cobrancas: List<Cobranca>,
        agora: Long,
    ): Result<Cobranca> {
        impedimentoParaCobrar(despesa, solicitanteId, devedorId, cobrancas, agora)?.let {
            return Result.failure(CobrancaNaoPermitida(it))
        }
        return Result.success(
            Cobranca(
                id = Cobranca.idPara(despesa.id, devedorId),
                tripId = despesa.tripId,
                despesaId = despesa.id,
                activityId = despesa.activityId,
                descricao = despesa.descricao,
                credorId = despesa.pagadorId.orEmpty(),
                devedorId = devedorId,
                valor = CalculoDeAcertos.pendenteCentavos(despesa, devedorId) / 100.0,
                criadaEm = agora,
                status = StatusCobranca.PENDENTE,
            ),
        )
    }

    /**
     * Cobranças ativas da [despesa] cujo valor já foi quitado nos acertos: devem passar a [StatusCobranca.PAGA].
     */
    fun cobrancasQuitadas(
        despesa: Despesa,
        cobrancas: List<Cobranca>,
    ): List<Cobranca> =
        cobrancas
            .filter { it.despesaId == despesa.id && it.status.ativa }
            .filter { CalculoDeAcertos.pendenteCentavos(despesa, it.devedorId) <= 0L }
            .map { it.copy(status = StatusCobranca.PAGA) }

    /**
     * Pendências do [usuario]: cobranças ativas em que ele é a pessoa cobrada,
     * com os nomes do responsável e da viagem resolvidos a partir de [trips].
     */
    fun pendenciasDoUsuario(
        usuario: User?,
        trips: List<Trip>,
        cobrancas: List<Cobranca>,
    ): List<Pendencia> {
        if (usuario == null) return emptyList()
        val tripsPorId = trips.associateBy { it.id }

        return cobrancas
            .filter { it.status.ativa }
            .mapNotNull { cobranca ->
                val trip = tripsPorId[cobranca.tripId] ?: return@mapNotNull null
                val eu = trip.participanteDoUsuario(usuario.id, usuario.email) ?: return@mapNotNull null
                if (cobranca.devedorId != eu.id) return@mapNotNull null

                val credor = trip.participants.find { it.id == cobranca.credorId }
                val atividade = trip.activities.find { it.id == cobranca.activityId || it.remoteId == cobranca.activityId }
                Pendencia(
                    cobranca = cobranca,
                    tituloViagem = trip.title,
                    nomeResponsavel = credor?.name ?: "o responsável",
                    pixResponsavel = credor?.contactOrPix?.takeIf { it.isNotBlank() },
                    tituloAtividade = atividade?.title ?: cobranca.descricao,
                )
            }.sortedByDescending { it.cobranca.criadaEm }
    }
}

/** Pendência de pagamento vista pela pessoa cobrada. */
data class Pendencia(
    val cobranca: Cobranca,
    val tituloViagem: String,
    val nomeResponsavel: String,
    val pixResponsavel: String?,
    val tituloAtividade: String,
) {
    val valor: Double
        get() = cobranca.valor

    val aguardandoConfirmacao: Boolean
        get() = cobranca.status == StatusCobranca.AGUARDANDO_CONFIRMACAO
}

/** Falha de [RegrasDeCobranca.cobrar] com o motivo da recusa. */
class CobrancaNaoPermitida(
    val impedimento: RegrasDeCobranca.Impedimento,
) : IllegalStateException("Cobrança não permitida: $impedimento")

/** Participante da viagem que corresponde ao usuário logado (pelo id da conta ou pelo e-mail). */
fun Trip.participanteDoUsuario(
    userId: String?,
    email: String?,
): Participant? =
    participants.find { !userId.isNullOrBlank() && (it.userId == userId || it.id == userId) }
        ?: participants.find {
            !email.isNullOrBlank() && !it.email.isNullOrBlank() && it.email.trim().equals(email.trim(), ignoreCase = true)
        }
