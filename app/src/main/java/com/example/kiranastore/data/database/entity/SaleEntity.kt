package com.example.kiranastore.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val saleId: Long = 0,
    val timestamp: Long,
    val totalAmount: Int
)
