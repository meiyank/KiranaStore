package com.example.kiranastore.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "variants",
    foreignKeys = [ForeignKey(
        entity = ProductEntity::class,
        parentColumns = ["productId"],
        childColumns = ["productId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class VariantEntity(
    @PrimaryKey val variantId: String,
    val productId: String,
    val type: String,
    val weight: String,
    val price: Int,
    val stock: Int
)
