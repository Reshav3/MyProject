package com.example.myproject.viewmodel

import android.content.Context
import android.net.Uri
import com.example.myproject.Repository.LibraryRepoImpl
import com.example.myproject.Repository.LibraryRepository
import com.example.myproject.model.BookModel
import com.example.myproject.model.BookingModel
import com.example.myproject.model.LibraryModel
import com.example.myproject.model.UserModel

class LibraryDashboardViewModel(
    private val repo: LibraryRepository = LibraryRepoImpl()
) {

    // ── Libraries ──────────────────────────────────────────────

    fun getLibraries(callback: (Boolean, List<LibraryModel>, String) -> Unit) {
        repo.getLibraries(callback)
    }

    fun addLibrary(library: LibraryModel, callback: (Boolean, String) -> Unit) {
        repo.addLibrary(library, callback)
    }

    fun updateLibrary(library: LibraryModel, callback: (Boolean, String) -> Unit) {
        repo.updateLibrary(library, callback)
    }

    fun deleteLibrary(libraryId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteLibrary(libraryId, callback)
    }

    fun searchLibraries(query: String, callback: (Boolean, List<LibraryModel>, String) -> Unit) {
        repo.searchLibraries(query, callback)
    }

    // ── Books ──────────────────────────────────────────────────

    fun getBooksForLibrary(libraryId: String, callback: (Boolean, List<BookModel>, String) -> Unit) {
        repo.getBooksForLibrary(libraryId, callback)
    }

    fun getAllBooks(callback: (Boolean, List<BookModel>, String) -> Unit) {
        repo.getAllBooks(callback)
    }

    fun addBook(book: BookModel, callback: (Boolean, String) -> Unit) {
        repo.addBook(book, callback)
    }

    fun updateBook(book: BookModel, callback: (Boolean, String) -> Unit) {
        repo.updateBook(book, callback)
    }

    fun deleteBook(bookId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteBook(bookId, callback)
    }

    // ── Borrowing ──────────────────────────────────────────────

    fun borrowBook(booking: BookingModel, callback: (Boolean, String, String) -> Unit) {
        repo.borrowBook(booking, callback)
    }

    fun returnBook(bookingId: String, returnedDate: String, callback: (Boolean, String) -> Unit) {
        repo.returnBook(bookingId, returnedDate, callback)
    }

    fun getUserBorrowings(userId: String, callback: (Boolean, List<BookingModel>, String) -> Unit) {
        repo.getUserBorrowings(userId, callback)
    }

    fun getAllBorrowings(callback: (Boolean, List<BookingModel>, String) -> Unit) {
        repo.getAllBorrowings(callback)
    }

    fun updateBorrowingStatus(bookingId: String, status: String, callback: (Boolean, String) -> Unit) {
        repo.updateBorrowingStatus(bookingId, status, callback)
    }

    fun cancelBorrowing(bookingId: String, callback: (Boolean, String) -> Unit) {
        repo.cancelBorrowing(bookingId, callback)
    }

    // ── Users ──────────────────────────────────────────────────

    fun getAllUsers(callback: (Boolean, List<UserModel>, String) -> Unit) {
        repo.getAllUsers(callback)
    }

    // ── Image ──────────────────────────────────────────────────

    fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        repo.uploadImage(context, imageUri, callback)
    }
}