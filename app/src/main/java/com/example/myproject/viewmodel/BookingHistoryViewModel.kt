package com.example.myproject.viewmodel

import androidx.lifecycle.ViewModel
import com.example.myproject.Repository.LibraryRepoImpl
import com.example.myproject.Repository.LibraryRepository
import com.example.myproject.model.BookingModel
import com.google.firebase.auth.FirebaseAuth

class BookingHistoryViewModel(
    private val repository: LibraryRepository = LibraryRepoImpl()
) : ViewModel() {

    fun getUserBorrowings(callback: (Boolean, List<BookingModel>, String) -> Unit) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId.isNullOrEmpty()) {
            callback(false, emptyList(), "Please login to view your borrow history")
            return
        }
        repository.getUserBorrowings(userId, callback)
    }

    fun getAllBorrowings(callback: (Boolean, List<BookingModel>, String) -> Unit) =
        repository.getAllBorrowings(callback)

    fun cancelBorrowing(bookingId: String, callback: (Boolean, String) -> Unit) =
        repository.cancelBorrowing(bookingId, callback)

    fun returnBook(bookingId: String, returnedDate: String, callback: (Boolean, String) -> Unit) =
        repository.returnBook(bookingId, returnedDate, callback)

    fun updateStatus(bookingId: String, status: String, callback: (Boolean, String) -> Unit) =
        repository.updateBorrowingStatus(bookingId, status, callback)
}