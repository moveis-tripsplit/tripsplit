package com.imd.tripsplit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.imd.tripsplit.data.repository.CobrancaRepositoryImpl
import com.imd.tripsplit.data.repository.DespesasRepositoryImpl
import com.imd.tripsplit.data.repository.TripRepositoryImpl
import com.imd.tripsplit.data.repository.UserRepositoryImpl
import com.imd.tripsplit.di.appModules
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.KoinApplication
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertSame

/**
 * Monta os módulos do Koin e confere que cada peça do aplicativo é resolvida.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppModuleTest {
    private lateinit var app: KoinApplication
    private val viewModels = mutableListOf<ViewModel>()

    @BeforeTest
    fun setUp() {
        // Os ViewModels iniciam corrotinas no viewModelScope, que usa Dispatchers.Main.
        Dispatchers.setMain(UnconfinedTestDispatcher())
        app = koinApplication { modules(appModules) }
    }

    @AfterTest
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
        app.close()
        Dispatchers.resetMain()
    }

    private fun <T : ViewModel> track(viewModel: T): T = viewModel.also { viewModels += it }

    @Test
    fun repositoriosSaoLigadosAsImplementacoesDaCamadaDeDados() {
        val koin = app.koin

        assertIs<UserRepositoryImpl>(koin.get<UserRepository>())
        assertIs<TripRepositoryImpl>(koin.get<TripRepository>())
        assertIs<DespesasRepositoryImpl>(koin.get<DespesasRepository>())
        assertIs<CobrancaRepositoryImpl>(koin.get<CobrancaRepository>())
    }

    @Test
    fun repositoriosSaoUnicosNoAplicativo() {
        val koin = app.koin

        assertSame(koin.get<UserRepository>(), koin.get<UserRepository>())
        assertSame(koin.get<TripRepository>(), koin.get<TripRepository>())
        assertSame(koin.get<DespesasRepository>(), koin.get<DespesasRepository>())
        assertSame(koin.get<CobrancaRepository>(), koin.get<CobrancaRepository>())
    }

    @Test
    fun todosOsViewModelsSaoMontadosComSeusRepositorios() {
        val koin = app.koin

        track(koin.get<LoginViewModel>())
        track(koin.get<RegisterViewModel>())
        track(koin.get<PerfilViewModel>())
        track(koin.get<HomeViewModel>())
        track(koin.get<TripParticipantsViewModel>())
        track(koin.get<CreateTripViewModel>())
        track(koin.get<CreateTripViewModel> { parametersOf("trip-inexistente") })
        track(koin.get<TelaDeDespesasViewModel> { parametersOf("trip-1") })
        track(koin.get<TelaDeAcertosViewModel> { parametersOf("trip-1", "despesa-1") })
    }
}
