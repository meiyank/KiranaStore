package com.example.kiranastore.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.kiranastore.data.database.entity.ProductEntity
import com.example.kiranastore.data.database.entity.ProductWithVariants
import com.example.kiranastore.data.database.entity.VariantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Transaction
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<ProductWithVariants>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariants(variants: List<VariantEntity>)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)
}