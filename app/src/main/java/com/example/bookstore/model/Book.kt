package com.bookstore.model

data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val description: String = ""
)
