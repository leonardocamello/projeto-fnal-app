
package br.edu.ifpe.agroplay.ui

sealed interface UiState<out T> {
    data object Carregando : UiState<Nothing>
    data object Vazio : UiState<Nothing>
    data class Sucesso<T>(val data: T) : UiState<T>
    data class Erro(val message: String) : UiState<Nothing>
}
