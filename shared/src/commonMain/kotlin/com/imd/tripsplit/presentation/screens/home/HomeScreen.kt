package com.imd.tripsplit.presentation.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.imd.tripsplit.domain.cobranca.Pendencia
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripFilter
import com.imd.tripsplit.domain.model.TripStatus
import com.imd.tripsplit.presentation.components.AvisoDePendencias
import com.imd.tripsplit.presentation.components.EmptyState
import com.imd.tripsplit.presentation.components.ErrorState
import com.imd.tripsplit.presentation.components.FilterChipRow
import com.imd.tripsplit.presentation.components.LoadingState
import com.imd.tripsplit.presentation.components.NetworkWarning
import com.imd.tripsplit.presentation.components.TripCard
import com.imd.tripsplit.presentation.components.TripSplitIcons
import com.imd.tripsplit.presentation.components.TripSplitLogo
import com.imd.tripsplit.presentation.components.TripSummaryDialog
import com.imd.tripsplit.presentation.state.UiState
import com.imd.tripsplit.presentation.theme.SpacingLG
import com.imd.tripsplit.presentation.theme.SpacingMD
import com.imd.tripsplit.presentation.theme.SpacingSM
import com.imd.tripsplit.presentation.theme.TripSplitTheme

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToTripEdit: (tripId: String) -> Unit,
    onCreateTripClick: () -> Unit,
    onPerfilClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        viagens = state.viagens,
        selectedFilter = state.selectedFilter,
        summaryTrip = state.summaryTrip,
        avisoDeRede = state.avisoDeRede,
        pendencias = state.pendencias,
        valorAPagarPorViagem = state.valorAPagarPorViagem,
        onFilterSelected = viewModel::onFilterSelected,
        onShowTripSummary = viewModel::onShowTripSummary,
        onDismissTripSummary = viewModel::onDismissTripSummary,
        onRetry = viewModel::carregarViagens,
        onNavigateToTripEdit = onNavigateToTripEdit,
        onCreateTripClick = onCreateTripClick,
        onPerfilClick = onPerfilClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    viagens: UiState<List<Trip>>,
    selectedFilter: TripFilter,
    summaryTrip: Trip?,
    onFilterSelected: (TripFilter) -> Unit,
    onShowTripSummary: (Trip) -> Unit,
    onDismissTripSummary: () -> Unit,
    onRetry: () -> Unit,
    onNavigateToTripEdit: (tripId: String) -> Unit,
    onCreateTripClick: () -> Unit,
    onPerfilClick: () -> Unit,
    modifier: Modifier = Modifier,
    avisoDeRede: String? = null,
    pendencias: List<Pendencia> = emptyList(),
    valorAPagarPorViagem: Map<String, Double> = emptyMap(),
) {
    val scheme = MaterialTheme.colorScheme
    val appTitle =
        buildAnnotatedString {
            withStyle(SpanStyle(color = scheme.onBackground, fontWeight = FontWeight.Bold)) { append("Trip") }
            withStyle(SpanStyle(color = scheme.primary, fontWeight = FontWeight.Bold)) { append("Split") }
        }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingSM),
                    ) {
                        TripSplitLogo(size = 36.dp)
                        Text(text = appTitle, fontSize = 22.sp)
                    }
                },
                actions = {
                    FilledIconButton(
                        onClick = onPerfilClick,
                        modifier = Modifier.padding(end = SpacingSM),
                        shape = CircleShape,
                        colors =
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = scheme.primaryContainer,
                                contentColor = scheme.onPrimaryContainer,
                            ),
                    ) {
                        Icon(
                            imageVector = TripSplitIcons.User,
                            contentDescription = "Abrir perfil",
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateTripClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text(
                    text = "+ Nova viagem",
                    fontSize = 14.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = if (isWideScreen) SpacingSM else SpacingLG)
                        .widthIn(max = 840.dp)
                        .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(SpacingLG),
            ) {
                avisoDeRede?.let { aviso ->
                    NetworkWarning(
                        message = aviso,
                        onRetry = onRetry,
                        modifier = Modifier.padding(top = SpacingSM),
                    )
                }

                AvisoDePendencias(
                    pendencias = pendencias,
                    onAbrirViagem = onNavigateToTripEdit,
                    modifier = Modifier.padding(top = SpacingSM),
                )

                // Uma composição por estado; sem `else`, um novo estado em UiState
                // faz este `when` deixar de compilar até ser tratado aqui.
                when (viagens) {
                    UiState.Carregando ->
                        LoadingState(
                            description = "Carregando suas viagens…",
                            modifier = Modifier.weight(1f),
                        )

                    UiState.Vazio ->
                        EmptyState(
                            title = "Nenhuma viagem por aqui",
                            message = "Você ainda não possui viagens. Crie a primeira para começar a dividir os gastos.",
                            actionText = "Criar Viagem",
                            onAction = onCreateTripClick,
                            modifier = Modifier.weight(1f),
                        )

                    is UiState.Sucesso ->
                        TripList(
                            trips = viagens.dados,
                            valorAPagarPorViagem = valorAPagarPorViagem,
                            selectedFilter = selectedFilter,
                            onFilterSelected = onFilterSelected,
                            onShowTripSummary = onShowTripSummary,
                            onNavigateToTripEdit = onNavigateToTripEdit,
                            onCreateTripClick = onCreateTripClick,
                            modifier = Modifier.weight(1f),
                        )

                    is UiState.Erro ->
                        ErrorState(
                            title = "Não foi possível carregar suas viagens",
                            message = viagens.mensagem,
                            onRetry = onRetry,
                            modifier = Modifier.weight(1f),
                        )
                }
            }
        }
    }

    summaryTrip?.let { trip ->
        TripSummaryDialog(
            trip = trip,
            onDismiss = onDismissTripSummary,
        )
    }
}

@Composable
private fun TripList(
    trips: List<Trip>,
    valorAPagarPorViagem: Map<String, Double>,
    selectedFilter: TripFilter,
    onFilterSelected: (TripFilter) -> Unit,
    onShowTripSummary: (Trip) -> Unit,
    onNavigateToTripEdit: (tripId: String) -> Unit,
    onCreateTripClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredTrips = trips.filteredBy(selectedFilter)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SpacingLG),
    ) {
        FilterChipRow(
            selected = selectedFilter,
            onSelected = onFilterSelected,
            modifier = Modifier.fillMaxWidth().padding(top = SpacingSM),
        )
        if (filteredTrips.isEmpty()) {
            EmptyState(
                title = "Nenhuma viagem encontrada",
                message = "Você ainda não possui viagens nesta categoria.",
                actionText = "Criar Viagem",
                onAction = onCreateTripClick,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(SpacingMD),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                items(filteredTrips, key = { it.id }) { trip ->
                    TripCard(
                        trip = trip,
                        valorAPagar = valorAPagarPorViagem[trip.id] ?: 0.0,
                        onClick = {
                            if (trip.status == TripStatus.FINISHED) {
                                // Abre o resumo em tela sobreposta (Diálogo)
                                onShowTripSummary(trip)
                            } else {
                                // Redireciona para a página de edição/detalhes da viagem em andamento/futura
                                onNavigateToTripEdit(trip.id)
                            }
                        },
                    )
                }
            }
        }
    }
}

// ====================================================
// Previews dos quatro estados da lista de viagens
// ====================================================

@Composable
private fun HomeContentPreview(
    viagens: UiState<List<Trip>>,
    avisoDeRede: String? = null,
) {
    TripSplitTheme {
        HomeContent(
            viagens = viagens,
            selectedFilter = TripFilter.ALL,
            summaryTrip = null,
            onFilterSelected = {},
            onShowTripSummary = {},
            onDismissTripSummary = {},
            onRetry = {},
            onNavigateToTripEdit = {},
            onCreateTripClick = {},
            onPerfilClick = {},
            avisoDeRede = avisoDeRede,
        )
    }
}

@Preview
@Composable
fun HomeCarregandoPreview() {
    HomeContentPreview(UiState.Carregando)
}

@Preview
@Composable
fun HomeVazioPreview() {
    HomeContentPreview(UiState.Vazio)
}

@Preview
@Composable
fun HomeSucessoPreview() {
    HomeContentPreview(
        UiState.Sucesso(
            listOf(
                Trip(
                    id = "preview-1",
                    title = "Fim de semana em Natal",
                    destination = "Natal",
                    status = TripStatus.UPCOMING,
                    totalAmount = 1200.0,
                    myBalance = -150.0,
                    startDate = "10/01/2027",
                    endDate = "12/01/2027",
                ),
            ),
        ),
    )
}

@Preview
@Composable
fun HomeSemConexaoComDadosLocaisPreview() {
    HomeContentPreview(
        viagens =
            UiState.Sucesso(
                listOf(
                    Trip(
                        id = "preview-2",
                        title = "Chapada Diamantina",
                        destination = "Lençóis",
                        status = TripStatus.UPCOMING,
                        totalAmount = 2400.0,
                        myBalance = 0.0,
                        startDate = "10/07/2027",
                        endDate = "15/07/2027",
                    ),
                ),
            ),
        avisoDeRede = "Sem conexão com o servidor. Verifique sua internet e se o backend está no ar.",
    )
}

@Preview
@Composable
fun HomeErroPreview() {
    HomeContentPreview(UiState.Erro("Verifique sua conexão e tente novamente."))
}
