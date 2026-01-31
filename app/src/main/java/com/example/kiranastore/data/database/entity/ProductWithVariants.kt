package com.example.kiranastore.data.database.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ProductWithVariants(
    @Embedded val product: ProductEntity,
    @Relation(parentColumn = "productId", entityColumn = "productId")
    val variants: List<VariantEntity>
)
