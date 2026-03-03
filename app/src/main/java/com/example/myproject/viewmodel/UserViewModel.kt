package com.example.myproject.viewmodel

import com.example.myproject.Repository.UserRepoImpl
import com.example.myproject.Repository.UserRepository
import com.example.myproject.model.UserModel
import com.google.firebase.auth.FirebaseAuth

class UserViewModel(
    private val repo: UserRepository = UserRepoImpl(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun loginUser(email: String, password: String, callback: (Boolean, String) -> Unit) {
        repo.login(email, password, callback)
    }

    fun registerUser(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        repo.register(email, password, callback)
    }

    fun resetPassword(email: String, callback: (Boolean, String) -> Unit) {
        repo.resetPassword(email, callback)
    }

    fun addUserToDatabase(userId: String, user: UserModel, callback: (Boolean, String) -> Unit) {
        repo.addUserToDatabase(userId, user, callback)
    }

    fun logoutUser() {
        auth.signOut()
    }

    fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: ""
    }

    fun getCurrentUserEmail(): String {
        return auth.currentUser?.email ?: ""
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
}