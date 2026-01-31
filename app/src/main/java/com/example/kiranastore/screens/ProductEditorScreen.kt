package com.example.kiranastore.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.kiranastore.data.StoreData
import com.example.kiranastore.viewmodels.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditorScreen(
    navController: NavController,
    viewModel: ProductViewModel,
    productId: String?
) {
    val dbProducts by viewModel.allProducts.collectAsState()
    val existingProduct = remember(dbProducts, productId) {
        dbProducts.find { it.product.productId == productId }
    }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("C01") }
    var image by remember { mutableStateOf("") }
    val variants = remember { mutableStateListOf<StoreData.Category.Product.Variant>() }

    LaunchedEffect(existingProduct) {
        existingProduct?.let {
            name = it.product.name
            description = it.product.description
            categoryId = it.product.categoryId
            image = it.product.image
            variants.clear()
            variants.addAll(it.variants.map { v ->
                StoreData.Category.Product.Variant(v.variantId, v.type, v.weight, v.price, v.stock)
            })
        } ?: run {
            if (variants.isEmpty()) {
                variants.add(StoreData.Category.Product.Variant("V1", "", "", 0, 0))
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (productId == null) "Add Product" else "Edit Product") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("General Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = categoryId,
                    onValueChange = { categoryId = it },
                    label = { Text("Category ID (e.g., C01, C02)") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                OutlinedTextField(
                    value = image,
                    onValueChange = { image = it },
                    label = { Text("Image Name (e.g., rice.png)") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Variants", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        variants.add(StoreData.Category.Product.Variant("V${variants.size + 1}", "", "", 0, 0))
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Variant")
                    }
                }
            }

            itemsIndexed(variants) { index, variant ->
                VariantItem(
                    variant = variant,
                    onUpdate = { updated -> variants[index] = updated },
                    onDelete = { if (variants.size > 1) variants.removeAt(index) }
                )
            }

            item {
                Spacer(modifier = Modifier.size(16.dp))
                Button(
                    onClick = {
                        val finalProductId = productId ?: "P${System.currentTimeMillis()}"
                        val product = StoreData.Category.Product(
                            productId = finalProductId,
                            name = name,
                            description = description,
                            image = image,
                            variants = emptyList()
                        )
                        
                        val finalVariants = variants.map { v ->
                            v.copy(variantId = if(v.variantId.startsWith("V")) "${finalProductId}-${v.variantId}" else v.variantId)
                        }

                        viewModel.saveProduct(product, finalVariants)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Product")
                }
            }
        }
    }
}

@Composable
fun VariantItem(
    variant: StoreData.Category.Product.Variant,
    onUpdate: (StoreData.Category.Product.Variant) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Variant Details", style = MaterialTheme.typography.labelLarge)
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = variant.type,
                    onValueChange = { onUpdate(variant.copy(type = it)) },
                    label = { Text("Type") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = variant.weight,
                    onValueChange = { onUpdate(variant.copy(weight = it)) },
                    label = { Text("Weight") },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = variant.price.toString(),
                    onValueChange = { onUpdate(variant.copy(price = it.toIntOrNull() ?: 0)) },
                    label = { Text("Price") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = variant.stock.toString(),
                    onValueChange = { onUpdate(variant.copy(stock = it.toIntOrNull() ?: 0)) },
                    label = { Text("Stock") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        }
    }
}
