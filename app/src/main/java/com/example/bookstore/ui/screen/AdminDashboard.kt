package com.bookstore.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.bookstore.model.Book
import com.bookstore.viewmodel.BookViewModel

@Composable
fun AdminDashboard(navController: NavController, bookViewModel: BookViewModel = BookViewModel()) {
    val books by bookViewModel.books.collectAsState()

    LaunchedEffect(Unit) {
        bookViewModel.fetchBooks()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
                actions = {
                    Button(onClick = { navController.navigate("addBook") }) {
                        Text("Add Book")
                    }
                }
            )
        },
        content = { padding ->
            Box(modifier = Modifier.padding(padding)) {
                if (books.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No books available")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    ) {
                        items(books) { book ->
                            AdminBookRow(book = book, onEdit = {
                                navController.navigate("editBook/${book.id}")
                            }, onDelete = {
                                bookViewModel.deleteBook(book.id) {}
                            })
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun AdminBookRow(book: Book, onEdit: () -> Unit, onDelete: () -> Unit) {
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(book.title, style = MaterialTheme.typography.titleMedium)
                Text(book.author, style = MaterialTheme.typography.bodyMedium)
            }
            Row {
                Button(onClick = onEdit, modifier = Modifier.padding(end = 4.dp)) {
                    Text("Edit")
                }
                Button(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}
