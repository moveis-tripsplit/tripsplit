package com.imd.tripsplit.fakes

import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.CobrancaRepository
import com.imd.tripsplit.domain.repository.DespesasRepository
import com.imd.tripsplit.domain.repository.TripRepository
import com.imd.tripsplit.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Dublê de [TripRepository] para testes de ViewModel: guarda as viagens em memória
 * e devolve, nas operações com o backend, o resultado configurado pelo teste.
 */
class FakeTripRepository(
    initialTrips: List<Trip> = emptyList(),
) : TripRepository {
    private val _trips = MutableStateFlow(initialTrips)
    override val trips: StateFlow<List<Trip>> = _trips

    /** Resultado devolvido por [refreshTrips]; por padrão, sucesso sem alterar os dados locais. */
    var refreshResult: Result<List<Trip>>? = null

    /** Resultado devolvido por [syncPendingActivities] (salvar no backend). */
    var syncResult: Result<Unit> = Result.success(Unit)

    var refreshCalls = 0
        private set

    override suspend fun refreshTrips(): Result<List<Trip>> {
        refreshCalls++
        return refreshResult ?: Result.success(_trips.value)
    }

    override fun addTrip(trip: Trip) {
        _trips.update { listOf(trip) + it }
    }

    override fun getTrip(id: String): Trip? = _trips.value.find { it.id == id }

    override fun excluirViagem(tripId: String): Result<Unit> {
        if (getTrip(tripId) == null) {
            return Result.failure(IllegalStateException("Viagem não encontrada."))
        }

        _trips.update { viagens -> viagens.filterNot { it.id == tripId } }
        return Result.success(Unit)
    }

    override fun updateTrip(
        updated: Trip,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Trip> {
        _trips.update { list -> list.map { if (it.id == updated.id) updated else it } }
        return Result.success(updated)
    }

    override fun getTripsForCurrentUser(): List<Trip> = _trips.value

    override suspend fun fetchActivities(tripId: String): Result<List<TripActivity>> = Result.success(emptyList())

    override suspend fun createActivity(
        tripId: String,
        activity: TripActivity,
    ): Result<TripActivity> = Result.success(activity)

    override suspend fun updateActivity(
        tripId: String,
        activity: TripActivity,
    ): Result<TripActivity> = Result.success(activity)

    override suspend fun deleteActivity(
        tripId: String,
        activityId: String,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun syncPendingActivities(
        tripId: String,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Unit> = syncResult

    override fun findUserByEmail(email: String): User? = null

    override fun getParticipants(tripId: String): List<Participant> = getTrip(tripId)?.participants.orEmpty()

    override suspend fun addParticipant(
        tripId: String,
        participant: Participant,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Participant> = Result.success(participant)

    override suspend fun updateParticipant(
        tripId: String,
        participant: Participant,
        requesterUserId: String?,
        requesterEmail: String?,
    ): Result<Participant> = Result.success(participant)

    override suspend fun removeParticipant(
        tripId: String,
        participantId: String,
        requesterUserId: String?,
        requesterEmail: String?,
        hasFinancialPending: Boolean,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun syncParticipants(tripId: String): Result<List<Participant>> = Result.success(getParticipants(tripId))
}

/** Dublê de [UserRepository] com um usuário logado opcional. */
class FakeUserRepository(
    user: User? = null,
) : UserRepository {
    override val currentUser: StateFlow<User?> = MutableStateFlow(user)

    override fun register(
        name: String,
        email: String,
        password: String,
        birthDate: String?,
    ): Result<User> = Result.failure(UnsupportedOperationException())

    override fun login(
        email: String,
        password: String,
    ): Result<User> = Result.failure(UnsupportedOperationException())

    override fun logout() = Unit

    override fun isLoggedIn(): Boolean = currentUser.value != null
}

/** Dublê de [DespesasRepository] em memória (sem despesas, por padrão). */
class FakeDespesasRepository(
    iniciais: List<Despesa> = emptyList(),
) : DespesasRepository {
    val despesas = MutableStateFlow(iniciais)

    override fun observarDespesas(tripId: String): Flow<List<Despesa>> = despesas.map { lista -> lista.filter { it.tripId == tripId } }

    override suspend fun temDespesas(tripId: String): Boolean = despesas.value.any { it.tripId == tripId }

    override fun observarTotaisPorViagem(): Flow<Map<String, Double>> =
        despesas.map { lista ->
            lista.groupBy { it.tripId }
                .mapValues { (_, despesasDaViagem) ->
                    despesasDaViagem.sumOf { it.valorTotal }
                }
        }

    override suspend fun buscarPorId(id: String): Despesa? = despesas.value.find { it.id == id }

    override suspend fun adicionar(despesa: Despesa) {
        despesas.update { it + despesa }
    }

    override suspend fun atualizar(despesa: Despesa) {
        despesas.update { lista -> lista.map { if (it.id == despesa.id) despesa else it } }
    }

    override suspend fun excluir(id: String) {
        despesas.update { lista -> lista.filterNot { it.id == id } }
    }
}

/** Dublê de [CobrancaRepository] em memória; [falhaAoEnviar] simula falhas no envio ao backend. */
class FakeCobrancaRepository(
    iniciais: List<Cobranca> = emptyList(),
) : CobrancaRepository {
    private val _cobrancas = MutableStateFlow(iniciais)
    override val cobrancas: StateFlow<List<Cobranca>> = _cobrancas

    var atualizarCalls = 0
        private set

    /** Quando preenchido, [salvar] guarda a cobrança mas devolve esta falha (como sem conexão). */
    var falhaAoEnviar: Throwable? = null

    override suspend fun atualizar(): Result<Unit> {
        atualizarCalls++
        return Result.success(Unit)
    }

    override suspend fun salvar(cobranca: Cobranca): Result<Cobranca> {
        _cobrancas.update { lista -> lista.filterNot { it.id == cobranca.id } + cobranca }
        return falhaAoEnviar?.let { Result.failure(it) } ?: Result.success(cobranca)
    }
}
