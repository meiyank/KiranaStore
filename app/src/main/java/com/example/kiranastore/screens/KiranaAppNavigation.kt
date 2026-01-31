package com.example.kiranastore.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kiranastore.data.CartItem
import com.example.kiranastore.data.database.entity.SaleItemEntity
import com.example.kiranastore.viewmodels.CartViewModel
import com.example.kiranastore.viewmodels.ProductViewModel
import com.example.kiranastore.viewmodels.SaleViewModel

@Composable
fun KiranaAppNavigation() {
    val navController = rememberNavController()
    val productViewModel: ProductViewModel = hiltViewModel()
    val cartViewModel: CartViewModel = hiltViewModel()
    val saleViewModel: SaleViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController, productViewModel, cartViewModel)
        }

        composable(
            "editor?productId={productId}",
            arguments = listOf(navArgument("productId") {
                nullable = true; defaultValue = null; type = NavType.StringType
            })
        ) { backStackEntry ->
            val viewModel: ProductViewModel = hiltViewModel()
            val productId = backStackEntry.arguments?.getString("productId")
            ProductEditorScreen(navController, viewModel, productId)
        }

        composable(
            "detail/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            DetailScreen(productId, productViewModel, cartViewModel)
        }
        composable("cart") {
            CartScreen(navController, cartViewModel, productViewModel, saleViewModel)
        }
        composable("sales") {
            SalesScreen(navController, saleViewModel)
        }
        composable("settings") {
            SettingsScreen(navController, saleViewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    viewModel: CartViewModel,
    productViewModel: ProductViewModel,
    saleViewModel: SaleViewModel
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val total by viewModel.totalPrice.collectAsState()

    var editingItem by remember { mutableStateOf<CartItem?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val billingService = remember { BillingService(context) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Your Cart", style = MaterialTheme.typography.headlineMedium)

        if (cartItems.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Cart is empty!")
            }
        } else {
            LazyColumn(Modifier.weight(1f)) {
                items(cartItems) { item ->
                    Card(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.productName, fontWeight = FontWeight.Bold)
                                Text("${item.weight} - Qty: ${item.quantity}")
                                Text(
                                    "₹${item.price * item.quantity}",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Edit Button
                            IconButton(onClick = {
                                editingItem = item
                                showSheet = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }

                            // Delete Button
                            IconButton(onClick = {
                                viewModel.removeFromCart(item.variantId)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error // Red color
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider()
            Text(
                "Total: ₹$total",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(top = 16.dp)
            )
            Button(
                onClick = {
                    if (cartItems.isNotEmpty()) {
                        // Generate Bill
                        billingService.generateAndPrintBill(cartItems, total)
                        
                        // Save to Sales Database
                        val saleItems = cartItems.map { 
                            SaleItemEntity(
                                saleId = 0, // Will be set in repository
                                productId = it.productId,
                                productName = it.productName,
                                variantId = it.variantId,
                                type = it.type,
                                weight = it.weight,
                                price = it.price,
                                quantity = it.quantity
                            )
                        }
                        saleViewModel.saveSale(total, saleItems)
                        
                        // Clear Cart after successful checkout
                        viewModel.clearCart()
                        navController.navigate("sales") {
                            popUpTo("home")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text("Checkout & Generate Bill")
            }
        }
    }
    if (showSheet && editingItem != null) {
        val product = productViewModel.getProductById(editingItem!!.productId)

        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState
        ) {
            Column(
                Modifier
                    .padding(16.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    "Change Variant for ${editingItem!!.productName}",
                    style = MaterialTheme.typography.titleLarge
                )
                androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))

                product?.variants?.forEach { variant ->
                    androidx.compose.material3.FilterChip(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        selected = editingItem!!.variantId == variant.variantId,
                        onClick = {
                            viewModel.editCartItem(editingItem!!.variantId, variant, product)
                            showSheet = false
                        },
                        label = { Text("${variant.weight} - ₹${variant.price}") }
                    )
                }
            }
        }
    }
}
