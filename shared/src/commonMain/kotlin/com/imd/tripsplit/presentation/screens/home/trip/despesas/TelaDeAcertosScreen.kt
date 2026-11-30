
package com.imd.tripsplit.presentation.screens.home.trip.despesas

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imd.tripsplit.presentation.theme.BackgroundLight
import com.imd.tripsplit.presentation.theme.TextPrimaryDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDeAcertosScreen(
    viewModel: TelaDeAcertosViewModel,
    onVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val despesa = state.despesa

    if (despesa == null) {
        Text(text = "Despesa não encontrada.")
        return
    }

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    state.mensagem?.let { mensagem ->
        LaunchedEffect(mensagem) {
            snackbarHostState.showSnackbar(mensagem)
            viewModel.onMensagemExibida()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Acertos da despesa",
                        color = TextPrimaryDark,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onVoltar) {
                        Text("← Voltar", color = TextPrimaryDark)
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        }
    ) { padding ->
        TelaDeAcertosContent(
            despesa = despesa,
            participantes = state.participantes,
            onAtualizarDespesa = viewModel::atualizarDespesa,
            souResponsavel = state.souResponsavel,
            cobrancas = state.cobrancas,
            onCobrar = viewModel::cobrar,
            onConfirmarRecebimento = viewModel::confirmarRecebimento,
            onRecusarPagamento = viewModel::recusarPagamento,
            snackbarHostState = snackbarHostState,
            modifier = Modifier.padding(padding)
        )
    }
}
