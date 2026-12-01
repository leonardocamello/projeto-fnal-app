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
import br.edu.ifpe.agroplay.data.local.Usuario
import br.edu.ifpe.agroplay.data.repository.ItemEstoqueRepository
import br.edu.ifpe.agroplay.data.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val nomeCompleto: String = "",
    val nomeUsuario: String = "",
    val senha: String = "",
    val confirmarSenha: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ItemUiState(
    val id: Int = 0,
    val nome: String = "",
    val quantidade: String = "",
    val localArmazenamento: String = "",
    val fazendaId: Int? = null,
    val isSaving: Boolean = false,
    val nomeErro: String? = null,
    val quantidadeErro: String? = null,
    val localErro: String? = null
)

data class FazendaUiState(
    val id: Int = 0,
    val proprietario: String = "",
    val fazenda: String = "",
    val localidade: String = "",
    val isSaving: Boolean = false,
    val proprietarioErro: String? = null,
    val fazendaErro: String? = null,
    val localidadeErro: String? = null
)

class InventoryViewModel(
    private val repository: ItemEstoqueRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _currentUserId = MutableStateFlow(userRepository.getSessionUserId())
    val currentUserId: StateFlow<Int> = _currentUserId

    val currentUser: StateFlow<Usuario?> = _currentUserId
        .flatMapLatest { id ->
            if (id == -1) flowOf(null)
            else userRepository.getUsuarioByIdStream(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _currentFazendaId = MutableStateFlow<Int?>(null)
    val currentFazendaId: StateFlow<Int?> = _currentFazendaId

    private val _retryTrigger = MutableStateFlow(0)

    var currentFazenda by mutableStateOf<Fazenda?>(null)
        private set

    @OptIn(ExperimentalCoroutinesApi::class)
    val inventoryUiState: StateFlow<UiState<List<ItemEstoque>>> =
        combine(_currentFazendaId, _retryTrigger) { id, _ -> id }
            .flatMapLatest { id ->
                if (id == null) flowOf(UiState.Success(emptyList()))
                else repository.getItemsByFazendaStream(id)
                    .map { list ->
                        if (list.isEmpty()) UiState.Empty
                        else UiState.Success(list)
                    }
                    .onStart { emit(UiState.Loading) }
                    .catch { e -> emit(UiState.Error(e.message ?: "Erro ao carregar estoque")) }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    fun refreshInventory() {
        _retryTrigger.value += 1
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val fazendasUiState: StateFlow<UiState<List<Fazenda>>> =
        combine(_currentUserId, _retryTrigger) { userId, _ -> userId }
            .flatMapLatest { userId ->
                if (userId == -1) flowOf(UiState.Empty)
                else repository.getFazendasByUserStream(userId)
                    .map { list ->
                        if (list.isEmpty()) UiState.Empty
                        else UiState.Success(list)
                    }
                    .onStart { emit(UiState.Loading) }
                    .catch { e -> emit(UiState.Error(e.message ?: "Erro ao carregar fazendas")) }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = UiState.Loading
            )

    var itemUiState by mutableStateOf(ItemUiState())
        private set

    var fazendaUiState by mutableStateOf(FazendaUiState())
        private set

    var authUiState by mutableStateOf(AuthUiState())
        private set

    fun updateAuthUiState(newState: AuthUiState) {
        authUiState = newState
    }

    suspend fun login(): Boolean {
        if (authUiState.nomeUsuario.isBlank() || authUiState.senha.isBlank()) {
            authUiState = authUiState.copy(error = "Preencha todos os campos")
            return false
        }
        authUiState = authUiState.copy(isLoading = true, error = null)
        val user = userRepository.getUsuarioByUsername(authUiState.nomeUsuario)
        return if (user != null && user.senhaHash == userRepository.hashPassword(authUiState.senha)) {
            userRepository.saveSession(user.id)
            _currentUserId.value = user.id
            authUiState = authUiState.copy(isLoading = false)
            true
        } else {
            authUiState = authUiState.copy(isLoading = false, error = "Usuário ou senha incorretos")
            false
        }
    }

    suspend fun signUp(): Boolean {
        if (authUiState.nomeCompleto.isBlank() || authUiState.nomeUsuario.isBlank() || 
            authUiState.senha.isBlank() || authUiState.confirmarSenha.isBlank()) {
            authUiState = authUiState.copy(error = "Preencha todos os campos")
            return false
        }
        if (authUiState.senha != authUiState.confirmarSenha) {
            authUiState = authUiState.copy(error = "As senhas não coincidem")
            return false
        }
        authUiState = authUiState.copy(isLoading = true, error = null)
        val existing = userRepository.getUsuarioByUsername(authUiState.nomeUsuario)
        if (existing != null) {
            authUiState = authUiState.copy(isLoading = false, error = "Nome de usuário já cadastrado")
            return false
        }

        val newUser = Usuario(
            nomeCompleto = authUiState.nomeCompleto,
            nomeUsuario = authUiState.nomeUsuario,
            senhaHash = userRepository.hashPassword(authUiState.senha)
        )
        val id = userRepository.insertUsuario(newUser)
        userRepository.saveSession(id.toInt())
        _currentUserId.value = id.toInt()
        authUiState = authUiState.copy(isLoading = false)
        return true
    }

    fun logout() {
        userRepository.clearSession()
        _currentUserId.value = -1
        _currentFazendaId.value = null
        currentFazenda = null
        resetFazendaUiState()
        resetUiState()
        authUiState = AuthUiState()
    }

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
                val id = repository.insertFazenda(fazendaUiState.toFazenda().copy(usuarioId = _currentUserId.value))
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

    suspend fun updateFazenda(): Boolean {
        if (fazendaUiState.isSaving) return false
        return try {
            if (validateFazendaInput()) {
                fazendaUiState = fazendaUiState.copy(isSaving = true)
                repository.updateFazenda(fazendaUiState.toFazenda(usuarioId = _currentUserId.value))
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

    suspend fun deleteFazenda(): Boolean {
        if (fazendaUiState.isSaving) return false
        return try {
            fazendaUiState = fazendaUiState.copy(isSaving = true)
            repository.deleteFazenda(fazendaUiState.toFazenda(usuarioId = _currentUserId.value))
            _currentFazendaId.value = null
            currentFazenda = null
            true
        } catch (e: Exception) {
            false
        } finally {
            fazendaUiState = fazendaUiState.copy(isSaving = false)
        }
    }

    fun loadItem(item: ItemEstoque) {
        itemUiState = item.toItemUiState()
    }

    fun loadFazenda(fazenda: Fazenda) {
        fazendaUiState = fazenda.toFazendaUiState()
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
                InventoryViewModel(
                    ItemEstoqueRepository(database.itemEstoqueDao()),
                    UserRepository(database.usuarioDao(), application)
                )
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

fun FazendaUiState.toFazenda(usuarioId: Int = 0): Fazenda = Fazenda(
    id = id,
    proprietario = proprietario.trim(),
    fazenda = fazenda.trim(),
    localidade = localidade.trim(),
    usuarioId = usuarioId
)

fun Fazenda.toFazendaUiState(): FazendaUiState = FazendaUiState(
    id = id,
    proprietario = proprietario,
    fazenda = fazenda,
    localidade = localidade
)
