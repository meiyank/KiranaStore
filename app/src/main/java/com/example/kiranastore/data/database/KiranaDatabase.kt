package com.example.kiranastore.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.kiranastore.data.database.dao.ProductDao
import com.example.kiranastore.data.database.dao.SaleDao
import com.example.kiranastore.data.database.entity.ProductEntity
import com.example.kiranastore.data.database.entity.VariantEntity
import com.example.kiranastore.data.database.entity.SaleEntity
import com.example.kiranastore.data.database.entity.SaleItemEntity

@Database(
    entities = [ProductEntity::class, VariantEntity::class, SaleEntity::class, SaleItemEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KiranaDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
}
