
package com.imd.tripsplit.presentation.screens.home.trip.despesas.componentsDespesas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.OrigemDespesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.presentation.theme.BorderDark
import com.imd.tripsplit.presentation.theme.ErrorDark
import com.imd.tripsplit.presentation.theme.PrimaryDark
import com.imd.tripsplit.presentation.theme.SpacingLG
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingSM
import com.imd.tripsplit.presentation.theme.SpacingXS
import com.imd.tripsplit.presentation.theme.SurfaceDark
import com.imd.tripsplit.presentation.theme.TextPrimaryDark
import com.imd.tripsplit.presentation.theme.TextSecondaryDark
import kotlin.math.abs
import kotlin.math.roundToLong

@Composable
fun DespesaCard(
    despesa: Despesa,
    participantes: List<Participant>,
    onVerAcertos: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit
) {
    var mostrarConfirmacaoExclusao by remember(despesa.id) {
        mutableStateOf(false)
    }

    val pagador =
        participantes.find {
            it.id == despesa.pagadorId
        }

    // Verifica se todos os participantes quitaram suas partes.
    val contaQuitada =
        remember(despesa) {
            verificarContaQuitada(despesa)
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = SurfaceDark
            ),
        shape = RoundedCornerShape(16.dp),
        border =
            BorderStroke(
                1.dp,
                BorderDark
            )
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(SpacingLG),
            verticalArrangement = Arrangement.spacedBy(SpacingMD)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = despesa.descricao,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(SpacingSM))

                Text(
                    text = formatarMoeda(despesa.valorTotal),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDark
                )
            }

            OrigemDespesaBadge(origem = despesa.origem)

            // AVISO DE CONTA QUITADA
            if (contaQuitada) {
                Surface(
                    color = Color(0xFF14532D),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "✓ Conta quitada!",
                        modifier =
                            Modifier.padding(
                                horizontal = SpacingMD,
                                vertical = SpacingXS
                            ),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFBBF7D0)
                    )
                }
            }

            if (despesa.origem == OrigemDespesa.MANUAL) {
                Text(
                    text = "Pago por: ${pagador?.name ?: "Não informado"}",
                    fontSize = 14.sp,
                    color = TextPrimaryDark
                )

                Text(
                    text = "${despesa.participantesIds.size} participante(s) na divisão",
                    fontSize = 12.sp,
                    color = TextSecondaryDark
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onVerAcertos,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderDark),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = PrimaryDark,
                                contentColor = PrimaryDark,
                            )
                    ) {
                        Text("Ver acertos")
                    }

                    Spacer(modifier = Modifier.width(SpacingXS))

                    OutlinedButton(
                        onClick = onEditar,
                        enabled = !contaQuitada,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderDark),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = PrimaryDark,
                                contentColor = PrimaryDark
                            )
                    ) {
                        Text("Editar")
                    }

                    Spacer(modifier = Modifier.width(SpacingXS))

                    OutlinedButton(
                        onClick = {
                            mostrarConfirmacaoExclusao = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderDark),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = ErrorDark,
                                contentColor = ErrorDark
                            )
                    ) {
                        Text("Excluir")
                    }
                }
            } else {
                Text(
                    text = "Despesa vinculada ao roteiro da viagem",
                    fontSize = 12.sp,
                    color = TextSecondaryDark
                )
            }
        }
    }

    if (mostrarConfirmacaoExclusao) {
        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacaoExclusao = false
            },
            title = {
                Text(
                    text = "Excluir despesa?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextPrimaryDark
                )
            },
            text = {
                Text(
                    text = "Tem certeza de que deseja excluir a despesa \"${despesa.descricao}\"? Essa ação não poderá ser desfeita.",
                    fontSize = 14.sp,
                    color = TextSecondaryDark
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacaoExclusao = false
                        onExcluir()
                    },
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = ErrorDark,
                            contentColor = ErrorDark
                        )
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacaoExclusao = false
                    },
                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = PrimaryDark,
                            contentColor = PrimaryDark
                        )
                ) {
                    Text("Cancelar")
                }
            },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimaryDark,
            textContentColor = TextSecondaryDark,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// VERIFICA SE TODOS OS PARTICIPANTES QUITARAM SUAS PARTES
private fun verificarContaQuitada(despesa: Despesa): Boolean {
    val participantesQueDevem =
        despesa.participantesIds
            .filter { it != despesa.pagadorId }

    if (participantesQueDevem.isEmpty()) return false

    val totalCentavos = (despesa.valorTotal * 100).roundToLong()
    val quantidadeParticipantes = despesa.participantesIds.size

    if (quantidadeParticipantes == 0) return false

    val valorBase = totalCentavos / quantidadeParticipantes
    val sobra = totalCentavos % quantidadeParticipantes

    val valoresSimples =
        despesa.participantesIds
            .mapIndexed { index, id ->
                id to (valorBase + if (index < sobra) 1 else 0)
            }
            .toMap()

    return participantesQueDevem.all { participanteId ->

        val devidoCentavos =
            if (
                despesa.valoresPorParticipante.isNotEmpty()
            ) {
                (
                    despesa.valoresPorParticipante[participanteId] ?: 0.0
                ).times(100).roundToLong()
            } else {
                valoresSimples[participanteId] ?: 0L
            }

        val pagoCentavos =
            despesa.pagamentos
                .filter { it.participanteId == participanteId }
                .sumOf { (it.valor * 100).roundToLong() }

        devidoCentavos - pagoCentavos <= 0L
    }
}

@Composable
private fun OrigemDespesaBadge(origem: OrigemDespesa) {
    val texto =
        when (origem) {
            OrigemDespesa.MANUAL -> "Manual"
            OrigemDespesa.ROTEIRO -> "Gerada pelo roteiro"
        }

    val backgroundColor =
        when (origem) {
            OrigemDespesa.MANUAL -> Color(0xFF14532D)
            OrigemDespesa.ROTEIRO -> Color(0xFF1E3A8A)
        }

    val contentColor =
        when (origem) {
            OrigemDespesa.MANUAL -> Color(0xFFBBF7D0)
            OrigemDespesa.ROTEIRO -> Color(0xFFDBEAFE)
        }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = texto,
            modifier =
                Modifier.padding(
                    horizontal = SpacingMD,
                    vertical = SpacingXS
                ),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
    }
}

internal fun formatarMoeda(valor: Double): String {
    val centavos = (valor * 100).roundToLong()
    val reais = centavos / 100
    val centavosRestantes = abs(centavos % 100)

    return "R$ $reais," + centavosRestantes.toString().padStart(2, '0')
}
