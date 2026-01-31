package com.example.kiranastore.data.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class SaleWithItems(
    @Embedded val sale: SaleEntity,
    @Relation(
        parentColumn = "saleId",
        entityColumn = "saleId"
    )
    val items: List<SaleItemEntity>
)
