package com.bookstore.data

import android.net.Uri
import com.bookstore.model.Book
import com.bookstore.model.CartItem
import com.bookstore.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // ----- User -----
    fun registerUser(user: User, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { result ->
                val newUser = user.copy(uid = result.user?.uid ?: "")
                db.collection("users").document(newUser.uid).set(newUser)
                    .addOnSuccessListener { onResult(true, null) }
                    .addOnFailureListener { e -> onResult(false, e.message) }
            }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

    fun login(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.message) }
    }

    fun getCurrentUserId(): String? = auth.currentUser?.uid
    fun logout() = auth.signOut()

    // ----- Books -----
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

    fun fetchBooks(onResult: (List<Book>) -> Unit) {
        db.collection("books").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toObject(Book::class.java) }
                onResult(list)
            }
    }

    // ----- Cart -----
    fun fetchCart(userId: String, onResult: (List<CartItem>) -> Unit) {
        db.collection("carts").document(userId).collection("items").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toObject(CartItem::class.java) }
                onResult(list)
            }
    }

    fun addToCart(userId: String, item: CartItem, onResult: (Boolean) -> Unit) {
        db.collection("carts").document(userId).collection("items").document(item.id).set(item)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    fun removeFromCart(userId: String, itemId: String, onResult: (Boolean) -> Unit) {
        db.collection("carts").document(userId).collection("items").document(itemId).delete()
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
