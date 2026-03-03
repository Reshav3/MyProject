package com.example.myproject.model

import java.io.Serializable

data class BookingModel(
    val id: String = "",

    val userId: String = "",
    val userEmail: String = "",
    val userPhone: String = "",

    val libraryId: String = "",
    val libraryName: String = "",
    val libraryImageUrl: String = "",

    val bookId: String = "",
    val bookTitle: String = "",
    val bookAuthor: String = "",
    val bookImageUrl: String = "",
    val bookDescription: String = "",

    val borrowFee: String = "",
    val borrowedDate: String = "",
    val dueDate: String = "",
    val returnedDate: String = "",

    val status: String = "PENDING"
) : Serializable