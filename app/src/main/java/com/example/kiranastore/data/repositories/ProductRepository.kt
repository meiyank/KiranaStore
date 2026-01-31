package com.example.kiranastore.data.repositories

import android.content.Context
import com.example.kiranastore.data.StoreData
import com.example.kiranastore.data.database.dao.ProductDao
import com.example.kiranastore.data.database.entity.ProductEntity
import com.example.kiranastore.data.database.entity.ProductWithVariants
import com.example.kiranastore.data.database.entity.VariantEntity
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ProductRepository(private val dao: ProductDao, private val context: Context) {
    fun getStoreData(): Flow<StoreData> = flow<StoreData> {
        val json = context.assets.open("products.json").bufferedReader().use { it.readText() }
        val data = Gson().fromJson(json, StoreData::class.java)
        emit(data)
    }.flowOn(Dispatchers.IO)

    val allProducts: Flow<List<ProductWithVariants>> = dao.getAllProducts()

    suspend fun upsertProduct(product: StoreData.Category.Product, variants: List<StoreData.Category.Product.Variant>) {
        val entity = ProductEntity(
            product.productId,
            product.name,
            product.description,
            "C01",
            product.image
        )
        val variantEntities = variants.map {
            VariantEntity(it.variantId, product.productId, it.type, it.weight, it.price, it.stock)
        }
        dao.insertProduct(entity)
        dao.insertVariants(variantEntities)
    }

    // Logic to prepopulate DB from JSON if empty
    suspend fun prepopulateIfNeeded() {
        // Check if DB is empty, if so, parse assets/products.json and call upsert
    }
}