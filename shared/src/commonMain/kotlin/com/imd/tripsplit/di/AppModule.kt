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
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

/**
 * Camada de dados: as implementações são ligadas às interfaces do domínio.
 */
val dataModule =
    module {
        single { ActivityApiClient() }
        single { ParticipantApiClient() }
        single { TripApiClient() }
        single { CobrancaApiClient() }

        single<UserRepository> { UserRepositoryImpl() }
        single<DespesasRepository> { DespesasRepositoryImpl() }
        single<CobrancaRepository> { CobrancaRepositoryImpl(apiClientProvider = { get() }) }
        single<TripRepository> {
            // Os clientes HTTP só são criados quando o repositório os usa pela primeira vez.
            TripRepositoryImpl(
                activityApiClientProvider = { get() },
                participantApiClientProvider = { get() },
                tripApiClientProvider = { get() },
            )
        }
    }

/**
 * Camada de apresentação: cada ViewModel recebe os repositórios pelo construtor.
 */
val presentationModule =
    module {
        viewModel { LoginViewModel(repository = get()) }
        viewModel { RegisterViewModel(repository = get()) }
        viewModel { PerfilViewModel(repository = get()) }
        viewModel { HomeViewModel(tripRepository = get(), userRepository = get(), cobrancaRepository = get()) }
        viewModel { TripParticipantsViewModel(repository = get(), userRepository = get()) }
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

/** Todos os módulos do aplicativo, montados num lugar só. */
val appModules = listOf(dataModule, presentationModule)

/**
 * Inicia o Koin uma única vez (idempotente: chamadas repetidas, como ao recriar a
 * Activity no Android, reaproveitam a instância já iniciada).
 */
fun initKoin() {
    if (KoinPlatform.getKoinOrNull() == null) {
        startKoin { modules(appModules) }
    }
}
