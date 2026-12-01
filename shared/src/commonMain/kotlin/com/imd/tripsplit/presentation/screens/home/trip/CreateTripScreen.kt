
package com.imd.tripsplit.presentation.screens.home.trip

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imd.tripsplit.presentation.components.PendenciasDaViagemCard
import com.imd.tripsplit.presentation.screens.home.trip.components.AddActivityDialog
import com.imd.tripsplit.presentation.screens.home.trip.components.DeleteTripDialog
import com.imd.tripsplit.presentation.screens.home.trip.components.participants.AddParticipantDialog
import com.imd.tripsplit.presentation.screens.home.trip.components.participants.DeleteParticipantDialog
import com.imd.tripsplit.presentation.screens.home.trip.components.participants.EditParticipantDialog
import com.imd.tripsplit.presentation.theme.SpacingMD

@Composable
fun CreateTripScreen(
    viewModel: CreateTripViewModel,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onTripCreatedSuccess: (tripId: String) -> Unit = {},
    onManageExpensesClick: (tripId: String) -> Unit = {},
) {
    val screenState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = screenState.form

    if (screenState.viagemExcluida) {
        LaunchedEffect(Unit) {
            viewModel.marcarExclusaoComoTratada()
            onBackClick()
        }
        return
    }

    screenState.viagemParaExcluir?.let { titulo ->
        DeleteTripDialog(
            tripTitle = titulo,
            onDismiss = viewModel::fecharAvisoDeExclusao,
            onConfirm = viewModel::confirmarExclusaoDaViagem,
        )
    }

    screenState.erroAoExcluirViagem?.let { mensagem ->
        AlertDialog(
            onDismissRequest = viewModel::fecharAvisoDeExclusao,
            title = { Text("Não foi possível excluir a viagem") },
            text = { Text(mensagem) },
            confirmButton = {
                TextButton(onClick = viewModel::fecharAvisoDeExclusao) {
                    Text("Entendi")
                }
            },
        )
    }

    screenState.completedTripId?.let { completedId ->
        LaunchedEffect(completedId) {
            viewModel.onCompletedTripHandled()
            onTripCreatedSuccess(completedId)
        }
    }

    screenState.participantSaveError?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::onDismissParticipantSaveError,
            title = { Text("Não foi possível alterar o participante") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissParticipantSaveError) {
                    Text("Entendi")
                }
            },
        )
    }

    // Diálogo modal para adicionar atividade ao roteiro
    val editingActivityId = state.editingActivityId

    val initialActivity =
        editingActivityId?.let { activityId ->
            state.activities.firstOrNull { it.id == activityId }
        }

    if (
        state.showAddActivityModal &&
        (editingActivityId == null || initialActivity != null)
    ) {
        AddActivityDialog(
            availableParticipants = state.participants,
            startDate = state.startDate,
            endDate = state.endDate,
            initialActivity = initialActivity,
            onDismiss = {
                viewModel.onAction(CreateTripAction.CloseAddActivityModal)
            },
            onConfirm = viewModel::onActivityConfirmed,
        )
    }

    // Diálogo para confirmar exclusão de atividade
    val pendingDeleteActivityId = state.pendingDeleteActivityId

    if (pendingDeleteActivityId != null) {
        val activityToDelete =
            state.activities.firstOrNull {
                it.id == pendingDeleteActivityId
            }

        if (activityToDelete != null) {
            AlertDialog(
                onDismissRequest = {
                    viewModel.onAction(CreateTripAction.CancelRemoveActivity)
                },
                title = {
                    Text(
                        text = "Excluir atividade?",
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                },
                text = {
                    Text(
                        text = "Deseja remover \"${activityToDelete.title}\" do roteiro?",
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.onConfirmRemoveActivity(activityToDelete)
                        },
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    MaterialTheme.colorScheme.errorContainer,
                                contentColor =
                                    MaterialTheme.colorScheme.onErrorContainer,
                            ),
                    ) {
                        Text(
                            text = "Excluir",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            viewModel.onAction(CreateTripAction.CancelRemoveActivity)
                        },
                    ) {
                        Text(
                            text = "Cancelar",
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
            )
        }
    }

    // Diálogo modal para adicionar participante
    // (as regras de permissão são aplicadas pelo ViewModel, que nunca abre o modal sem permissão)
    if (state.showAddParticipantModal) {
        AddParticipantDialog(
            onFindUserByEmail = viewModel::findUserByEmail,
            isCreator = screenState.isUserCreator,
            onDismiss = viewModel::onDismissAddParticipant,
            onConfirm = viewModel::addParticipant,
        )
    }

    // Diálogo modal para editar participante
    state.editingParticipant?.let { participantToEdit ->
        EditParticipantDialog(
            participant = participantToEdit,
            errorMessage = state.participantErrorMessage,
            isCreatorUser = screenState.isUserCreator,
            onDismiss = viewModel::onDismissEditParticipant,
            onConfirm = viewModel::updateParticipant,
        )
    }

    // Diálogo modal para confirmar exclusão de participante
    state.deletingParticipant?.let { participantToDelete ->
        DeleteParticipantDialog(
            participant = participantToDelete,
            errorMessage = state.participantErrorMessage,
            onDismiss = viewModel::onDismissDeleteParticipant,
            onConfirm = { viewModel.deleteParticipant(participantToDelete.id) },
        )
    }

    screenState.tripDateSaveError?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::onDismissTripDateSaveError,
            title = { Text("Confira o período da viagem") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::onDismissTripDateSaveError) {
                    Text("Entendi")
                }
            },
        )
    }

    Column(modifier = modifier) {
        if (screenState.isLoadingActivities) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        screenState.activityLoadError?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
            )

            TextButton(onClick = viewModel::onRetryLoadActivities) {
                Text("Tentar novamente")
            }
        }

        if (screenState.isSavingTrip) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Salvando roteiro") },
                text = { Text("Sincronizando as atividades da viagem…") },
                confirmButton = {},
            )
        }

        screenState.activitySyncError?.let { message ->
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Roteiro salvo no aparelho") },
                text = { Text(message) },
                confirmButton = {
                    TextButton(onClick = viewModel::onRetryActivitySync) {
                        Text("Tentar novamente")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            screenState.locallySavedTripId?.let {
                                onTripCreatedSuccess(it)
                            }
                        },
                    ) {
                        Text("Concluir offline")
                    }
                },
            )
        }

        CreateTripContent(
            state = state,
            onAction = viewModel::onAction,
            onSubmitClick = { viewModel.submit(onNotAllowed = onBackClick) },
            onBackClick = onBackClick,
            onExcluirViagemClick = viewModel::solicitarExclusaoDaViagem,
            isOrganizer = screenState.isUserOrganizer,
            isCreator = screenState.isUserCreator,
            currentUserId = screenState.currentUserId,
            isEditing = screenState.isEditing,
            isTripSaved = screenState.isEditing,
            onManageExpensesClick = {
                screenState.editingTripId?.let(onManageExpensesClick)
            },
            totalGastos = screenState.totalGastos,
            totalPagoOrganizador = screenState.totalPagoOrganizador,
            avisos = {
                PendenciasDaViagemCard(
                    pendencias = screenState.minhasPendencias,
                    onInformarPagamento = viewModel::informarPagamento,
                    modifier = Modifier.padding(bottom = SpacingMD),
                )
            },
            modifier = Modifier.weight(1f),
        )
    }
}
