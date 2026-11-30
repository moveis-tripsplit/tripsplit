
package com.imd.tripsplit.presentation.screens.home.trip.despesas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.presentation.components.ErrorState
import com.imd.tripsplit.presentation.components.LoadingState
import com.imd.tripsplit.presentation.screens.home.trip.despesas.componentsDespesas.DespesaCard
import com.imd.tripsplit.presentation.screens.home.trip.despesas.componentsDespesas.ModalCadastroDespesa
import com.imd.tripsplit.presentation.screens.home.trip.despesas.componentsDespesas.ResumoFinanceiro
import com.imd.tripsplit.presentation.state.UiState
import com.imd.tripsplit.presentation.theme.BackgroundDark
import com.imd.tripsplit.presentation.theme.SpacingLG
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingSM
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.sp
import com.imd.tripsplit.presentation.theme.RadiusMD

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaDeDespesasContent(
    nomeViagem: String,
    despesas: UiState<List<Despesa>>,
    participantes: List<Participant>,
    totalViagem: Double,
    meuSaldo: Double,
    onVoltar: () -> Unit,
    onAdicionarDespesa: () -> Unit,
    onEditarDespesa: (Despesa) -> Unit,
    onExcluirDespesa: (Despesa) -> Unit,
    tripId: String = "",
    onSalvarDespesa: (Despesa) -> Unit = {},
    onVerAcertos: (Despesa) -> Unit,
    modifier: Modifier = Modifier,
    onTentarNovamente: () -> Unit = {},
) {
    var mostrarModal by remember {
        mutableStateOf(false)
    }

    var despesaEmEdicao by remember {
        mutableStateOf<Despesa?>(null)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Despesas $nomeViagem",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    Card(
                        onClick = onVoltar,
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(RadiusMD),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "←",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.clearAndSetSemantics {
                                    contentDescription = "Voltar"
                                },
                            )
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    despesaEmEdicao = null
                    mostrarModal = true
                    onAdicionarDespesa()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(text = "+ Cadastrar despesa", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->

        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal =
                                if (isWideScreen) {
                                    SpacingLG
                                } else {
                                    SpacingSM
                                }
                        )
                        .widthIn(max = 840.dp)
                        .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(SpacingLG)
            ) {
                // RESUMO FINANCEIRO
                if (isWideScreen) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpacingMD)
                    ) {
                        ResumoFinanceiro(
                            titulo = "Total da viagem",
                            valor = totalViagem,
                            modifier = Modifier.weight(1f)
                        )

                        ResumoFinanceiro(
                            titulo = "Meu saldo",
                            valor = meuSaldo,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(SpacingMD)
                    ) {
                        ResumoFinanceiro(
                            titulo = "Total da viagem",
                            valor = totalViagem,
                            modifier = Modifier.fillMaxWidth()
                        )

                        ResumoFinanceiro(
                            titulo = "Meu saldo",
                            valor = meuSaldo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text(
                    text = "Despesas cadastradas",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )

                // Uma composição por estado; sem `else`, um novo estado em UiState
                // faz este `when` deixar de compilar até ser tratado aqui.
                when (despesas) {
                    UiState.Carregando ->
                        LoadingState(
                            description = "Carregando despesas da viagem…",
                            modifier = Modifier.weight(1f),
                        )

                    UiState.Vazio ->
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Nenhuma despesa cadastrada",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Adicione uma despesa para começar a organizar os gastos da viagem.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                    is UiState.Sucesso ->
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(SpacingMD),
                            contentPadding =
                                PaddingValues(
                                    bottom = 88.dp
                                )
                        ) {
                            items(
                                items = despesas.dados,
                                key = { it.id }
                            ) { despesa ->

                                DespesaCard(
                                    despesa = despesa,
                                    participantes = participantes,
                                    onVerAcertos = {
                                        onVerAcertos(despesa)
                                    },
                                    onEditar = {
                                        despesaEmEdicao = despesa
                                        mostrarModal = true
                                    },
                                    onExcluir = {
                                        onExcluirDespesa(despesa)
                                    }
                                )
                            }
                        }

                    is UiState.Erro ->
                        ErrorState(
                            title = "Não foi possível carregar as despesas",
                            message = despesas.mensagem,
                            onRetry = onTentarNovamente,
                            modifier = Modifier.weight(1f),
                        )
                }
            }
        }
    }

    // MODAL DE CADASTRO E EDIÇÃO
    if (mostrarModal) {
        ModalCadastroDespesa(
            participantes = participantes,
            tripId = tripId,
            despesa = despesaEmEdicao,
            onFechar = {
                mostrarModal = false
                despesaEmEdicao = null
            },
            onSalvar = { despesaAtualizada ->

                if (despesaEmEdicao != null) {
                    onEditarDespesa(despesaAtualizada)
                } else {
                    onSalvarDespesa(despesaAtualizada)
                }

                mostrarModal = false
                despesaEmEdicao = null
            }
        )
    }
}
