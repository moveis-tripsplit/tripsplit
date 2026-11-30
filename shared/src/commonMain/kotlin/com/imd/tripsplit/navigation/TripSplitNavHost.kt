package com.imd.tripsplit.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.imd.tripsplit.presentation.trip.expenses.TelaDeDespesasScreen
import com.imd.tripsplit.ui.screens.home.HomeScreen
import com.imd.tripsplit.ui.screens.home.HomeViewModel
import com.imd.tripsplit.ui.screens.home.perfil.PerfilScreen
import com.imd.tripsplit.ui.screens.home.perfil.PerfilViewModel
import com.imd.tripsplit.ui.screens.home.trip.CreateTripScreen
import com.imd.tripsplit.ui.screens.home.trip.CreateTripViewModel
import com.imd.tripsplit.ui.screens.home.trip.despesas.TelaDeAcertosScreen
import com.imd.tripsplit.ui.screens.home.trip.despesas.TelaDeAcertosViewModel
import com.imd.tripsplit.ui.screens.home.trip.despesas.TelaDeDespesasViewModel
import com.imd.tripsplit.ui.screens.login.LoginScreen
import com.imd.tripsplit.ui.screens.login.LoginViewModel
import com.imd.tripsplit.ui.screens.login.cadastro.RegisterScreen
import com.imd.tripsplit.ui.screens.login.cadastro.RegisterViewModel

@Composable
fun TripSplitNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Route.Login,
        modifier = modifier,
    ) {
        // LOGIN
        composable<Route.Login> {
            LoginScreen(
                viewModel = viewModel { LoginViewModel() },
                onLoginSuccess = {
                    navController.navigate(Route.Home) {
                        popUpTo<Route.Login> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegisterClick = {
                    navController.navigate(Route.Register)
                },
            )
        }

        // PERFIL
        composable<Route.Perfil> {
            PerfilScreen(
                viewModel = viewModel { PerfilViewModel() },
                onBackClick = {
                    navController.popBackStack()
                },
                onLogoutClick = {
                    navController.navigate(Route.Login) {
                        popUpTo<Route.Home> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
            )
        }

        // CADASTRO
        composable<Route.Register> {
            RegisterScreen(
                viewModel = viewModel { RegisterViewModel() },
                onRegisterSuccess = {
                    navController.navigate(Route.Home) {
                        popUpTo<Route.Login> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                },
            )
        }

        // HOME
        composable<Route.Home> {
            HomeScreen(
                viewModel = viewModel { HomeViewModel() },
                onNavigateToTripEdit = { tripId ->
                    navController.navigate(
                        Route.TripDetail(tripId = tripId)
                    )
                },
                onCreateTripClick = {
                    navController.navigate(Route.NewTrip)
                },
                onPerfilClick = {
                    navController.navigate(Route.Perfil)
                },
            )
        }

        // DETALHES / EDIÇÃO DA VIAGEM
        composable<Route.TripDetail>(
            deepLinks =
                listOf(
                    navDeepLink<Route.TripDetail>(
                        basePath = "tripsplit://trip",
                    )
                )
        ) { entry ->

            val args = entry.toRoute<Route.TripDetail>()

            CreateTripScreen(
                viewModel = viewModel { CreateTripViewModel(tripId = args.tripId) },
                onBackClick = {
                    navController.popBackStack()
                },
                onTripCreatedSuccess = {
                    navController.popBackStack()
                },
                onManageExpensesClick = { tripId ->
                    navController.navigate(
                        Route.TripExpenses(tripId = tripId)
                    )
                },
            )
        }

        // NOVA VIAGEM
        composable<Route.NewTrip> {
            CreateTripScreen(
                viewModel = viewModel { CreateTripViewModel() },
                onBackClick = {
                    navController.popBackStack()
                },
                onTripCreatedSuccess = {
                    navController.popBackStack()
                }
            )
        }

        // DESPESAS DA VIAGEM
        composable<Route.TripExpenses> { entry ->

            val args = entry.toRoute<Route.TripExpenses>()

            TelaDeDespesasScreen(
                viewModel = viewModel { TelaDeDespesasViewModel(tripId = args.tripId) },
                onVoltar = {
                    navController.popBackStack()
                },
                onAdicionarDespesa = {
                    // O modal é controlado pela própria tela.
                },
                onVerAcertos = { despesa ->
                    navController.navigate(
                        Route.DespesaAcertos(
                            tripId = args.tripId,
                            despesaId = despesa.id
                        )
                    )
                }
            )
        }

        // ACERTOS DE UMA DESPESA
        composable<Route.DespesaAcertos> { entry ->

            val args = entry.toRoute<Route.DespesaAcertos>()

            TelaDeAcertosScreen(
                viewModel =
                    viewModel {
                        TelaDeAcertosViewModel(
                            tripId = args.tripId,
                            despesaId = args.despesaId,
                        )
                    },
                onVoltar = {
                    navController.popBackStack()
                },
            )
        }
    }
}
