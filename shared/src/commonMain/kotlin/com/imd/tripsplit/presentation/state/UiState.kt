package com.imd.tripsplit.presentation.state

/**
 * Os quatro estados possíveis de uma tela que carrega dados.
 *
 * Por ser selada, todo `when` sobre [UiState] precisa tratar cada estado
 * explicitamente (sem `else`). Ao acrescentar um quinto estado, esses `when`
 * deixam de compilar até que o novo estado seja tratado na tela.
 */
sealed interface UiState<out T> {
    /** Os dados ainda estão sendo carregados. */
    data object Carregando : UiState<Nothing>

    /** O carregamento terminou, mas não há nenhum item para exibir. */
    data object Vazio : UiState<Nothing>

    /** O carregamento terminou com dados para exibir. */
    data class Sucesso<T>(
        val dados: T,
    ) : UiState<T>

    /** O carregamento falhou; a tela mostra [mensagem] e permite tentar de novo. */
    data class Erro(
        val mensagem: String,
    ) : UiState<Nothing>
}

/**
 * Converte uma lista carregada em [UiState.Vazio] (lista vazia) ou [UiState.Sucesso].
 */
fun <T> List<T>.toUiState(): UiState<List<T>> =
    if (isEmpty()) {
        UiState.Vazio
    } else {
        UiState.Sucesso(this)
    }
