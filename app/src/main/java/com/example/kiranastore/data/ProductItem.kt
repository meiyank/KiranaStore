package com.example.kiranastore.data

data class ProductItem(
    val categoryId: String,
    val categoryName: String,
    val productId: String,
    val name: String,
    val description: String,
    val image: String,
    val variants: List<StoreData.Category.Product.Variant>
)
