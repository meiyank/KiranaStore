package com.example.kiranastore.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranastore.data.CartItem
import com.example.kiranastore.data.StoreData
import com.example.kiranastore.data.repositories.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// ProductViewModel.kt
@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)

    private val allDbProducts = repository.allProducts.map { list ->
        list.map { item ->
            StoreData.Category.Product(
                productId = item.product.productId,
                name = item.product.name,
                description = item.product.description,
                image = item.product.image,
                variants = item.variants.map { v ->
                    StoreData.Category.Product.Variant(v.variantId, v.type, v.weight, v.price, v.stock)
                }
            )
        }
    }

    val allProducts = repository.allProducts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Filtered products derived from DB
    val filteredProducts =
        combine(allDbProducts, searchQuery, selectedCategory) { products, query, cat ->
            products.filter { product ->
                product.name.contains(query, ignoreCase = true) &&
                        (cat == null || product.productId.startsWith(cat.take(1), ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveProduct(
        product: StoreData.Category.Product,
        variants: List<StoreData.Category.Product.Variant>
    ) {
        viewModelScope.launch {
            repository.upsertProduct(product, variants)
        }
    }

    init {
        // Pre-populate DB if empty from JSON
        viewModelScope.launch {
            repository.allProducts.collect { products ->
                if (products.isEmpty()) {
                    repository.getStoreData().collect { storeData ->
                        storeData.categories.forEach { category ->
                            category.products.forEach { product ->
                                repository.upsertProduct(product, product.variants)
                            }
                        }
                    }
                }
            }
        }
    }

    fun getProductById(id: String?): StoreData.Category.Product? =
        filteredProducts.value.find { it.productId == id }
}


// CartViewModel.kt
@HiltViewModel
class CartViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()
    val totalPrice: StateFlow<Int> = _cartItems
        .map { items ->
            items.sumOf { it.price * it.quantity }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun addToCart(
        product: StoreData.Category.Product,
        variant: StoreData.Category.Product.Variant?
    ) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.variantId == variant?.variantId }

        if (index != -1) {
            // Already in cart → increase quantity
            current[index] = current[index].copy(quantity = current[index].quantity + 1)
        } else {
            current.add(
                CartItem(
                    variantId = variant?.variantId ?: "",
                    productId = product.productId,
                    productName = product.name,
                    type = variant?.type ?: "",
                    weight = variant?.weight ?: "",
                    price = variant?.price ?: 0,
                    quantity = 1
                )
            )
        }
        _cartItems.value = current
    }

    fun removeFromCart(variantId: String) {
        _cartItems.value = _cartItems.value.filter { it.variantId != variantId }
    }

    fun updateQuantity(variantId: String, quantity: Int) {
        _cartItems.value = _cartItems.value.map {
            if (it.variantId == variantId) it.copy(quantity = quantity) else it
        }.filter { it.quantity > 0 } // Remove if quantity = 0
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }


    fun editCartItem(
        oldVariantId: String,
        newVariant: StoreData.Category.Product.Variant,
        product: StoreData.Category.Product
    ) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.variantId == oldVariantId }

        if (index != -1) {
            // If the new variant already exists elsewhere in the cart, we should merge them
            val existingIndex = currentList.indexOfFirst { it.variantId == newVariant.variantId }

            if (existingIndex != -1 && existingIndex != index) {
                val combinedQty = currentList[index].quantity + currentList[existingIndex].quantity
                currentList[existingIndex] = currentList[existingIndex].copy(quantity = combinedQty)
                currentList.removeAt(index)
            } else {
                // Otherwise, just update the variant details
                currentList[index] = currentList[index].copy(
                    variantId = newVariant.variantId,
                    weight = newVariant.weight,
                    type = newVariant.type,
                    price = newVariant.price
                )
            }
            _cartItems.value = currentList
        }
    }
}
