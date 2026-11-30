package com.imd.tripsplit.di

import com.imd.tripsplit.data.remote.ActivityApiClient
import com.imd.tripsplit.data.remote.CobrancaApiClient
import com.imd.tripsplit.data.remote.ParticipantApiClient
import com.imd.tripsplit.data.remote.TripApiClient
import com.imd.tripsplit.data.repository.CobrancaRepositoryImpl
import com.imd.tripsplit.data.repository.DespesasRepositoryImpl
import com.imd.tripsplit.data.repository.TripRepositoryImpl
import com.imd.tripsplit.data.repository.UserRepositoryImpl
import com.imd.tripsplit.domain.repository.CobrancaRepository
import com.imd.tripsplit.domain.repository.DespesasRepository
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import com.imd.tripsplit.presentation.screens.home.HomeViewModel
import com.imd.tripsplit.presentation.screens.home.perfil.PerfilViewModel
import com.imd.tripsplit.presentation.screens.home.trip.CreateTripViewModel
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeAcertosViewModel
import com.imd.tripsplit.presentation.screens.home.trip.despesas.TelaDeDespesasViewModel
import com.imd.tripsplit.presentation.screens.home.trip.participants.TripParticipantsViewModel
import com.imd.tripsplit.presentation.screens.login.LoginViewModel
import com.imd.tripsplit.presentation.screens.login.cadastro.RegisterViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val dataModule: Module =
    module {
        single { ActivityApiClient() }
        single { ParticipantApiClient() }
        single { TripApiClient() }
        single { CobrancaApiClient() }

        single<UserRepository> { UserRepositoryImpl() }
        single<DespesasRepository> { DespesasRepositoryImpl() }
        single<CobrancaRepository> {
            CobrancaRepositoryImpl(apiClientProvider = { get() })
        }

        single<TripRepository> {
            TripRepositoryImpl(
                activityApiClientProvider = { get() },
                participantApiClientProvider = { get() },
                tripApiClientProvider = { get() },
            )
        }
    }

val presentationModule: Module =
    module {
        viewModel { LoginViewModel(repository = get()) }
        viewModel { RegisterViewModel(repository = get()) }
        viewModel { PerfilViewModel(repository = get()) }

        viewModel {
            HomeViewModel(
                tripRepository = get(),
                userRepository = get(),
                despesasRepository = get(),
                cobrancaRepository = get(),
            )
        }

        viewModel {
            TripParticipantsViewModel(
                repository = get(),
                userRepository = get(),
            )
        }

        viewModel { params ->
            CreateTripViewModel(
                tripRepository = get(),
                userRepository = get(),
                despesasRepository = get(),
                cobrancaRepository = get(),
                tripId = params.getOrNull<String>(),
            )
        }

        viewModel { (tripId: String) ->
            TelaDeDespesasViewModel(
                tripId = tripId,
                despesasRepository = get(),
                tripRepository = get(),
            )
        }

        viewModel { (tripId: String, despesaId: String) ->
            TelaDeAcertosViewModel(
                tripId = tripId,
                despesaId = despesaId,
                despesasRepository = get(),
                tripRepository = get(),
                userRepository = get(),
                cobrancaRepository = get(),
            )
        }
    }

val appModules: List<Module> = listOf(dataModule, presentationModule)

fun initKoin() {
    if (KoinPlatform.getKoinOrNull() == null) {
        startKoin {
            modules(appModules)
        }
    }
}
