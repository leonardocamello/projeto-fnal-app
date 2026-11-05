package br.edu.ifpe.agroplay.data.remote

import br.edu.ifpe.agroplay.data.remote.model.ItemEstoqueDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface InventoryApiService {
    @GET("itens")
    suspend fun getItens(@Query("fazendaId") fazendaId: Int): List<ItemEstoqueDto>

    @POST("itens")
    suspend fun createItem(@Body item: ItemEstoqueDto): ItemEstoqueDto

    @PUT("itens/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body item: ItemEstoqueDto): ItemEstoqueDto

    @DELETE("itens/{id}")
    suspend fun deleteItem(@Path("id") id: Int)
}
