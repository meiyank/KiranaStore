package com.example.kiranastore.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.kiranastore.data.database.entity.SaleWithItems
import com.example.kiranastore.viewmodels.SaleViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(navController: NavController, viewModel: SaleViewModel) {
    val sales by viewModel.filteredSales.collectAsState()
    var showFilterDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sales History") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                }
            )
        }
    ) { padding ->
        if (sales.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No sales found for selected filters.")
            }
        } else {
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                // Summary bar
                val totalAmount = sales.sumOf { it.sale.totalAmount }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Total for selection: ₹$totalAmount (${sales.size} sales)",
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(sales) { saleItem ->
                        SaleItemCard(saleItem, onDelete = { viewModel.deleteSale(saleItem.sale) })
                    }
                }
            }
        }

        if (showFilterDialog) {
            FilterDialog(
                currentMonth = viewModel.selectedMonth.collectAsState().value,
                currentYear = viewModel.selectedYear.collectAsState().value,
                currentProductName = viewModel.selectedProductName.collectAsState().value,
                currentMin = viewModel.minPrice.collectAsState().value,
                currentMax = viewModel.maxPrice.collectAsState().value,
                onDismiss = { showFilterDialog = false },
                onFilterSelected = { month, year, productName, min, max ->
                    viewModel.selectedMonth.value = month
                    viewModel.selectedYear.value = year
                    viewModel.selectedProductName.value = productName
                    viewModel.minPrice.value = min
                    viewModel.maxPrice.value = max
                    showFilterDialog = false
                }
            )
        }
    }
}

@Composable
fun SaleItemCard(saleWithItems: SaleWithItems, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    Card(modifier = Modifier.padding(8.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dateFormat.format(Date(saleWithItems.sale.timestamp)), fontWeight = FontWeight.Bold)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            Text("Total Amount: ₹${saleWithItems.sale.totalAmount}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            saleWithItems.items.forEach { item ->
                Text("${item.productName} (${item.weight}) x ${item.quantity} = ₹${item.price * item.quantity}")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterDialog(
    currentMonth: Int?,
    currentYear: Int?,
    currentProductName: String?,
    currentMin: Int?,
    currentMax: Int?,
    onDismiss: () -> Unit,
    onFilterSelected: (Int?, Int?, String?, Int?, Int?) -> Unit
) {
    var month by remember { mutableStateOf(currentMonth) }
    var year by remember { mutableStateOf(currentYear) }
    var productName by remember { mutableStateOf(currentProductName ?: "") }
    var minPriceStr by remember { mutableStateOf(currentMin?.toString() ?: "") }
    var maxPriceStr by remember { mutableStateOf(currentMax?.toString() ?: "") }

    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Filter Sales") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Text("Product Name", style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        placeholder = { Text("Enter product name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Price Range (₹)", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minPriceStr,
                            onValueChange = { if (it.all { char -> char.isDigit() }) minPriceStr = it },
                            label = { Text("Min") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = maxPriceStr,
                            onValueChange = { if (it.all { char -> char.isDigit() }) maxPriceStr = it },
                            label = { Text("Max") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }

                item {
                    Text("Year: ${year ?: "All"}", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = year?.toFloat() ?: 2024f,
                        onValueChange = { year = it.toInt() },
                        valueRange = 2023f..2026f,
                        steps = 3
                    )
                }

                item {
                    Text("Month", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 4,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = month == null,
                            onClick = { month = null },
                            label = { Text("All") }
                        )
                        months.forEachIndexed { index, name ->
                            FilterChip(
                                selected = month == index,
                                onClick = { month = index },
                                label = { Text(name) }
                            )
                        }
                    }
                }
                
                item {
                   TextButton(
                       onClick = {
                           month = null
                           year = null
                           productName = ""
                           minPriceStr = ""
                           maxPriceStr = ""
                       },
                       modifier = Modifier.fillMaxWidth()
                   ) {
                       Text("Clear All Filters")
                   }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onFilterSelected(
                    month,
                    year,
                    productName.ifBlank { null },
                    minPriceStr.toIntOrNull(),
                    maxPriceStr.toIntOrNull()
                )
            }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
