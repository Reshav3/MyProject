package com.example.myproject.model

import java.io.Serializable

data class LibraryModel(
    val id: String = "",
    val name: String = "",
    val librarianName: String = "",
    val phoneNumber: String = "",
    val totalBooks: String = "",
    val address: String = "",
    val imageUrl: String = ""
) : Serializable