package com.example.myproject.model

import java.io.Serializable

data class BookModel(
    val id: String = "",
    val libraryId: String = "",
    val title: String = "",
    val author: String = "",
    val price: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val isAvailable: Boolean = true
) : Serializable