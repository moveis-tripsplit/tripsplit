package com.imd.tripsplit

import com.imd.tripsplit.domain.cobranca.CalculoDeAcertos
import com.imd.tripsplit.domain.cobranca.CobrancaNaoPermitida
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca
import com.imd.tripsplit.domain.cobranca.RegrasDeCobranca.Impedimento
import com.imd.tripsplit.domain.model.Cobranca
import com.imd.tripsplit.domain.model.Despesa
import com.imd.tripsplit.domain.model.PagamentoDespesa
import com.imd.tripsplit.domain.model.Participant
import com.imd.tripsplit.domain.model.StatusCobranca
import com.imd.tripsplit.domain.model.Trip
import com.imd.tripsplit.domain.model.TripActivity
import com.imd.tripsplit.domain.model.TripStatus
import com.imd.tripsplit.domain.model.User
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Regras do CU06 - Cobrar dívida. */
class CobrarDividaTest {
    private val hora = 60L * 60 * 1000

    // Ana pagou R$ 100,00 dividido igualmente entre Ana, Bruno e Carla.
    private val despesa =
        Despesa(
            id = "desp-1",
            tripId = "trip-1",
            activityId = "act-1",
            descricao = "Passeio de barco",
            valorTotal = 100.0,
            pagadorId = "ana",
            participantesIds = listOf("ana", "bruno", "carla"),
            data = "13/02/2027",
        )

    @Test
    fun divisaoIgualDistribuiOsCentavosQueSobram() {
        assertEquals(3334L, CalculoDeAcertos.devidoCentavos(despesa, "ana"))
        assertEquals(3333L, CalculoDeAcertos.devidoCentavos(despesa, "bruno"))
        assertEquals(3333L, CalculoDeAcertos.devidoCentavos(despesa, "carla"))
    }

    @Test
    fun pendenteDescontaPagamentosENaoValeParaQuemPagou() {
        val comPagamento = despesa.copy(pagamentos = listOf(PagamentoDespesa("p1", "bruno", 10.0)))

        assertEquals(2333L, CalculoDeAcertos.pendenteCentavos(comPagamento, "bruno"))
        assertEquals(0L, CalculoDeAcertos.pendenteCentavos(comPagamento, "ana"))
    }

    @Test
    fun responsavelCobraOValorPendente() {
        val cobranca = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), agora = 1_000L).getOrThrow()

        assertEquals(Cobranca.idPara("desp-1", "bruno"), cobranca.id)
        assertEquals("ana", cobranca.credorId)
        assertEquals("bruno", cobranca.devedorId)
        assertEquals(33.33, cobranca.valor)
        assertEquals("act-1", cobranca.activityId)
        assertEquals(StatusCobranca.PENDENTE, cobranca.status)
        assertEquals(1_000L, cobranca.criadaEm)
    }

    @Test
    fun soQuemPagouPodeCobrar() {
        val resultado = RegrasDeCobranca.cobrar(despesa, "carla", "bruno", emptyList(), agora = 0L)

        assertEquals(Impedimento.NaoEResponsavel, (resultado.exceptionOrNull() as CobrancaNaoPermitida).impedimento)
        assertEquals(Impedimento.NaoEResponsavel, RegrasDeCobranca.impedimentoParaCobrar(despesa, null, "bruno", emptyList(), 0L))
    }

    @Test
    fun naoCobraQuemEstaForaDaDivisaoNemQuemJaPagou() {
        val quitada = despesa.copy(pagamentos = listOf(PagamentoDespesa("p1", "bruno", 33.33)))

        assertEquals(Impedimento.NaoParticipaDaDivisao, RegrasDeCobranca.impedimentoParaCobrar(despesa, "ana", "diego", emptyList(), 0L))
        assertEquals(Impedimento.NaoParticipaDaDivisao, RegrasDeCobranca.impedimentoParaCobrar(despesa, "ana", "ana", emptyList(), 0L))
        assertEquals(Impedimento.SemValorPendente, RegrasDeCobranca.impedimentoParaCobrar(quitada, "ana", "bruno", emptyList(), 0L))
    }

    @Test
    fun cobrarDeNovoSoDepoisDe24Horas() {
        val primeira = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), agora = 0L).getOrThrow()

        val logoDepois = RegrasDeCobranca.impedimentoParaCobrar(despesa, "ana", "bruno", listOf(primeira), agora = 23 * hora)
        assertIs<Impedimento.CobradaRecentemente>(logoDepois)
        assertEquals(24 * hora, logoDepois.liberadaEm)

        val segunda = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", listOf(primeira), agora = 24 * hora).getOrThrow()
        assertEquals(primeira.id, segunda.id)
        assertEquals(24 * hora, segunda.criadaEm)
    }

    @Test
    fun cobrancaPagaNaoBloqueiaNovaCobranca() {
        val paga = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), agora = 0L).getOrThrow().copy(status = StatusCobranca.PAGA)

        assertNull(RegrasDeCobranca.impedimentoParaCobrar(despesa, "ana", "bruno", listOf(paga), agora = hora))
    }

    @Test
    fun pendenciaQuitadaNosAcertosMarcaACobrancaComoPaga() {
        val cobrancaBruno = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), 0L).getOrThrow()
        val cobrancaCarla = RegrasDeCobranca.cobrar(despesa, "ana", "carla", emptyList(), 0L).getOrThrow()
        val brunoPagou = despesa.copy(pagamentos = listOf(PagamentoDespesa("p1", "bruno", 33.33)))

        val quitadas = RegrasDeCobranca.cobrancasQuitadas(brunoPagou, listOf(cobrancaBruno, cobrancaCarla))

        assertEquals(listOf(cobrancaBruno.id), quitadas.map { it.id })
        assertTrue(quitadas.all { it.status == StatusCobranca.PAGA })
    }

    private val trip =
        Trip(
            id = "trip-1",
            title = "Praia 2027",
            destination = "Natal",
            status = TripStatus.UPCOMING,
            totalAmount = 100.0,
            myBalance = 0.0,
            startDate = "12/02/2027",
            endDate = "14/02/2027",
            participants =
                listOf(
                    Participant(id = "ana", name = "Ana", contactOrPix = "ana@pix.com"),
                    Participant(id = "bruno", name = "Bruno", email = "bruno@email.com", hasAccount = true),
                    Participant(id = "carla", name = "Carla", userId = "user-carla", hasAccount = true),
                ),
            activities = listOf(TripActivity(id = "act-1", title = "Barco em Pipa", dateHour = "", location = "")),
        )

    @Test
    fun pendenciasDoUsuarioMostramResponsavelViagemEAtividade() {
        val cobranca = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), 0L).getOrThrow()
        val bruno = User(id = "user-bruno", name = "Bruno", email = "BRUNO@email.com ", password = "")

        val pendencia = RegrasDeCobranca.pendenciasDoUsuario(bruno, listOf(trip), listOf(cobranca)).single()

        assertEquals("Ana", pendencia.nomeResponsavel)
        assertEquals("ana@pix.com", pendencia.pixResponsavel)
        assertEquals("Praia 2027", pendencia.tituloViagem)
        assertEquals("Barco em Pipa", pendencia.tituloAtividade)
        assertEquals(33.33, pendencia.valor)
    }

    @Test
    fun pendenciasIgnoramCobrancasDeOutrasPessoasEAsPagas() {
        val paraCarla = RegrasDeCobranca.cobrar(despesa, "ana", "carla", emptyList(), 0L).getOrThrow()
        val paraBrunoPaga = RegrasDeCobranca.cobrar(despesa, "ana", "bruno", emptyList(), 0L).getOrThrow().copy(status = StatusCobranca.PAGA)
        val bruno = User(id = "user-bruno", name = "Bruno", email = "bruno@email.com", password = "")
        val carla = User(id = "user-carla", name = "Carla", email = "carla@email.com", password = "")

        assertTrue(RegrasDeCobranca.pendenciasDoUsuario(bruno, listOf(trip), listOf(paraCarla, paraBrunoPaga)).isEmpty())
        assertEquals(1, RegrasDeCobranca.pendenciasDoUsuario(carla, listOf(trip), listOf(paraCarla, paraBrunoPaga)).size)
        assertTrue(RegrasDeCobranca.pendenciasDoUsuario(null, listOf(trip), listOf(paraCarla)).isEmpty())
    }
}
