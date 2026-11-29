package com.imd.tripsplit.ui.screens.home.trip.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.imd.tripsplit.domain.parseActivityDateTime
import com.imd.tripsplit.ui.screens.home.trip.TripActivity
import com.imd.tripsplit.ui.screens.home.trip.TripParticipant
import com.imd.tripsplit.ui.theme.BackgroundLight
import com.imd.tripsplit.ui.theme.BlueOcean
import com.imd.tripsplit.ui.theme.BorderLight
import com.imd.tripsplit.ui.theme.GreenTravel
import com.imd.tripsplit.ui.theme.RadiusLG
import com.imd.tripsplit.ui.theme.RadiusMD
import com.imd.tripsplit.ui.theme.RadiusXL
import com.imd.tripsplit.ui.theme.SpacingLG
import com.imd.tripsplit.ui.theme.SpacingMD
import com.imd.tripsplit.ui.theme.SpacingSM
import com.imd.tripsplit.ui.theme.SpacingXS
import com.imd.tripsplit.ui.theme.TextSecondary
import kotlin.math.roundToLong

@Composable
fun TripActivitiesCard(
    isTripSaved: Boolean = false,
    onManageExpensesClick: () -> Unit = {},
    totalGastos: Double = 0.0,
    totalPagoOrganizador: Double = 0.0,
    activities: List<TripActivity>,
    participants: List<TripParticipant>,
    onAddActivityClick: () -> Unit,
    onRemoveActivity: (String) -> Unit,
    onEditActivity: (String) -> Unit,
    isCreator: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val participantsById = participants.associateBy { it.id }
    Card(
        shape = RoundedCornerShape(RadiusLG),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
        border =
            BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(SpacingLG)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Lista de atividade de despesas",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                // Acesso às despesas da viagem salva
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(RadiusXL))
                            .background(
                                MaterialTheme.colorScheme.primaryContainer
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(RadiusXL)
                            )
                            .clickable(
                                enabled = isTripSaved,
                                onClick = onManageExpensesClick
                            )
                            .padding(
                                horizontal = SpacingSM,
                                vertical = 2.dp
                            )
                ) {
                    Text(
                        text = "Gerenciar despesas",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BlueOcean,
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingXS))

            Text(
                text = "Resumo financeiro da viagem",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(SpacingMD))

            ResumoFinanceiroLinha(
                titulo = "Total de gastos da viagem",
                valor = formatarMoeda(totalGastos),
                valorColor = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(SpacingSM))

            ResumoFinanceiroLinha(
                titulo = "Total gasto pelo organizador",
                valor = formatarMoeda(totalPagoOrganizador),
                valorColor = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(SpacingMD))



            if (!isTripSaved) {
                Spacer(modifier = Modifier.height(SpacingSM))

                // Adicionar atividade
                Button(
                    onClick = onAddActivityClick,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    border =
                        BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary,
                        ),
                    shape = RoundedCornerShape(RadiusMD),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "+ Adicionar atividade ao roteiro",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(SpacingXS))

                Text(
                    text = "Salve a viagem para começar a registrar despesas.",
                    fontSize = 11.sp,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = 0.7f
                        ),
                )
            }
        }
    }
}

@Composable
private fun ResumoFinanceiroLinha(
    titulo: String,
    valor: String,
    valorColor: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RadiusMD))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(RadiusMD)
                )
                .padding(
                    horizontal = SpacingMD,
                    vertical = SpacingSM
                ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = titulo,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        Text(
            text = valor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = valorColor,
        )
    }
}

private fun formatarMoeda(valor: Double): String {
    val centavos = (valor * 100).roundToLong()
    val reais = centavos / 100
    val parteDecimal = (centavos % 100).toString().padStart(2, '0')

    return "R$ $reais,$parteDecimal"
}
