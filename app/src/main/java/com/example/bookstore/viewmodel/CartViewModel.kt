package com.bookstore.viewmodel

import androidx.lifecycle.ViewModel
import com.bookstore.model.CartItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CartViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    fun fetchCart(userId: String) {
        db.collection("carts").document(userId).collection("items").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.mapNotNull { it.toObject(CartItem::class.java) }
                _cartItems.value = list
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
