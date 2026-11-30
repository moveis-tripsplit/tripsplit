
package com.imd.tripsplit.presentation.screens.home.trip.despesas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imd.tripsplit.domain.cobranca.CalculoDeAcertos
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.PagamentoDespesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.StatusCobranca
import com.imd.tripsplit.presentation.cobranca.textoDoImpedimento
import com.imd.tripsplit.presentation.theme.BackgroundDark
import com.imd.tripsplit.presentation.theme.BorderDark
import com.imd.tripsplit.presentation.theme.ErrorDark
import com.imd.tripsplit.presentation.theme.PrimaryDark
import com.imd.tripsplit.presentation.theme.SpacingLG
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingSM
import com.imd.tripsplit.presentation.theme.SpacingXS
import com.imd.tripsplit.presentation.theme.SuccessDark
import com.imd.tripsplit.presentation.theme.SurfaceDark
import com.imd.tripsplit.presentation.theme.TextPrimaryDark
import com.imd.tripsplit.presentation.theme.TextSecondaryDark
import com.imd.tripsplit.presentation.theme.TripSplitTypography
import com.imd.tripsplit.presentation.theme.WarningDark
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.random.Random

private data class ResumoParticipante(
    val participante: Participant,
    val devidoCentavos: Long,
    val pagoCentavos: Long,
    val restanteCentavos: Long
)

@Composable
fun TelaDeAcertosContent(
    despesa: Despesa,
    participantes: List<Participant>,
    onAtualizarDespesa: (Despesa) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    souResponsavel: Boolean = false,
    cobrancas: Map<String, EstadoDaCobranca> = emptyMap(),
    onCobrar: (devedorId: String) -> Unit = {},
    onConfirmarRecebimento: (devedorId: String) -> Unit = {},
    onRecusarPagamento: (devedorId: String) -> Unit = {},
) {
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var participanteParaPagamento by remember {
        mutableStateOf<Participant?>(null)
    }

    var valorPagamentoTexto by remember {
        mutableStateOf("")
    }

    // Pagamento selecionado para desfazer
    var pagamentoParaDesfazer by remember {
        mutableStateOf<PagamentoDespesa?>(null)
    }

    val pagador =
        participantes.find {
            it.id == despesa.pagadorId
        }

    val participantesDaDivisao =
        despesa.participantesIds
            .filter { it != despesa.pagadorId }
            .mapNotNull { id ->
                participantes.find { it.id == id }
            }

    // Os valores vêm do domínio, o mesmo cálculo usado pelas regras de cobrança (CU06).
    val valorDoPagadorCentavos =
        despesa.pagadorId
            .takeIf { id -> despesa.participantesIds.contains(id) }
            ?.let { id -> CalculoDeAcertos.devidoCentavos(despesa, id) }

    val resumos =
        participantesDaDivisao.map { participante ->
            ResumoParticipante(
                participante = participante,
                devidoCentavos = CalculoDeAcertos.devidoCentavos(despesa, participante.id),
                pagoCentavos = CalculoDeAcertos.pagoCentavos(despesa, participante.id),
                restanteCentavos = CalculoDeAcertos.pendenteCentavos(despesa, participante.id),
            )
        }

    val totalRecebido =
        resumos.sumOf {
            it.pagoCentavos
        }

    val totalPendente =
        resumos.sumOf {
            it.restanteCentavos
        }

    fun registrarPagamento(
        participanteId: String,
        valorCentavos: Long
    ) {
        if (valorCentavos <= 0L) return

        val novoPagamento =
            PagamentoDespesa(
                id = Random.nextLong().toString(),
                participanteId = participanteId,
                valor = valorCentavos / 100.0
            )

        onAtualizarDespesa(
            despesa.copy(
                pagamentos = despesa.pagamentos + novoPagamento
            )
        )
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(BackgroundDark)
                .verticalScroll(rememberScrollState())
                .padding(SpacingLG),
        verticalArrangement = Arrangement.spacedBy(SpacingLG)
    ) {
        // RESUMO DA ATIVIDADE
        Card(
            colors =
                CardDefaults.cardColors(
                    containerColor = SurfaceDark
                ),
            border = BorderStroke(1.dp, BorderDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(SpacingLG),
                verticalArrangement = Arrangement.spacedBy(SpacingMD)
            ) {
                Text(
                    text = "Atividade: ${despesa.descricao}",
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.Bold,
                    style = TripSplitTypography.titleLarge
                )

                Text(
                    text = "Valor total: ${
                        formatarCentavos(
                            (despesa.valorTotal * 100).roundToLong()
                        )
                    }",
                    color = TextPrimaryDark,
                    style = TripSplitTypography.bodyMedium
                )

                Text(
                    text = "Pago inicialmente: ${pagador?.name ?: "Não informado"}",
                    color = TextSecondaryDark,
                    style = TripSplitTypography.bodyMedium
                )

                if (valorDoPagadorCentavos != null) {
                    Card(
                        colors =
                            CardDefaults.cardColors(
                                containerColor = BorderDark
                            ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(SpacingMD),
                            verticalArrangement = Arrangement.spacedBy(SpacingXS)
                        ) {
                            Text(
                                text = "Parte da pessoa pagadora nesta divisão",
                                color = TextSecondaryDark,
                                style = TripSplitTypography.bodySmall
                            )

                            Text(
                                text = formatarCentavos(valorDoPagadorCentavos),
                                color = TextPrimaryDark,
                                fontWeight = FontWeight.Bold,
                                style = TripSplitTypography.titleLarge
                            )
                        }
                    }
                }

                if (!pagador?.contactOrPix.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(SpacingXS))

                    Text(
                        text = "PIX",
                        color = TextPrimaryDark,
                        fontWeight = FontWeight.SemiBold,
                        style = TripSplitTypography.titleSmall
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pagador?.contactOrPix.orEmpty(),
                            color = TextSecondaryDark,
                            modifier = Modifier.weight(1f),
                            style = TripSplitTypography.bodyMedium
                        )

                        OutlinedButton(
                            onClick = {
                                val contato = pagador?.contactOrPix.orEmpty()

                                clipboard.setText(AnnotatedString(contato))

                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = "PIX copiado para a área de transferência!"
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrimaryDark),
                            colors =
                                ButtonDefaults.outlinedButtonColors(
                                    containerColor = PrimaryDark,
                                    contentColor = PrimaryDark
                                )
                        ) {
                            Text("Copiar")
                        }
                    }
                }
            }
        }

        // RESUMO DOS PAGAMENTOS
        Card(
            colors =
                CardDefaults.cardColors(
                    containerColor = SurfaceDark
                ),
            border = BorderStroke(1.dp, BorderDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(SpacingLG),
                verticalArrangement = Arrangement.spacedBy(SpacingMD)
            ) {
                Text(
                    text = "Resumo dos pagamentos",
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.Bold,
                    style = TripSplitTypography.titleMedium
                )

                LinhaResumo(
                    titulo = "Total recebido",
                    valor = formatarCentavos(totalRecebido),
                    cor = SuccessDark
                )

                LinhaResumo(
                    titulo = "Falta receber",
                    valor = formatarCentavos(totalPendente),
                    cor = if (totalPendente > 0) ErrorDark else SuccessDark
                )
            }
        }

        // PARTICIPANTES
        Text(
            text = "Quem deve pagar",
            color = TextPrimaryDark,
            fontWeight = FontWeight.Bold,
            style = TripSplitTypography.titleMedium
        )

        if (resumos.isEmpty()) {
            Text(
                text = "Não há participantes com valores a pagar nesta despesa.",
                color = TextSecondaryDark,
                style = TripSplitTypography.bodyMedium
            )
        }

        resumos.forEach { resumo ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor = SurfaceDark
                    ),
                border = BorderStroke(1.dp, BorderDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(SpacingLG),
                    verticalArrangement = Arrangement.spacedBy(SpacingSM)
                ) {
                    Text(
                        text = resumo.participante.name,
                        color = TextPrimaryDark,
                        fontWeight = FontWeight.Bold,
                        style = TripSplitTypography.titleSmall
                    )

                    Text(
                        text = "Deve pagar a ${
                            pagador?.name ?: "pessoa pagadora"
                        }: ${formatarCentavos(resumo.devidoCentavos)}",
                        color = TextPrimaryDark,
                        style = TripSplitTypography.bodyMedium
                    )

                    Text(
                        text = "Já pagou: ${
                            formatarCentavos(resumo.pagoCentavos)
                        }",
                        color = TextSecondaryDark,
                        style = TripSplitTypography.bodyMedium
                    )

                    Text(
                        text = "Restante: ${
                            formatarCentavos(resumo.restanteCentavos)
                        }",
                        color =
                            if (resumo.restanteCentavos > 0) {
                                ErrorDark
                            } else {
                                SuccessDark
                            },
                        fontWeight = FontWeight.SemiBold,
                        style = TripSplitTypography.bodyMedium
                    )

                    if (resumo.restanteCentavos == 0L) {
                        Text(
                            text = "Pagamento concluído",
                            color = SuccessDark,
                            fontWeight = FontWeight.Bold,
                            style = TripSplitTypography.bodyMedium
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SpacingSM)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    participanteParaPagamento = resumo.participante
                                    valorPagamentoTexto = ""
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrimaryDark),
                                colors =
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = PrimaryDark,
                                        contentColor = PrimaryDark
                                    )
                            ) {
                                Text("Pagamento parcial")
                            }

                            Button(
                                onClick = {
                                    registrarPagamento(
                                        participanteId = resumo.participante.id,
                                        valorCentavos = resumo.restanteCentavos
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = SuccessDark,
                                        contentColor = SuccessDark
                                    )
                            ) {
                                Text("Marcar como pago")
                            }
                        }
                    }

                    cobrancas[resumo.participante.id]?.let { estado ->
                        SecaoDeCobranca(
                            participante = resumo.participante,
                            estado = estado,
                            restanteCentavos = resumo.restanteCentavos,
                            souResponsavel = souResponsavel,
                            onCobrar = { onCobrar(resumo.participante.id) },
                            onCopiarMensagem = {
                                clipboard.setText(AnnotatedString(estado.textoParaCompartilhar))
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Mensagem de cobrança copiada. Cole no WhatsApp ou SMS.")
                                }
                            },
                            onConfirmarRecebimento = { onConfirmarRecebimento(resumo.participante.id) },
                            onRecusarPagamento = { onRecusarPagamento(resumo.participante.id) },
                        )
                    }

                    val pagamentosDesteParticipante =
                        despesa.pagamentos.filter {
                            it.participanteId == resumo.participante.id
                        }

                    if (pagamentosDesteParticipante.isNotEmpty()) {
                        Text(
                            text = "Histórico de pagamentos",
                            color = TextPrimaryDark,
                            fontWeight = FontWeight.SemiBold,
                            style = TripSplitTypography.titleSmall
                        )

                        pagamentosDesteParticipante.forEach { pagamento ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatarMoeda(pagamento.valor),
                                    color = TextSecondaryDark,
                                    modifier = Modifier.weight(1f),
                                    style = TripSplitTypography.bodyMedium
                                )

                                TextButton(
                                    onClick = {
                                        pagamentoParaDesfazer = pagamento
                                    },
                                    colors =
                                        ButtonDefaults.outlinedButtonColors(
                                            containerColor = PrimaryDark,
                                            contentColor = PrimaryDark
                                        )
                                ) {
                                    Text("Desfazer")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DIÁLOGO DE PAGAMENTO PARCIAL
    if (participanteParaPagamento != null) {
        AlertDialog(
            onDismissRequest = {
                participanteParaPagamento = null
                valorPagamentoTexto = ""
            },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimaryDark,
            textContentColor = TextSecondaryDark,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Registrar pagamento parcial",
                    color = TextPrimaryDark,
                    style = TripSplitTypography.titleLarge
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(SpacingMD)
                ) {
                    Text(
                        text = "Informe quanto ${participanteParaPagamento?.name} pagou.",
                        color = TextSecondaryDark,
                        style = TripSplitTypography.bodyMedium
                    )

                    OutlinedTextField(
                        value = valorPagamentoTexto,
                        onValueChange = {
                            valorPagamentoTexto = it
                        },
                        label = {
                            Text(
                                "Valor recebido (R$)",
                                color = TextSecondaryDark
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = PrimaryDark,
                                unfocusedLabelColor = TextSecondaryDark,
                                cursorColor = Color.White,
                                focusedBorderColor = PrimaryDark,
                                unfocusedBorderColor = BorderDark,
                                focusedContainerColor = SurfaceDark,
                                unfocusedContainerColor = SurfaceDark,
                                disabledTextColor = TextSecondaryDark,
                                disabledBorderColor = BorderDark
                            ),
                        textStyle =
                            TripSplitTypography.bodyMedium.copy(
                                color = Color.White
                            )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val valor =
                            valorPagamentoTexto
                                .trim()
                                .replace(",", ".")
                                .toDoubleOrNull()

                        val centavos =
                            valor
                                ?.takeIf { it > 0 }
                                ?.let { (it * 100).roundToLong() }

                        val resumo =
                            resumos.find {
                                it.participante.id == participanteParaPagamento?.id
                            }

                        if (
                            centavos != null &&
                            resumo != null &&
                            centavos <= resumo.restanteCentavos
                        ) {
                            registrarPagamento(
                                participanteId = resumo.participante.id,
                                valorCentavos = centavos
                            )

                            participanteParaPagamento = null
                            valorPagamentoTexto = ""
                        }
                    },
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = PrimaryDark,
                            contentColor = PrimaryDark
                        )
                ) {
                    Text("Registrar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        participanteParaPagamento = null
                        valorPagamentoTexto = ""
                    },
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = ErrorDark,
                            contentColor = ErrorDark
                        )
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // DIÁLOGO DE CONFIRMAÇÃO PARA DESFAZER PAGAMENTO
    if (pagamentoParaDesfazer != null) {
        AlertDialog(
            onDismissRequest = {
                pagamentoParaDesfazer = null
            },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimaryDark,
            textContentColor = TextSecondaryDark,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Desfazer pagamento?",
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.Bold,
                    style = TripSplitTypography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Tem certeza de que deseja desfazer o pagamento de ${
                        formatarMoeda(pagamentoParaDesfazer!!.valor)
                    }? O valor voltará a ficar pendente.",
                    color = TextSecondaryDark,
                    style = TripSplitTypography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pagamento = pagamentoParaDesfazer

                        if (pagamento != null) {
                            onAtualizarDespesa(
                                despesa.copy(
                                    pagamentos =
                                        despesa.pagamentos.filterNot {
                                            it.id == pagamento.id
                                        }
                                )
                            )
                        }

                        pagamentoParaDesfazer = null
                    },
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = SuccessDark,
                            contentColor = SuccessDark
                        )
                ) {
                    Text("Sim, desfazer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pagamentoParaDesfazer = null
                    },
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = ErrorDark,
                            contentColor = ErrorDark
                        )
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/**
 * Cobrança do participante (CU06): o responsável cobra, copia a mensagem para quem não tem conta
 * e confirma (ou não) o pagamento que a pessoa informou.
 */
@Composable
private fun SecaoDeCobranca(
    participante: Participant,
    estado: EstadoDaCobranca,
    restanteCentavos: Long,
    souResponsavel: Boolean,
    onCobrar: () -> Unit,
    onCopiarMensagem: () -> Unit,
    onConfirmarRecebimento: () -> Unit,
    onRecusarPagamento: () -> Unit,
) {
    val cobranca = estado.cobranca
    val aguardando = cobranca?.status == StatusCobranca.AGUARDANDO_CONFIRMACAO

    if (aguardando) {
        Text(
            text = "${participante.name} informou que pagou ${formatarMoeda(cobranca.valor)}.",
            color = WarningDark,
            fontWeight = FontWeight.SemiBold,
            style = TripSplitTypography.bodyMedium
        )
        if (souResponsavel) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingSM)
            ) {
                OutlinedButton(
                    onClick = onRecusarPagamento,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ErrorDark)
                ) {
                    Text("Não recebi", color = ErrorDark)
                }
                Button(
                    onClick = onConfirmarRecebimento,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessDark, contentColor = BackgroundDark)
                ) {
                    Text("Confirmar recebimento")
                }
            }
        }
        return
    }

    if (!souResponsavel || restanteCentavos <= 0L) return

    val impedimento = estado.impedimento
    if (impedimento != null) {
        Text(
            text = textoDoImpedimento(impedimento, estado.agora),
            color = TextSecondaryDark,
            style = TripSplitTypography.bodySmall
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpacingSM)
    ) {
        if (participante.hasAccount) {
            Button(
                onClick = onCobrar,
                enabled = impedimento == null,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ErrorDark, contentColor = TextPrimaryDark)
            ) {
                Text(if (cobranca?.status?.ativa == true) "Cobrar de novo" else "Cobrar")
            }
        }
        OutlinedButton(
            onClick = {
                // Sem conta, a pessoa não recebe o aviso no app: a cobrança fica registrada e a mensagem vai por fora.
                if (!participante.hasAccount && impedimento == null) onCobrar()
                onCopiarMensagem()
            },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, PrimaryDark)
        ) {
            Text(if (participante.hasAccount) "Copiar mensagem" else "Cobrar por mensagem", color = PrimaryDark)
        }
    }

    if (!participante.hasAccount) {
        Text(
            text = "${participante.name} não tem conta no TripSplit. Envie a mensagem copiada por WhatsApp ou SMS.",
            color = TextSecondaryDark,
            style = TripSplitTypography.bodySmall
        )
    }
}

@Composable
private fun LinhaResumo(
    titulo: String,
    valor: String,
    cor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = titulo,
            color = TextSecondaryDark,
            style = TripSplitTypography.bodyMedium
        )

        Text(
            text = valor,
            color = cor,
            fontWeight = FontWeight.Bold,
            style = TripSplitTypography.bodyMedium
        )
    }
}

private fun formatarCentavos(centavos: Long): String {
    val reais = centavos / 100
    val centavosRestantes = abs(centavos % 100)

    return "R$ $reais," + centavosRestantes.toString().padStart(2, '0')
}

private fun formatarMoeda(valor: Double): String {
    return formatarCentavos((valor * 100).roundToLong())
}
