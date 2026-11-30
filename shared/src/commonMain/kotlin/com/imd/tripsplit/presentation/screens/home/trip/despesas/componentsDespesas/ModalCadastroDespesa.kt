
package com.imd.tripsplit.presentation.screens.home.trip.despesas.componentsDespesas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.imd.tripsplit.presentation.theme.TripSplitTypography
import kotlin.math.roundToLong
import kotlin.random.Random

private enum class TipoDivisao {
    SIMPLES,
    PERSONALIZADA
}

@Composable
fun ModalCadastroDespesa(
    participantes: List<Participant>,
    tripId: String,
    despesa: Despesa? = null,
    onFechar: () -> Unit,
    onSalvar: (Despesa) -> Unit
) {
    var descricao by remember(despesa?.id) {
        mutableStateOf(despesa?.descricao ?: "")
    }

    var valorTexto by remember(despesa?.id) {
        mutableStateOf(
            despesa?.valorTotal?.let { valorParaTexto(it) } ?: ""
        )
    }

    var pagadorId by remember(despesa?.id) {
        mutableStateOf(despesa?.pagadorId ?: "")
    }

    var participantesSelecionados by remember(despesa?.id) {
        mutableStateOf(
            despesa?.participantesIds?.toSet() ?: emptySet()
        )
    }

    var tipoDivisao by remember(despesa?.id) {
        mutableStateOf(
            if (despesa?.valoresPorParticipante?.isNotEmpty() == true) {
                TipoDivisao.PERSONALIZADA
            } else {
                TipoDivisao.SIMPLES
            }
        )
    }

    val valoresPersonalizados =
        remember(despesa?.id) {
            mutableStateMapOf<String, String>().apply {
                despesa?.valoresPorParticipante?.forEach { (id, valor) ->
                    this[id] = valorParaTexto(valor)
                }
            }
        }

    val valor = valorTexto.replace(",", ".").toDoubleOrNull()
    val totalCentavos = ((valor ?: 0.0) * 100).roundToLong()

    val valoresCustomizadosEmCentavos =
        participantesSelecionados.associateWith { id ->
            val numero =
                valoresPersonalizados[id]
                    .orEmpty()
                    .replace(",", ".")
                    .toDoubleOrNull() ?: 0.0

            (numero * 100).roundToLong()
        }

    val totalPersonalizado = valoresCustomizadosEmCentavos.values.sum()
    val restantePersonalizado = totalCentavos - totalPersonalizado

    val podeSalvar =
        descricao.isNotBlank() &&
            valor != null &&
            valor > 0 &&
            pagadorId.isNotBlank() &&
            participantesSelecionados.isNotEmpty() &&
            (tipoDivisao == TipoDivisao.SIMPLES || restantePersonalizado >= 0)

    // ==========================================
    // Cores dos campos - Dark Theme
    // ==========================================

    val coresCampos =
        OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color(0xFFFFFFFF),
            unfocusedTextColor = Color(0xFFFFFFFF),
            focusedBorderColor = PrimaryDark,
            unfocusedBorderColor = BorderDark,
            focusedLabelColor = PrimaryDark,
            unfocusedLabelColor = Color(0xFFCBD5E1),
            cursorColor = Color(0xFFFFFFFF),
            focusedContainerColor = SurfaceDark,
            unfocusedContainerColor = SurfaceDark,
            disabledTextColor = Color(0xFF94A3B8),
            disabledBorderColor = BorderDark,
            disabledLabelColor = Color(0xFF94A3B8),
            focusedPlaceholderColor = Color(0xFF94A3B8),
            unfocusedPlaceholderColor = Color(0xFF94A3B8)
        )

    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = SurfaceDark,
        titleContentColor = TextPrimaryDark,
        textContentColor = TextPrimaryDark,
        title = {
            Text(
                text = if (despesa == null) "Cadastrar despesa" else "Editar despesa",
                color = Color(0xFFFFFFFF),
                fontWeight = FontWeight.Bold,
                style = TripSplitTypography.titleLarge
            )
        },
        text = {
            Column(
                modifier =
                    Modifier
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(SpacingMD)
            ) {
                // Descrição
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = {
                        Text(
                            "Descrição",
                            color = Color(0xFFCBD5E1)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = coresCampos,
                    textStyle =
                        TripSplitTypography.bodyMedium.copy(
                            color = Color(0xFFFFFFFF)
                        )
                )

                // Valor total
                OutlinedTextField(
                    value = valorTexto,
                    onValueChange = { novoValor ->
                        if (novoValor.all {
                                it.isDigit() || it == ',' || it == '.'
                            }
                        ) {
                            valorTexto = novoValor
                        }
                    },
                    label = {
                        Text(
                            "Valor total (R$)",
                            color = Color(0xFFCBD5E1)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = coresCampos,
                    textStyle =
                        TripSplitTypography.bodyMedium.copy(
                            color = Color(0xFFFFFFFF)
                        )
                )

                Text(
                    text = "Quem pagou?",
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.SemiBold,
                    style = TripSplitTypography.titleSmall
                )

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(SpacingLG)
                ) {
                    participantes.forEach { participante ->
                        ParticipanteBolinha(
                            participante = participante,
                            selecionado = pagadorId == participante.id,
                            onClick = {
                                pagadorId = participante.id
                            }
                        )
                    }
                }

                Text(
                    text = "Quem vai dividir a despesa?",
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.SemiBold,
                    style = TripSplitTypography.titleSmall
                )

                Text(
                    text = "Selecione uma ou mais pessoas.",
                    color = TextSecondaryDark,
                    style = TripSplitTypography.bodySmall
                )

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(SpacingLG)
                ) {
                    participantes.forEach { participante ->
                        ParticipanteBolinha(
                            participante = participante,
                            selecionado = participante.id in participantesSelecionados,
                            onClick = {
                                participantesSelecionados =
                                    if (participante.id in participantesSelecionados) {
                                        valoresPersonalizados.remove(participante.id)
                                        participantesSelecionados - participante.id
                                    } else {
                                        participantesSelecionados + participante.id
                                    }
                            }
                        )
                    }
                }

                Text(
                    text = "Como dividir?",
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.SemiBold,
                    style = TripSplitTypography.titleSmall
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingSM)
                ) {
                    TextButton(
                        onClick = {
                            tipoDivisao = TipoDivisao.SIMPLES
                        }
                    ) {
                        Text(
                            text = "Divisão simples",
                            color =
                                if (tipoDivisao == TipoDivisao.SIMPLES) {
                                    PrimaryDark
                                } else {
                                    TextSecondaryDark
                                },
                            fontWeight =
                                if (tipoDivisao == TipoDivisao.SIMPLES) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                        )
                    }

                    TextButton(
                        onClick = {
                            tipoDivisao = TipoDivisao.PERSONALIZADA
                        }
                    ) {
                        Text(
                            text = "Personalizada",
                            color =
                                if (tipoDivisao == TipoDivisao.PERSONALIZADA) {
                                    PrimaryDark
                                } else {
                                    TextSecondaryDark
                                },
                            fontWeight =
                                if (tipoDivisao == TipoDivisao.PERSONALIZADA) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                        )
                    }
                }

                if (tipoDivisao == TipoDivisao.SIMPLES) {
                    Text(
                        text =
                            "O valor será dividido igualmente entre as " +
                                "${participantesSelecionados.size} pessoas selecionadas.",
                        color = TextSecondaryDark,
                        style = TripSplitTypography.bodySmall
                    )
                } else {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp)
                                .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(SpacingSM)
                    ) {
                        participantes
                            .filter { it.id in participantesSelecionados }
                            .forEach { participante ->

                                OutlinedTextField(
                                    value = valoresPersonalizados[participante.id] ?: "",
                                    onValueChange = { novoValor ->
                                        if (novoValor.all {
                                                it.isDigit() || it == ',' || it == '.'
                                            }
                                        ) {
                                            valoresPersonalizados[participante.id] = novoValor
                                        }
                                    },
                                    label = {
                                        Text(
                                            participante.name,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    colors = coresCampos,
                                    textStyle =
                                        TripSplitTypography.bodyMedium.copy(
                                            color = Color(0xFFFFFFFF)
                                        )
                                )
                            }
                    }

                    Text(
                        text = "Distribuído: ${formatarValor(totalPersonalizado)}",
                        color = TextPrimaryDark,
                        fontWeight = FontWeight.Medium,
                        style = TripSplitTypography.bodyMedium
                    )

                    Text(
                        text = "Restante: ${formatarValor(restantePersonalizado)}",
                        color =
                            if (restantePersonalizado > 0) {
                                ErrorDark
                            } else {
                                PrimaryDark
                            },
                        fontWeight = FontWeight.Bold,
                        style = TripSplitTypography.bodyMedium
                    )

                    if (restantePersonalizado > 0) {
                        Text(
                            text = "O valor restante ficará pendente, sem ser atribuído a ninguém.",
                            color = TextSecondaryDark,
                            style = TripSplitTypography.bodySmall
                        )
                    }

                    if (restantePersonalizado < 0) {
                        Text(
                            text = "A soma dos valores não pode ultrapassar o total da despesa.",
                            color = ErrorDark,
                            style = TripSplitTypography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valoresFinais =
                        if (tipoDivisao == TipoDivisao.SIMPLES) {
                            dividirIgualmente(
                                totalCentavos = totalCentavos,
                                participantesIds = participantesSelecionados.toList()
                            )
                        } else {
                            valoresCustomizadosEmCentavos
                                .filterValues { it > 0 }
                                .mapValues { (_, centavos) ->
                                    centavos / 100.0
                                }
                        }

                    val despesaFinal =
                        if (despesa != null) {
                            despesa.copy(
                                descricao = descricao.trim(),
                                valorTotal = valor!!,
                                pagadorId = pagadorId,
                                participantesIds = participantesSelecionados.toList(),
                                valoresPorParticipante = valoresFinais
                            )
                        } else {
                            Despesa(
                                id = Random.nextLong().toString(),
                                tripId = tripId,
                                descricao = descricao.trim(),
                                valorTotal = valor!!,
                                pagadorId = pagadorId,
                                participantesIds = participantesSelecionados.toList(),
                                valoresPorParticipante = valoresFinais,
                                pagamentos = emptyList(),
                                origem = OrigemDespesa.MANUAL,
                                data = ""
                            )
                        }

                    onSalvar(despesaFinal)
                },
                enabled = podeSalvar,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = PrimaryDark,
                        contentColor = Color(0xFFFFFFFF),
                        disabledContainerColor = BorderDark,
                        disabledContentColor = TextSecondaryDark
                    )
            ) {
                Text(
                    text = if (despesa == null) "Salvar" else "Salvar alterações"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text(
                    text = "Cancelar",
                    color = TextSecondaryDark
                )
            }
        }
    )
}

private fun dividirIgualmente(
    totalCentavos: Long,
    participantesIds: List<String>
): Map<String, Double> {
    if (participantesIds.isEmpty()) return emptyMap()

    val quantidade = participantesIds.size
    val valorBase = totalCentavos / quantidade
    val centavosExtras = totalCentavos % quantidade

    return participantesIds.mapIndexed { index, id ->
        val valorIndividual =
            valorBase +
                if (index < centavosExtras) 1 else 0

        id to (valorIndividual / 100.0)
    }.toMap()
}

private fun formatarValor(centavos: Long): String {
    val reais = centavos / 100
    val centavosRestantes =
        (centavos % 100)
            .toString()
            .padStart(2, '0')

    return "R$ $reais,$centavosRestantes"
}

private fun valorParaTexto(valor: Double): String {
    val centavos = (valor * 100).roundToLong()
    val reais = centavos / 100
    val centavosRestantes =
        (centavos % 100)
            .toString()
            .padStart(2, '0')

    return "$reais,$centavosRestantes"
}

@Composable
private fun ParticipanteBolinha(
    participante: Participant,
    selecionado: Boolean,
    onClick: () -> Unit
) {
    val iniciais =
        participante.name
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SpacingSM),
        modifier =
            Modifier
                .widthIn(min = 52.dp)
                .clickable(onClick = onClick)
                .padding(vertical = SpacingXS)
    ) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (selecionado) PrimaryDark else BorderDark
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (selecionado) PrimaryDark else BorderDark,
                        shape = CircleShape
                    ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (selecionado) "✓" else iniciais,
                color = Color(0xFFFFFFFF),
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = participante.name,
            color = if (selecionado) PrimaryDark else TextSecondaryDark,
            fontWeight =
                if (selecionado) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
            maxLines = 1,
            style = TripSplitTypography.labelSmall
        )
    }
}
