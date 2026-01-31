package com.example.kiranastore.data

data class CartItem(
    val variantId: String,
    val productId: String,
    val productName: String,
    val type: String,
    val weight: String,
    val price: Int,
    var quantity: Int
)
