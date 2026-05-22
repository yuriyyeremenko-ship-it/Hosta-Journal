package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HostaDao {

    @Query("SELECT * FROM hostas ORDER BY name ASC")
    fun getAllHostas(): Flow<List<Hosta>>

    @Query("SELECT * FROM hostas WHERE id = :id")
    suspend fun getHostaById(id: Int): Hosta?

    @Query("SELECT * FROM hostas WHERE id = :id")
    fun getHostaByIdFlow(id: Int): Flow<Hosta?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHosta(hosta: Hosta): Long

    @Update
    suspend fun updateHosta(hosta: Hosta)

    @Delete
    suspend fun deleteHosta(hosta: Hosta)

    @Query("SELECT * FROM wishlist_items ORDER BY name ASC")
    fun getAllWishlistItems(): Flow<List<WishlistItem>>

    @Query("SELECT * FROM wishlist_items WHERE id = :id")
    suspend fun getWishlistItemById(id: Int): WishlistItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlistItem(item: WishlistItem): Long

    @Update
    suspend fun updateWishlistItem(item: WishlistItem)

    @Delete
    suspend fun deleteWishlistItem(item: WishlistItem)
}
