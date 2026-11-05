package br.edu.ifpe.agroplay.data.remote.model

import br.edu.ifpe.agroplay.data.local.ItemEstoque

data class ItemEstoqueDto(
    val id: Int,
    val nome: String,
    val quantidade: Int,
    val localArmazenamento: String,
    val fazendaId: Int?
)

fun ItemEstoqueDto.toEntity(): ItemEstoque = ItemEstoque(
    id = id,
    nome = nome,
    quantidade = quantidade,
    localArmazenamento = localArmazenamento,
    fazendaId = fazendaId
)

fun ItemEstoque.toDto(): ItemEstoqueDto = ItemEstoqueDto(
    id = id,
    nome = nome,
    quantidade = quantidade,
    localArmazenamento = localArmazenamento,
    fazendaId = fazendaId
)
