package com.example.kiranastore.data.database.dao

import androidx.room.*
import com.example.kiranastore.data.database.entity.SaleEntity
import com.example.kiranastore.data.database.entity.SaleItemEntity
import com.example.kiranastore.data.database.entity.SaleWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Insert
    suspend fun insertSale(sale: SaleEntity): Long

    @Insert
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    @Transaction
    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<SaleWithItems>>

    @Delete
    suspend fun deleteSale(sale: SaleEntity)

    @Update
    suspend fun updateSale(sale: SaleEntity)
    
    @Query("DELETE FROM sale_items WHERE saleId = :saleId")
    suspend fun deleteSaleItems(saleId: Long)
}
