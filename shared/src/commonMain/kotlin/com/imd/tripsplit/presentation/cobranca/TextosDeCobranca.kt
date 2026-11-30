package com.imd.tripsplit.presentation.cobranca

import com.imd.tripsplit.domain.cobranca.Pendencia
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.presentation.components.toBrl
import kotlin.math.ceil

// Textos do CU06 - Cobrar dívida, num lugar só para manter a mesma redação em todas as telas.

/** Aviso exibido à pessoa cobrada. */
fun mensagemDaPendencia(pendencia: Pendencia): String =
    "Você tem uma pendência de ${pendencia.valor.toBrl()} com ${pendencia.nomeResponsavel} " +
        "na viagem ${pendencia.tituloViagem}, na atividade ${pendencia.tituloAtividade}."

/** Resumo usado quando há mais de uma pendência. */
fun resumoDasPendencias(pendencias: List<Pendencia>): String = "Você tem ${pendencias.size} cobranças pendentes, somando ${pendencias.sumOf { it.valor }.toBrl()}."

/** Linha curta da pendência dentro da viagem. */
fun linhaDaPendenciaNaViagem(pendencia: Pendencia): String = "Você deve ${pendencia.valor.toBrl()} para ${pendencia.nomeResponsavel} (${pendencia.tituloAtividade})."

/**
 * Texto para o responsável enviar por fora do aplicativo (WhatsApp, SMS…),
 * usado principalmente com participantes sem conta.
 */
fun mensagemParaCompartilhar(
    nomeDevedor: String,
    nomeResponsavel: String,
    tituloViagem: String,
    descricao: String,
    valor: Double,
    pix: String?,
): String =
    buildString {
        append("Oi, $nomeDevedor! Você tem uma pendência de ${valor.toBrl()} comigo ($nomeResponsavel) ")
        append("na viagem $tituloViagem, na atividade $descricao.")
        if (!pix.isNullOrBlank()) append(" Meu Pix: $pix.")
        append(" Enviado pelo TripSplit.")
    }

/** Explica por que o botão de cobrar está indisponível. */
fun textoDoImpedimento(
    impedimento: RegrasDeCobranca.Impedimento,
    agora: Long,
): String =
    when (impedimento) {
        RegrasDeCobranca.Impedimento.NaoEResponsavel -> "Só quem pagou a despesa pode cobrar."
        RegrasDeCobranca.Impedimento.NaoParticipaDaDivisao -> "Esta pessoa não faz parte da divisão."
        RegrasDeCobranca.Impedimento.SemValorPendente -> "Não há valor pendente."
        is RegrasDeCobranca.Impedimento.CobradaRecentemente -> {
            val horas = ceil((impedimento.liberadaEm - agora).coerceAtLeast(0L) / 3_600_000.0).toLong().coerceAtLeast(1L)
            "Cobrança enviada. Você poderá cobrar de novo em ${if (horas == 1L) "1 hora" else "$horas horas"}."
        }
    }
