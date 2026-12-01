package com.imd.tripsplit.presentation.screens.home.trip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.imd.tripsplit.presentation.screens.home.trip.components.CreateTripBottomBar
import com.imd.tripsplit.presentation.screens.home.trip.components.CreateTripHeader
import com.imd.tripsplit.presentation.screens.home.trip.components.TripActivitiesCard
import com.imd.tripsplit.presentation.screens.home.trip.components.TripDatesCard
import com.imd.tripsplit.presentation.screens.home.trip.components.TripInfoCard
import com.imd.tripsplit.presentation.screens.home.trip.components.participants.TripParticipantsCard
import com.imd.tripsplit.presentation.theme.SpacingLG
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingXL

@Composable
fun CreateTripContent(
    state: CreateTripUiState,
    onAction: (CreateTripAction) -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    isOrganizer: Boolean = true,
    isCreator: Boolean = true,
    currentUserId: String? = null,
    modifier: Modifier = Modifier,
    isEditing: Boolean = false,
    isTripSaved: Boolean = false,
    onManageExpensesClick: () -> Unit = {},
    totalGastos: Double = 0.0,
    totalPagoOrganizador: Double = 0.0,
    onExcluirViagemClick: () -> Unit = {},
    /** Avisos exibidos logo abaixo do cabeçalho, como as pendências do usuário na viagem (CU06). */
    avisos: @Composable () -> Unit = {},
) {
    val scrollState = rememberScrollState()

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .imePadding()
                    .padding(
                        horizontal = SpacingXL,
                        vertical = SpacingLG
                    )
                    .padding(bottom = 100.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            // 1. Barra de navegação + introdução
            CreateTripHeader(
                onBackClick = onBackClick,
                isEditing = isEditing,
                isCreator = isCreator,
            )

            Spacer(modifier = Modifier.height(SpacingLG))

            avisos()

            // 2. Informações gerais
            TripInfoCard(
                title = state.title,
                description = state.description,
                onTitleChange = {
                    onAction(CreateTripAction.UpdateTitle(it))
                },
                onDescriptionChange = {
                    onAction(CreateTripAction.UpdateDescription(it))
                },
                enabled = isCreator,
            )

            Spacer(modifier = Modifier.height(SpacingMD))

            // 3. Período e datas
            TripDatesCard(
                startDate = state.startDate,
                endDate = state.endDate,
                onStartDateChange = {
                    onAction(CreateTripAction.UpdateStartDate(it))
                },
                onEndDateChange = {
                    onAction(CreateTripAction.UpdateEndDate(it))
                },
                enabled = isCreator,
            )

            Spacer(modifier = Modifier.height(SpacingMD))

            // 4. Resumo financeiro e acesso às despesas
            TripActivitiesCard(
                isTripSaved = isTripSaved,
                onManageExpensesClick = onManageExpensesClick,
                totalGastos = totalGastos,
                totalPagoOrganizador = totalPagoOrganizador,
                activities = state.activities,
                participants = state.participants,
                isCreator = isCreator,
                onAddActivityClick = {
                    if (isCreator) {
                        onAction(CreateTripAction.OpenAddActivityModal)
                    }
                },
                onEditActivity = { activityId ->
                    if (isCreator) {
                        onAction(
                            CreateTripAction.OpenEditActivityModal(activityId)
                        )
                    }
                },
                onRemoveActivity = { activityId ->
                    if (isCreator) {
                        onAction(
                            CreateTripAction.RequestRemoveActivity(activityId)
                        )
                    }
                },
            )

            Spacer(modifier = Modifier.height(SpacingMD))

            // 5. Participantes
            TripParticipantsCard(
                participants = state.participants,
                onAddParticipantClick = {
                    if (isCreator) {
                        onAction(CreateTripAction.OpenAddParticipantModal)
                    }
                },
                onRemoveParticipant = {
                    if (isOrganizer) {
                        onAction(CreateTripAction.RemoveParticipant(it))
                    }
                },
                onEditParticipant =
                    if (isOrganizer) {
                        {
                            onAction(
                                CreateTripAction.OpenEditParticipantModal(it)
                            )
                        }
                    } else {
                        null
                    },
                onDeleteParticipant =
                    if (isOrganizer) {
                        {
                            onAction(
                                CreateTripAction.OpenDeleteParticipantModal(it)
                            )
                        }
                    } else {
                        null
                    },
                isOrganizer = isOrganizer,
                isCreator = isCreator,
                currentUserId = currentUserId,
                errorMessage = state.participantErrorMessage,
            )
            if (isEditing && isOrganizer) {
                TextButton(onClick = onExcluirViagemClick) {
                    Text(
                        text = "Excluir viagem",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        // 6. Rodapé fixo inferior
        CreateTripBottomBar(
            isLoading = state.isLoading,
            onSubmitClick = onSubmitClick,
            onSaveDraftClick = onBackClick,
            isEditing = isEditing,
            isCreator = isCreator,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
