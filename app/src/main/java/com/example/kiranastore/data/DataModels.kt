package com.example.kiranastore.data

data class StoreData(val categories: List<Category>) {
    data class Category(
        val categoryId: String,
        val categoryName: String,
        val products: List<Product>
    ) {

        data class Product(
            val productId: String,
            val name: String,
            val description: String,
            val image: String,
            val variants: List<Variant>
        ) {

            data class Variant(
                val variantId: String,
                val type: String,
                val weight: String,
                val price: Int,
                val stock: Int
            )
        }
    }
}
