package com.example.kiranastore.data.repositories

import com.example.kiranastore.data.database.dao.SaleDao
import com.example.kiranastore.data.database.entity.SaleEntity
import com.example.kiranastore.data.database.entity.SaleItemEntity
import com.example.kiranastore.data.database.entity.SaleWithItems
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SaleRepository @Inject constructor(private val saleDao: SaleDao) {
    fun getAllSales(): Flow<List<SaleWithItems>> = saleDao.getAllSales()

    suspend fun saveSale(totalAmount: Int, items: List<SaleItemEntity>) {
        val saleId = saleDao.insertSale(SaleEntity(timestamp = System.currentTimeMillis(), totalAmount = totalAmount))
        val itemsWithId = items.map { it.copy(saleId = saleId) }
        saleDao.insertSaleItems(itemsWithId)
    }

    suspend fun deleteSale(sale: SaleEntity) {
        saleDao.deleteSaleItems(sale.saleId)
        saleDao.deleteSale(sale)
    }

    suspend fun updateSale(sale: SaleEntity, items: List<SaleItemEntity>) {
        saleDao.updateSale(sale)
        saleDao.deleteSaleItems(sale.saleId)
        saleDao.insertSaleItems(items.map { it.copy(saleId = sale.saleId) })
    }
}
