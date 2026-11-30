package com.imd.tripsplit.presentation.screens.home.trip.despesas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imd.tripsplit.domain.model.Despesa

@Composable
fun TelaDeDespesasScreen(
    viewModel: TelaDeDespesasViewModel,
    onVoltar: () -> Unit,
    onVerAcertos: (Despesa) -> Unit,
    modifier: Modifier = Modifier,
    onAdicionarDespesa: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TelaDeDespesasContent(
        nomeViagem = state.nomeViagem,
        despesas = state.despesas,
        participantes = state.participantes,
        totalViagem = state.totalViagem,
        meuSaldo = state.meuSaldo,
        onVoltar = onVoltar,
        onAdicionarDespesa = onAdicionarDespesa,
        onEditarDespesa = viewModel::editarDespesa,
        onExcluirDespesa = viewModel::excluirDespesa,
        onVerAcertos = onVerAcertos,
        tripId = state.tripId,
        onSalvarDespesa = viewModel::salvarDespesa,
        onTentarNovamente = viewModel::carregarDespesas,
        modifier = modifier
    )
}
