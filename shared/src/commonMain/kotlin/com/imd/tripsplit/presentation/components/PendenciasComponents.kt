package com.imd.tripsplit.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imd.tripsplit.domain.cobranca.Pendencia
import com.imd.tripsplit.presentation.cobranca.linhaDaPendenciaNaViagem
import com.imd.tripsplit.presentation.cobranca.mensagemDaPendencia
import com.imd.tripsplit.presentation.cobranca.resumoDasPendencias
import com.imd.tripsplit.presentation.theme.RadiusLG
import com.imd.tripsplit.presentation.theme.SpacingLG
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingSM
import com.imd.tripsplit.presentation.theme.SpacingXS

// Componentes do CU06 - Cobrar dívida. A borda vermelha sempre vem acompanhada de texto
// ("Valor a pagar", "Você deve…"), para a informação não depender só da cor.

/** Cartão com borda vermelha usado para tudo o que indica valor a pagar. */
@Composable
private fun CartaoDeValorAPagar(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(RadiusLG),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
    ) {
        content()
    }
}

/**
 * Aviso da página inicial. Com uma pendência, mostra a mensagem completa;
 * com várias, mostra o resumo e a lista ao tocar.
 */
@Composable
fun AvisoDePendencias(
    pendencias: List<Pendencia>,
    onAbrirViagem: (tripId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (pendencias.isEmpty()) return
    var expandido by rememberSaveable { mutableStateOf(false) }
    val umaSo = pendencias.size == 1

    CartaoDeValorAPagar(modifier = modifier) {
        Column(
            modifier = Modifier.padding(SpacingLG),
            verticalArrangement = Arrangement.spacedBy(SpacingSM),
        ) {
            Text(
                text = "⚠ Valor a pagar",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (umaSo) mensagemDaPendencia(pendencias.single()) else resumoDasPendencias(pendencias),
                style = MaterialTheme.typography.bodyMedium,
            )

            if (umaSo) {
                TextButton(onClick = { onAbrirViagem(pendencias.single().cobranca.tripId) }) {
                    Text("Ver na viagem", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            } else {
                TextButton(onClick = { expandido = !expandido }) {
                    Text(
                        text = if (expandido) "Ocultar detalhes" else "Ver detalhes",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
                if (expandido) {
                    pendencias.forEachIndexed { index, pendencia ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                        Text(
                            text = mensagemDaPendencia(pendencia),
                            style = MaterialTheme.typography.bodySmall,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { onAbrirViagem(pendencia.cobranca.tripId) }
                                    .padding(vertical = SpacingXS),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pendências do usuário dentro de uma viagem, com o Pix do responsável
 * e a ação de informar o pagamento.
 */
@Composable
fun PendenciasDaViagemCard(
    pendencias: List<Pendencia>,
    onInformarPagamento: (cobrancaId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (pendencias.isEmpty()) return
    val clipboard = LocalClipboardManager.current
    var pixCopiado by remember { mutableStateOf<String?>(null) }

    CartaoDeValorAPagar(modifier = modifier) {
        Column(
            modifier = Modifier.padding(SpacingLG),
            verticalArrangement = Arrangement.spacedBy(SpacingMD),
        ) {
            Text(
                text = "⚠ Valor a pagar nesta viagem: ${pendencias.sumOf { it.valor }.toBrl()}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )

            pendencias.forEachIndexed { index, pendencia ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                Column(verticalArrangement = Arrangement.spacedBy(SpacingXS)) {
                    Text(text = linhaDaPendenciaNaViagem(pendencia), style = MaterialTheme.typography.bodyMedium)

                    pendencia.pixResponsavel?.let { pix ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Pix: $pix",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(pix))
                                    pixCopiado = pendencia.cobranca.id
                                },
                            ) {
                                Text(
                                    text = if (pixCopiado == pendencia.cobranca.id) "Pix copiado ✓" else "Copiar Pix",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }

                    if (pendencia.aguardandoConfirmacao) {
                        Text(
                            text = "Pagamento informado. Aguardando ${pendencia.nomeResponsavel} confirmar.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    } else {
                        Button(
                            onClick = { onInformarPagamento(pendencia.cobranca.id) },
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                        ) {
                            Text("Já paguei")
                        }
                    }
                }
            }
        }
    }
}

/** Selo exibido no card da viagem quando o usuário tem valor a pagar nela. */
@Composable
fun SeloValorAPagar(
    valor: Double,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Você deve ${valor.toBrl()}",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.error,
        modifier =
            modifier
                .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(RadiusLG))
                .padding(horizontal = SpacingSM, vertical = SpacingXS),
    )
}
