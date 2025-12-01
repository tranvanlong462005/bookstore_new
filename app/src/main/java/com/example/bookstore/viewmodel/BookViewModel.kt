package com.bookstore.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.bookstore.model.Book
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class BookViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books

    fun fetchBooks() {
        db.collection("books").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toObject(Book::class.java) }
                _books.value = list
            }
    }

    fun addBook(book: Book, onResult: (Boolean) -> Unit) {
        db.collection("books").document(book.id).set(book)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun updateBook(book: Book, imageUri: Uri?, onResult: (Boolean) -> Unit) {
        if (imageUri != null) {
            val ref = storage.reference.child("book_images/${book.id}")
            ref.putFile(imageUri).addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    val updatedBook = book.copy(imageUrl = uri.toString())
                    db.collection("books").document(book.id).set(updatedBook)
                        .addOnSuccessListener { onResult(true) }
                        .addOnFailureListener { onResult(false) }
                }
            }.addOnFailureListener { onResult(false) }
        } else {
            db.collection("books").document(book.id).set(book)
                .addOnSuccessListener { onResult(true) }
                .addOnFailureListener { onResult(false) }
        }
    }

    fun deleteBook(bookId: String, onResult: (Boolean) -> Unit) {
        db.collection("books").document(bookId).delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
