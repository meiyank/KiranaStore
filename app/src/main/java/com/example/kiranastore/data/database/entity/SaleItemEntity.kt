package com.example.kiranastore.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val saleItemId: Long = 0,
    val saleId: Long,
    val productId: String,
    val variantId: String,
    val productName: String,
    val type: String,
    val weight: String,
    val price: Int,
    val quantity: Int
)
