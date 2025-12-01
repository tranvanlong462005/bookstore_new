package com.bookstore.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.bookstore.model.Book
import com.bookstore.model.CartItem
import com.bookstore.viewmodel.BookViewModel
import com.bookstore.viewmodel.CartViewModel
import java.util.*

@Composable
fun BookDetailScreen(
    navController: NavController,
    bookId: String,
    bookViewModel: BookViewModel = BookViewModel(),
    cartViewModel: CartViewModel = CartViewModel()
) {
    var book by remember { mutableStateOf<Book?>(null) }
    var quantity by remember { mutableStateOf(1) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        bookViewModel.fetchBooks()
        val fetchedBook = bookViewModel.books.value.find { it.id == bookId }
        book = fetchedBook
    }

    book?.let { b ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {

            Image(
                painter = rememberAsyncImagePainter(b.imageUrl),
                contentDescription = b.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = b.title, style = MaterialTheme.typography.titleLarge)
            Text(text = b.author, style = MaterialTheme.typography.bodyMedium)
            Text(text = "$${b.price}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = b.description, style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { if (quantity > 1) quantity-- }) {
                    Text("-")
                }
                Text(text = quantity.toString(), modifier = Modifier.padding(horizontal = 16.dp))
                Button(onClick = { quantity++ }) {
                    Text("+")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                val cartItem = CartItem(
                    id = UUID.randomUUID().toString(),
                    bookId = b.id,
                    quantity = quantity
                )
                cartViewModel.addToCart("currentUserId", cartItem) { success ->
                    message = if (success) "Added to cart" else "Failed to add"
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Add to Cart")
            }

            message?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.primary)
            }
        }
    } ?: run {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Book not found")
        }
    }
}
