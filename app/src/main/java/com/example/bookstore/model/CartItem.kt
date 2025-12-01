package com.bookstore.model

data class CartItem(
    val id: String = "",
    val bookId: String = "",
    val quantity: Int = 1
)
