package com.imd.tripsplit.domain.error

/**
 * Falhas de rede com nome, conhecidas pelo domínio.
 *
 * A camada de dados traduz as exceções da biblioteca HTTP nestas falhas,
 * e a apresentação escolhe uma mensagem para cada uma. Por ser selada,
 * todo `when` sobre [FalhaDeRede] trata cada caso explicitamente.
 */
sealed class FalhaDeRede(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    /** O servidor não pôde ser alcançado: sem internet, backend parado, endereço inválido ou tempo esgotado. */
    class SemConexao(
        cause: Throwable? = null,
    ) : FalhaDeRede("Sem conexão com o servidor.", cause)

    /**
     * O servidor respondeu, mas a resposta não pôde ser usada: código de erro HTTP
     * (4xx/5xx, informado em [statusCode]) ou corpo em formato inesperado ([statusCode] nulo).
     */
    class RespostaInvalida(
        val statusCode: Int? = null,
        cause: Throwable? = null,
    ) : FalhaDeRede(
            if (statusCode != null) "O servidor respondeu com erro HTTP $statusCode." else "O servidor enviou uma resposta inválida.",
            cause,
        )
}
