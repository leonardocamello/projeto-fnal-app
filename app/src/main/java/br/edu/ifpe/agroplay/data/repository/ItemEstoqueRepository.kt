package br.edu.ifpe.agroplay.data.repository

import br.edu.ifpe.agroplay.data.local.Fazenda
import br.edu.ifpe.agroplay.data.local.ItemEstoque
import br.edu.ifpe.agroplay.data.local.ItemEstoqueDao
import br.edu.ifpe.agroplay.data.remote.InventoryApiService
import br.edu.ifpe.agroplay.data.remote.model.toDto
import br.edu.ifpe.agroplay.data.remote.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ItemEstoqueRepository(
    private val itemEstoqueDao: ItemEstoqueDao,
    private val apiService: InventoryApiService
) {
    // Local Room operations
    fun getItemsByFazendaStream(fazendaId: Int): Flow<List<ItemEstoque>> = 
        itemEstoqueDao.getItemsByFazenda(fazendaId)

    fun getAllItemsStream(): Flow<List<ItemEstoque>> = itemEstoqueDao.getAllItems()

    suspend fun getItemStream(id: Int): ItemEstoque? = itemEstoqueDao.getItemById(id)

    suspend fun insertItem(item: ItemEstoque): Long {
        val id = itemEstoqueDao.insertItem(item)
        try {
            apiService.createItem(item.copy(id = id.toInt()).toDto())
        } catch (e: Exception) {
            // Em um app real, poderíamos marcar para sincronizar depois
        }
        return id
    }

    suspend fun deleteItem(item: ItemEstoque) {
        itemEstoqueDao.deleteItemById(item.id)
        try {
            apiService.deleteItem(item.id)
        } catch (e: Exception) {}
    }

    suspend fun updateItem(item: ItemEstoque) {
        itemEstoqueDao.updateItem(item)
        try {
            apiService.updateItem(item.id, item.toDto())
        } catch (e: Exception) {}
    }

    // Remote Sync
    suspend fun syncItems(fazendaId: Int) {
        try {
            val remoteItems = apiService.getItens(fazendaId)
            remoteItems.forEach { dto ->
                itemEstoqueDao.insertItem(dto.toEntity())
            }
        } catch (e: Exception) {}
    }

    // Fazenda operations
    suspend fun insertFazenda(fazenda: Fazenda) = itemEstoqueDao.insertFazenda(fazenda)

    fun getAllFazendasStream(): Flow<List<Fazenda>> = itemEstoqueDao.getAllFazendas()

    suspend fun getFazendaById(id: Int): Fazenda? = itemEstoqueDao.getFazendaById(id)
}
