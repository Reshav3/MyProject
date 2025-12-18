package com.example.myproject.model

data class UserModel(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val studentId: String = ""
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "fullName" to fullName,
            "email" to email,
            "studentId" to studentId
        )
    }
}
