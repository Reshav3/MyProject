package com.example.myproject.model

import java.io.Serializable

data class UserModel(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val studentId: String = "",
    val role: String = "user"
) : Serializable