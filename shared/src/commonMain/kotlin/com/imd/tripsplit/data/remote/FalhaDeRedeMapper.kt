package com.imd.tripsplit.data.remote

import com.imd.tripsplit.domain.error.FalhaDeRede
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Traduz as exceções do Ktor nas falhas com nome do domínio.
 *
 * - Sem conexão: servidor inalcançável, endereço não resolvido ou tempo esgotado.
 * - Resposta inválida: código HTTP fora de 2xx (com `expectSuccess = true`) ou corpo que não pôde ser lido.
 *
 * Exceções que não são de rede (por exemplo, regras de negócio locais) são devolvidas sem alteração.
 */
fun Throwable.toFalhaDeRede(): Throwable =
    when (this) {
        is FalhaDeRede -> this

        is ResponseException -> FalhaDeRede.RespostaInvalida(statusCode = response.status.value, cause = this)

        is SerializationException,
        is ContentConvertException,
        is NoTransformationFoundException,
        -> FalhaDeRede.RespostaInvalida(cause = this)

        is HttpRequestTimeoutException,
        is ConnectTimeoutException,
        is SocketTimeoutException,
        is UnresolvedAddressException,
        is IOException,
        -> FalhaDeRede.SemConexao(cause = this)

        else -> this
    }

/** Aplica [toFalhaDeRede] à falha de um [Result], mantendo o sucesso como está. */
fun <T> Result<T>.traduzirFalhaDeRede(): Result<T> = fold(onSuccess = { Result.success(it) }, onFailure = { Result.failure(it.toFalhaDeRede()) })
