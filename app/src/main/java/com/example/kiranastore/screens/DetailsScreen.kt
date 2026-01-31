package com.example.kiranastore.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.kiranastore.viewmodels.CartViewModel
import com.example.kiranastore.viewmodels.ProductViewModel
import androidx.compose.runtime.setValue

@Composable
fun DetailScreen(productId: String?, viewModel: ProductViewModel, cartViewModel: CartViewModel) {
    val product = viewModel.getProductById(productId) ?: return
    var selectedVariant by remember { mutableStateOf(product.variants.firstOrNull()) }
    selectedVariant ?: return

    val context = LocalContext.current

    Column(Modifier.padding(16.dp)) {
        Text(product.name, style = MaterialTheme.typography.headlineLarge)
        Text(product.description)
        Text(
            "Price: ₹${selectedVariant?.price}",
            color = Color.Red,
            style = MaterialTheme.typography.headlineSmall
        )

        Text("Select Variant:")
        Row {
            product.variants.forEach { variant ->
                FilterChip(
                    selected = selectedVariant == variant,
                    onClick = { selectedVariant = variant },
                    label = { Text("${variant.type} - ${variant.weight}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Blue.copy(alpha = 0.2f),
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        Button(
            onClick = {
                cartViewModel.addToCart(product, selectedVariant)
                Toast.makeText(context, "Added to Cart", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Add to Cart")
        }
    }
}
