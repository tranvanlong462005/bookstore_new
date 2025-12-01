package com.bookstore.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bookstore.model.CartItem
import com.bookstore.viewmodel.CartViewModel

@Composable
fun CartScreen(
    navController: NavController,
    cartViewModel: CartViewModel = CartViewModel()
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val userId = "currentUserId" // replace with actual user ID from Auth

    LaunchedEffect(Unit) {
        cartViewModel.fetchCart(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Your Cart") })
        },
        content = { padding ->
            Box(modifier = Modifier.padding(padding)) {
                if (cartItems.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Your cart is empty")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        items(cartItems) { item ->
                            CartItemRow(item, onRemove = {
                                cartViewModel.removeFromCart(userId, item.id) {}
                            })
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun CartItemRow(item: CartItem, onRemove: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Book ID: ${item.bookId}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Quantity: ${item.quantity}", style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = { onRemove() }) {
                Text("Remove")
            }
        }
    }
}
