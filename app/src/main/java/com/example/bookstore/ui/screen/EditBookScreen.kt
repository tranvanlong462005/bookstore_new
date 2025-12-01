package com.bookstore.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.bookstore.model.Book
import com.bookstore.viewmodel.BookViewModel

@Composable
fun EditBookScreen(
    navController: NavController,
    bookId: String,
    bookViewModel: BookViewModel = BookViewModel()
) {
    var book by remember { mutableStateOf<Book?>(null) }
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(Unit) {
        bookViewModel.fetchBooks()
        val fetchedBook = bookViewModel.books.value.find { it.id == bookId }
        fetchedBook?.let {
            book = it
            title = it.title
            author = it.author
            price = it.price.toString()
            description = it.description
        }
    }

    book?.let { b ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Edit Book", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, singleLine = true)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") }, singleLine = true)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })

            Spacer(modifier = Modifier.height(8.dp))

            val displayImage = imageUri ?: Uri.parse(b.imageUrl)
            Image(
                painter = rememberAsyncImagePainter(displayImage),
                contentDescription = "Book Image",
                modifier = Modifier
                    .size(150.dp)
                    .clickable { imagePicker.launch("image/*") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                if (title.isNotBlank() && author.isNotBlank() && price.toDoubleOrNull() != null) {
                    val updatedBook = b.copy(
                        title = title,
                        author = author,
                        price = price.toDouble(),
                        description = description
                    )
                    bookViewModel.updateBook(updatedBook, imageUri) { success ->
                        message = if (success) "Book updated successfully" else "Failed to update book"
                        if (success) navController.popBackStack()
                    }
                } else {
                    message = "Please fill all fields correctly"
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Update Book")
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
