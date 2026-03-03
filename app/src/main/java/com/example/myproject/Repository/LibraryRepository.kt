package com.example.myproject.Repository

import android.content.Context
import android.net.Uri
import com.example.myproject.model.BookModel
import com.example.myproject.model.BookingModel
import com.example.myproject.model.LibraryModel

interface LibraryRepository {

    // Libraries
    fun getLibraries(callback: (Boolean, List<LibraryModel>, String) -> Unit)
    fun addLibrary(library: LibraryModel, callback: (Boolean, String) -> Unit)
    fun updateLibrary(library: LibraryModel, callback: (Boolean, String) -> Unit)
    fun deleteLibrary(libraryId: String, callback: (Boolean, String) -> Unit)
    fun searchLibraries(query: String, callback: (Boolean, List<LibraryModel>, String) -> Unit)

    // Books
    fun getBooksForLibrary(libraryId: String, callback: (Boolean, List<BookModel>, String) -> Unit)
    fun getAllBooks(callback: (Boolean, List<BookModel>, String) -> Unit)
    fun addBook(book: BookModel, callback: (Boolean, String) -> Unit)
    fun updateBook(book: BookModel, callback: (Boolean, String) -> Unit)
    fun deleteBook(bookId: String, callback: (Boolean, String) -> Unit)

    // Borrowing
    fun borrowBook(booking: BookingModel, callback: (Boolean, String, String) -> Unit)
    fun returnBook(bookingId: String, returnedDate: String, callback: (Boolean, String) -> Unit)
    fun getUserBorrowings(userId: String, callback: (Boolean, List<BookingModel>, String) -> Unit)
    fun getAllBorrowings(callback: (Boolean, List<BookingModel>, String) -> Unit)
    fun updateBorrowingStatus(bookingId: String, status: String, callback: (Boolean, String) -> Unit)
    fun cancelBorrowing(bookingId: String, callback: (Boolean, String) -> Unit)

    // Users
    fun getAllUsers(callback: (Boolean, List<com.example.myproject.model.UserModel>, String) -> Unit)

    // Image
    fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit)
    fun getFileNameFromUri(context: Context, uri: Uri): String?
}