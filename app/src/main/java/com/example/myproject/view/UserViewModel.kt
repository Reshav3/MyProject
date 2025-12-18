package com.example.myproject.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myproject.Repository.UserRepository
import com.example.myproject.model.UserModel

class UserViewModel(private val repo: UserRepository) : ViewModel() {


    fun login(email: String, password: String, result: (Boolean, String) -> Unit) {
        repo.login(email, password, result)
    }


    fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        repo.register(email, password, callback)
    }


    fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        repo.addUserToDatabase(userId, model, callback)
    }


    fun resetPassword(email: String, result: (Boolean, String) -> Unit) {
        repo.resetPassword(email, result)
    }
}
