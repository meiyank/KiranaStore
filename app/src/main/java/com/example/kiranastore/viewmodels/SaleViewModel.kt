package com.example.kiranastore.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranastore.data.database.entity.SaleEntity
import com.example.kiranastore.data.database.entity.SaleItemEntity
import com.example.kiranastore.data.database.entity.SaleWithItems
import com.example.kiranastore.data.repositories.ProductRepository
import com.example.kiranastore.data.repositories.SaleRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class SaleViewModel @Inject constructor(
    private val saleRepository: SaleRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    val selectedMonth = MutableStateFlow<Int?>(null) // 0-11
    val selectedYear = MutableStateFlow<Int?>(null)
    val selectedProductName = MutableStateFlow<String?>(null)
    val minPrice = MutableStateFlow<Int?>(null)
    val maxPrice = MutableStateFlow<Int?>(null)

    val allSales: StateFlow<List<SaleWithItems>> = saleRepository.getAllSales().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private data class FilterCriteria(
        val month: Int?,
        val year: Int?,
        val productName: String?,
        val min: Int?,
        val max: Int?
    )

    val filteredSales: StateFlow<List<SaleWithItems>> = combine(
        allSales,
        combine(
            selectedMonth,
            selectedYear,
            selectedProductName,
            minPrice,
            maxPrice
        ) { month, year, productName, min, max ->
            FilterCriteria(month, year, productName, min, max)
        }
    ) { sales, criteria ->
        sales.filter { saleWithItems ->
            val cal = Calendar.getInstance().apply { timeInMillis = saleWithItems.sale.timestamp }
            
            val matchMonth = criteria.month == null || cal.get(Calendar.MONTH) == criteria.month
            val matchYear = criteria.year == null || cal.get(Calendar.YEAR) == criteria.year
            
            val matchProduct = criteria.productName == null || saleWithItems.items.any { 
                it.productName.contains(criteria.productName, ignoreCase = true) 
            }
            
            val matchMinPrice = criteria.min == null || saleWithItems.sale.totalAmount >= criteria.min
            val matchMaxPrice = criteria.max == null || saleWithItems.sale.totalAmount <= criteria.max
            
            matchMonth && matchYear && matchProduct && matchMinPrice && matchMaxPrice
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveSale(totalAmount: Int, items: List<SaleItemEntity>) {
        viewModelScope.launch {
            saleRepository.saveSale(totalAmount, items)
        }
    }

    fun deleteSale(sale: SaleEntity) {
        viewModelScope.launch {
            saleRepository.deleteSale(sale)
        }
    }

    fun exportData(context: Context, uri: Uri) {
        viewModelScope.launch {
            val products = productRepository.allProducts.stateIn(viewModelScope).value
            val sales = allSales.value
            val exportData = mapOf(
                "products" to products,
                "sales" to sales
            )
            val json = Gson().toJson(exportData)
            context.contentResolver.openOutputStream(uri)?.use { 
                it.write(json.toByteArray())
            }
        }
    }

    fun importData(context: Context, uri: Uri) {
        viewModelScope.launch {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (json != null) {
                // Simplified import logic
            }
        }
    }
}
