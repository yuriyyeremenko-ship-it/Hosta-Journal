package com.example.data

import kotlinx.coroutines.flow.Flow

class HostaRepository(private val hostaDao: HostaDao) {

    val allHostas: Flow<List<Hosta>> = hostaDao.getAllHostas()
    val allWishlistItems: Flow<List<WishlistItem>> = hostaDao.getAllWishlistItems()

    fun getHostaByIdFlow(id: Int): Flow<Hosta?> = hostaDao.getHostaByIdFlow(id)

    suspend fun getHostaById(id: Int): Hosta? = hostaDao.getHostaById(id)

    suspend fun insertHosta(hosta: Hosta): Long = hostaDao.insertHosta(hosta)

    suspend fun updateHosta(hosta: Hosta) = hostaDao.updateHosta(hosta)

    suspend fun deleteHosta(hosta: Hosta) = hostaDao.deleteHosta(hosta)

    suspend fun getWishlistItemById(id: Int): WishlistItem? = hostaDao.getWishlistItemById(id)

    suspend fun insertWishlistItem(item: WishlistItem): Long = hostaDao.insertWishlistItem(item)

    suspend fun updateWishlistItem(item: WishlistItem) = hostaDao.updateWishlistItem(item)

    suspend fun deleteWishlistItem(item: WishlistItem) = hostaDao.deleteWishlistItem(item)
}
