package com.imd.tripsplit.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.imd.tripsplit.presentation.screens.home.HomeScreen
import com.imd.tripsplit.presentation.screens.home.HomeViewModel
import com.imd.tripsplit.presentation.screens.home.perfil.PerfilScreen
import com.imd.tripsplit.presentation.screens.home.perfil.PerfilViewModel
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripScreen
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripViewModel
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeAcertosScreen
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeAcertosViewModel
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeDespesasScreen
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeDespesasViewModel
import com.imd.tripsplit.presentation.screens.login.LoginScreen
import com.imd.tripsplit.presentation.screens.login.LoginViewModel
import com.imd.tripsplit.presentation.screens.login.cadastro.RegisterScreen
import com.imd.tripsplit.presentation.screens.login.cadastro.RegisterViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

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
                viewModel = koinViewModel<LoginViewModel>(),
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
                viewModel = koinViewModel<PerfilViewModel>(),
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
                viewModel = koinViewModel<RegisterViewModel>(),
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
                viewModel = koinViewModel<HomeViewModel>(),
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
                viewModel = koinViewModel<CreateTripViewModel> { parametersOf(args.tripId) },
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
                viewModel = koinViewModel<CreateTripViewModel>(),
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
                viewModel = koinViewModel<TelaDeDespesasViewModel> { parametersOf(args.tripId) },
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
                    koinViewModel<TelaDeAcertosViewModel> {
                        parametersOf(args.tripId, args.despesaId)
                    },
                onVoltar = {
                    navController.popBackStack()
                },
            )
        }
    }
}
