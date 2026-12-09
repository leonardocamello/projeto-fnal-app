package br.edu.ifpe.agroplay.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ifpe.agroplay.data.local.AppDatabase
import br.edu.ifpe.agroplay.data.local.Fazenda
import br.edu.ifpe.agroplay.data.local.ItemEstoque
import br.edu.ifpe.agroplay.data.repository.ItemEstoqueRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ItemUiState(
    val id: Int = 0,
    val nome: String = "",
    val quantidade: String = "",
    val localArmazenamento: String = "",
    val fazendaId: Int? = null,
    val nomeErro: String? = null,
    val quantidadeErro: String? = null,
    val localErro: String? = null,
    val isEntryValid: Boolean = false,
    val isSaving: Boolean = false
)

data class FazendaUiState(
    val id: Int = 0,
    val proprietario: String = "",
    val fazenda: String = "",
    val localidade: String = "",
    val proprietarioErro: String? = null,
    val fazendaErro: String? = null,
    val localidadeErro: String? = null,
    val isSaving: Boolean = false
)

class InventoryViewModel(private val repository: ItemEstoqueRepository) : ViewModel() {

    private val _currentFazendaId = MutableStateFlow<Int?>(null)
    val currentFazendaId: StateFlow<Int?> = _currentFazendaId

    private val _retryTrigger = MutableStateFlow(0)

    var currentFazenda by mutableStateOf<Fazenda?>(null)
        private set

    @OptIn(ExperimentalCoroutinesApi::class)
    val inventoryUiState: StateFlow<UiState<List<ItemEstoque>>> =
        combine(_currentFazendaId, _retryTrigger) { id, _ -> id }
            .flatMapLatest { id ->
                if (id == null) flowOf(UiState.Sucesso(emptyList()))
                else repository.getItemsByFazendaStream(id)
                    .map { list ->
                        if (list.isEmpty()) UiState.Vazio
                        else UiState.Sucesso(list)
                    }
                    .onStart { emit(UiState.Carregando) }
                    .catch { e -> emit(UiState.Erro(e.message ?: "Erro ao carregar estoque")) }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Carregando
            )

    fun refreshInventory() {
        _retryTrigger.value += 1
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val fazendasUiState: StateFlow<UiState<List<Fazenda>>> =
        _retryTrigger.flatMapLatest { 
            repository.getAllFazendasStream()
                .map { list ->
                    if (list.isEmpty()) UiState.Vazio
                    else UiState.Sucesso(list)
                }
                .onStart { emit(UiState.Carregando) }
                .catch { e -> emit(UiState.Erro(e.message ?: "Erro ao carregar fazendas")) }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Carregando
        )

    var itemUiState by mutableStateOf(ItemUiState())
        private set

    var fazendaUiState by mutableStateOf(FazendaUiState())
        private set

    fun selectFazenda(id: Int) {
        viewModelScope.launch {
            val fazenda = repository.getFazendaById(id)
            currentFazenda = fazenda
            _currentFazendaId.value = id
        }
    }

    fun updateUiState(newItemUiState: ItemUiState) {
        itemUiState = newItemUiState.copy(
            nomeErro = if (newItemUiState.nome.isBlank()) "Informe o nome do item." else null,
            quantidadeErro = validateQuantidade(newItemUiState.quantidade),
            localErro = if (newItemUiState.localArmazenamento.isBlank()) "Informe onde o item está guardado." else null
        )
    }

    fun updateFazendaUiState(newFazendaUiState: FazendaUiState) {
        fazendaUiState = newFazendaUiState.copy(
            proprietarioErro = if (newFazendaUiState.proprietario.isBlank()) "Informe: proprietário" else null,
            fazendaErro = if (newFazendaUiState.fazenda.isBlank()) "Informe: fazenda" else null,
            localidadeErro = if (newFazendaUiState.localidade.isBlank()) "Informe: localidade" else null
        )
    }

    private fun validateQuantidade(qtd: String): String? {
        val value = qtd.toIntOrNull()
        return when {
            value == null -> "Use um número inteiro igual ou maior que zero."
            value < 0 -> "Use um número inteiro igual ou maior que zero."
            else -> null
        }
    }

    private fun validateInput(): Boolean {
        val nomeValido = itemUiState.nome.isNotBlank()
        val qtdValida = itemUiState.quantidade.toIntOrNull()?.let { it >= 0 } ?: false
        val localValido = itemUiState.localArmazenamento.isNotBlank()
        
        updateUiState(itemUiState)
        
        return nomeValido && qtdValida && localValido
    }

    private fun validateFazendaInput(): Boolean {
        val pValido = fazendaUiState.proprietario.isNotBlank()
        val fValido = fazendaUiState.fazenda.isNotBlank()
        val lValido = fazendaUiState.localidade.isNotBlank()
        
        updateFazendaUiState(fazendaUiState)
        
        return pValido && fValido && lValido
    }

    suspend fun saveItem(): Boolean {
        if (itemUiState.isSaving) return false
        return try {
            if (validateInput()) {
                itemUiState = itemUiState.copy(isSaving = true)
                repository.insertItem(itemUiState.toItemEstoque().copy(fazendaId = _currentFazendaId.value))
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        } finally {
            itemUiState = itemUiState.copy(isSaving = false)
        }
    }

    suspend fun updateItem(): Boolean {
        if (itemUiState.isSaving) return false
        return try {
            if (validateInput()) {
                itemUiState = itemUiState.copy(isSaving = true)
                repository.updateItem(itemUiState.toItemEstoque())
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        } finally {
            itemUiState = itemUiState.copy(isSaving = false)
        }
    }

    suspend fun deleteItem(): Boolean {
        if (itemUiState.isSaving) return false
        return try {
            itemUiState = itemUiState.copy(isSaving = true)
            repository.deleteItem(itemUiState.toItemEstoque())
            true
        } catch (e: Exception) {
            false
        } finally {
            itemUiState = itemUiState.copy(isSaving = false)
        }
    }

    suspend fun saveFazenda(): Boolean {
        if (fazendaUiState.isSaving) return false
        return try {
            if (validateFazendaInput()) {
                fazendaUiState = fazendaUiState.copy(isSaving = true)
                val id = repository.insertFazenda(fazendaUiState.toFazenda())
                selectFazenda(id.toInt())
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        } finally {
            fazendaUiState = fazendaUiState.copy(isSaving = false)
        }
    }

    fun loadItem(item: ItemEstoque) {
        itemUiState = item.toItemUiState()
    }

    fun resetUiState() {
        itemUiState = ItemUiState()
    }

    fun resetFazendaUiState() {
        fazendaUiState = FazendaUiState()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as android.app.Application)
                val database = AppDatabase.getDatabase(application)
                InventoryViewModel(ItemEstoqueRepository(database.itemEstoqueDao()))
            }
        }
    }
}

fun ItemEstoque.toItemUiState(): ItemUiState = ItemUiState(
    id = id,
    nome = nome,
    quantidade = quantidade.toString(),
    localArmazenamento = localArmazenamento,
    fazendaId = fazendaId
)

fun ItemUiState.toItemEstoque(): ItemEstoque = ItemEstoque(
    id = id,
    nome = nome.trim(),
    quantidade = quantidade.toIntOrNull() ?: 0,
    localArmazenamento = localArmazenamento.trim(),
    fazendaId = fazendaId
)

fun FazendaUiState.toFazenda(): Fazenda = Fazenda(
    id = id,
    proprietario = proprietario.trim(),
    fazenda = fazenda.trim(),
    localidade = localidade.trim()
)
