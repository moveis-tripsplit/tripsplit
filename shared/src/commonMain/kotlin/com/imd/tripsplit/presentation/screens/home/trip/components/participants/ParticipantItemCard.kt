package com.imd.tripsplit.presentation.screens.home.trip.components.participants

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.imd.tripsplit.presentation.components.TripSplitIcons
import com.imd.tripsplit.presentation.screens.home.trip.TripParticipant
import com.imd.tripsplit.presentation.theme.RadiusMD
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingSM

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParticipantItemCard(
    participant: TripParticipant,
    onEditParticipant: ((TripParticipant) -> Unit)?,
    onDeleteParticipant: ((TripParticipant) -> Unit)?,
    onRemoveParticipant: (String) -> Unit,
    isOrganizer: Boolean = false,
    isCreator: Boolean = false,
    currentUserId: String? = null,
    modifier: Modifier = Modifier,
) {
    val cores = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(RadiusMD),
        colors = CardDefaults.cardColors(containerColor = cores.surface),
        border = BorderStroke(1.dp, cores.outlineVariant),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingMD, vertical = SpacingSM),
            verticalArrangement = Arrangement.spacedBy(SpacingSM),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ParticipantAvatar(
                    initials = participant.initials,
                    isOrganizer = participant.isOrganizer,
                )

                Text(
                    text = participant.name,
                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(start = SpacingSM),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cores.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (isOrganizer && onEditParticipant != null) {
                    IconButton(
                        onClick = { onEditParticipant(participant) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = TripSplitIcons.Edit,
                            contentDescription = "Editar participante ${participant.name}",
                            tint = cores.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (isOrganizer && !participant.isCreator) {
                    IconButton(
                        onClick = {
                            if (onDeleteParticipant != null) {
                                onDeleteParticipant(participant)
                            } else {
                                onRemoveParticipant(participant.id)
                            }
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector =
                                if (onDeleteParticipant != null) {
                                    TripSplitIcons.Delete
                                } else {
                                    TripSplitIcons.Close
                                },
                            contentDescription =
                                if (onDeleteParticipant != null) {
                                    "Excluir participante ${participant.name}"
                                } else {
                                    "Remover participante ${participant.name}"
                                },
                            tint = cores.error,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingSM),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ParticipantRoleBadge(
                    role = participant.role,
                    isOrganizer = participant.isOrganizer,
                    isCreator = participant.isCreator,
                )

                ParticipantAccountBadge(hasAccount = participant.hasAccount)
            }

            val contato = participant.contactOrPix
            val email = participant.email

            if (!contato.isNullOrBlank()) {
                Text(
                    text = "Pix/Contato: $contato",
                    style = MaterialTheme.typography.bodyMedium,
                    color = cores.onSurfaceVariant,
                )
            }

            if (!email.isNullOrBlank() && email != contato) {
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cores.onSurfaceVariant,
                )
            }
        }
    }
}
