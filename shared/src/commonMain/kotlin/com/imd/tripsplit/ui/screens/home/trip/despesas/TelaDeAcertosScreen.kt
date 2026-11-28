
package com.imd.tripsplit.ui.screens.home.trip.despesas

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.imd.tripsplit.model.Despesa
import com.imd.tripsplit.model.Participant
import com.imd.tripsplit.ui.theme.BackgroundLight
import com.imd.tripsplit.ui.theme.TextPrimaryDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDeAcertosScreen(
    despesa: Despesa,
    participantes: List<Participant>,
    onVoltar: () -> Unit,
    onAtualizarDespesa: (Despesa) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState =
        remember {
            SnackbarHostState()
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
            participantes = participantes,
            onAtualizarDespesa = onAtualizarDespesa,
            snackbarHostState = snackbarHostState,
            modifier = Modifier.padding(padding)
        )
    }
}
