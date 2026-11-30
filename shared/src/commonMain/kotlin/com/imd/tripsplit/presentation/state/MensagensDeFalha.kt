package com.imd.tripsplit.presentation.state

import com.imd.tripsplit.domain.error.FalhaDeRede

// Uma mensagem para cada falha de rede. O `when` sobre FalhaDeRede não tem `else`:
// uma falha nova no domínio obriga a escrever a sua mensagem aqui.

/** Mensagem exibida quando buscar dados no backend falha. */
fun mensagemAoCarregar(erro: Throwable): String =
    when (erro) {
        is FalhaDeRede ->
            when (erro) {
                is FalhaDeRede.SemConexao ->
                    "Sem conexão com o servidor. Verifique sua internet e se o backend está no ar."
                is FalhaDeRede.RespostaInvalida ->
                    erro.statusCode?.let { "O servidor respondeu com erro (HTTP $it). Tente de novo em instantes." }
                        ?: "O servidor enviou uma resposta inválida. Tente de novo em instantes."
            }
        else -> erro.message ?: "Não foi possível carregar os dados."
    }

/** Mensagem exibida quando salvar no backend falha; os dados continuam salvos no aparelho. */
fun mensagemAoSalvar(erro: Throwable): String =
    when (erro) {
        is FalhaDeRede ->
            when (erro) {
                is FalhaDeRede.SemConexao ->
                    "A viagem foi salva neste aparelho, mas não há conexão com o servidor. " +
                        "Tente de novo quando a conexão voltar."
                is FalhaDeRede.RespostaInvalida ->
                    erro.statusCode?.let {
                        "A viagem foi salva neste aparelho, mas o servidor respondeu com erro (HTTP $it). " +
                            "Tente de novo em instantes."
                    } ?: "A viagem foi salva neste aparelho, mas o servidor enviou uma resposta inválida. Tente de novo em instantes."
            }
        else -> "A viagem foi salva neste aparelho. A sincronização do roteiro ficou pendente. ${erro.message.orEmpty()}".trim()
    }
