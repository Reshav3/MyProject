package com.example.myproject.Repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.myproject.model.BookModel
import com.example.myproject.model.BookingModel
import com.example.myproject.model.LibraryModel
import com.example.myproject.model.UserModel
import com.google.firebase.database.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LibraryRepoImpl : LibraryRepository {

    private val cloudinary = com.cloudinary.Cloudinary(
        mapOf(
            "cloud_name" to "dwzcqmqbf",
            "api_key"    to "546957599798646",
            "api_secret" to "vn-rUdD5Zg5tQdbmnVEGKxAKDyE"
        )
    )

    private val db            = FirebaseDatabase.getInstance()
    private val librariesRef  = db.getReference("libraries")
    private val booksRef      = db.getReference("books")
    private val borrowingsRef = db.getReference("borrowings")
    private val usersRef      = db.getReference("LibraryUsers")

    // ── Libraries ──────────────────────────────────────────────

    override fun getLibraries(callback: (Boolean, List<LibraryModel>, String) -> Unit) {
        librariesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<LibraryModel>()
                for (child in snapshot.children) {
                    val lib = child.getValue(LibraryModel::class.java)
                    if (lib != null) list.add(lib.copy(id = child.key ?: ""))
                }
                callback(true, list, "Success")
            }
            override fun onCancelled(error: DatabaseError) {
                callback(false, emptyList(), error.message)
            }
        })
    }

    override fun addLibrary(library: LibraryModel, callback: (Boolean, String) -> Unit) {
        val id = if (library.id.isEmpty()) librariesRef.push().key ?: System.currentTimeMillis().toString() else library.id
        librariesRef.child(id).setValue(library.copy(id = id))
            .addOnSuccessListener { callback(true, "Library saved successfully") }
            .addOnFailureListener { e -> callback(false, e.message ?: "Failed to save library") }
    }

    override fun updateLibrary(library: LibraryModel, callback: (Boolean, String) -> Unit) {
        if (library.id.isEmpty()) { callback(false, "Library ID is missing"); return }
        librariesRef.child(library.id).setValue(library)
            .addOnSuccessListener { callback(true, "Library updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to update library") }
    }

    override fun deleteLibrary(libraryId: String, callback: (Boolean, String) -> Unit) {
        librariesRef.child(libraryId).removeValue()
            .addOnSuccessListener { callback(true, "Library deleted") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to delete library") }
    }

    override fun searchLibraries(query: String, callback: (Boolean, List<LibraryModel>, String) -> Unit) {
        getLibraries { success, list, msg ->
            if (!success) { callback(false, emptyList(), msg); return@getLibraries }
            val filtered = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.address.contains(query, ignoreCase = true) ||
                        it.librarianName.contains(query, ignoreCase = true)
            }
            callback(true, filtered, "Success")
        }
    }

    // ── Books ──────────────────────────────────────────────────

    override fun getBooksForLibrary(
        libraryId: String,
        callback: (Boolean, List<BookModel>, String) -> Unit
    ) {
        booksRef.orderByChild("libraryId").equalTo(libraryId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<BookModel>()
                    for (child in snapshot.children) {
                        val book = child.getValue(BookModel::class.java)
                        if (book != null) list.add(book.copy(id = child.key ?: ""))
                    }
                    if (list.isEmpty()) {
                        // Fallback: fetch all, filter client-side (handles missing Firebase index)
                        booksRef.addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snap: DataSnapshot) {
                                val fallback = mutableListOf<BookModel>()
                                for (child in snap.children) {
                                    val book = child.getValue(BookModel::class.java)
                                    if (book != null && book.libraryId == libraryId)
                                        fallback.add(book.copy(id = child.key ?: ""))
                                }
                                callback(true, fallback, "Success")
                            }
                            override fun onCancelled(error: DatabaseError) {
                                callback(false, emptyList(), error.message)
                            }
                        })
                    } else {
                        callback(true, list, "Success")
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    callback(false, emptyList(), error.message)
                }
            })
    }

    override fun getAllBooks(callback: (Boolean, List<BookModel>, String) -> Unit) {
        booksRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<BookModel>()
                for (child in snapshot.children) {
                    val book = child.getValue(BookModel::class.java)
                    if (book != null) list.add(book.copy(id = child.key ?: ""))
                }
                callback(true, list, "Success")
            }
            override fun onCancelled(error: DatabaseError) {
                callback(false, emptyList(), error.message)
            }
        })
    }

    override fun addBook(book: BookModel, callback: (Boolean, String) -> Unit) {
        val id = if (book.id.isEmpty()) booksRef.push().key ?: System.currentTimeMillis().toString() else book.id
        booksRef.child(id).setValue(book.copy(id = id))
            .addOnSuccessListener { callback(true, "Book added successfully") }
            .addOnFailureListener { e -> callback(false, e.message ?: "Failed to add book") }
    }

    override fun updateBook(book: BookModel, callback: (Boolean, String) -> Unit) {
        if (book.id.isEmpty()) { callback(false, "Book ID is missing"); return }
        booksRef.child(book.id).setValue(book)
            .addOnSuccessListener { callback(true, "Book updated successfully") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to update book") }
    }

    override fun deleteBook(bookId: String, callback: (Boolean, String) -> Unit) {
        booksRef.child(bookId).removeValue()
            .addOnSuccessListener { callback(true, "Book deleted") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to delete book") }
    }

    // ── Borrowing ──────────────────────────────────────────────

    override fun borrowBook(
        booking: BookingModel,
        callback: (Boolean, String, String) -> Unit
    ) {
        if (booking.userId.isEmpty()) {
            callback(false, "User not logged in — cannot borrow book", "")
            return
        }
        val id = borrowingsRef.push().key ?: ""
        if (id.isEmpty()) { callback(false, "Failed to create borrow record", ""); return }
        borrowingsRef.child(id).setValue(booking.copy(id = id))
            .addOnSuccessListener {
                if (booking.bookId.isNotEmpty()) {
                    booksRef.child(booking.bookId).child("isAvailable").setValue(false)
                }
                callback(true, "Book borrowed successfully", id)
            }
            .addOnFailureListener { callback(false, it.message ?: "Failed to borrow book", "") }
    }

    override fun returnBook(
        bookingId: String,
        returnedDate: String,
        callback: (Boolean, String) -> Unit
    ) {
        val updates = mapOf("returnedDate" to returnedDate, "status" to "RETURNED")
        borrowingsRef.child(bookingId).updateChildren(updates)
            .addOnSuccessListener {
                borrowingsRef.child(bookingId).child("bookId").get()
                    .addOnSuccessListener { snap ->
                        val bookId = snap.getValue(String::class.java) ?: ""
                        if (bookId.isNotEmpty()) {
                            booksRef.child(bookId).child("isAvailable").setValue(true)
                        }
                    }
                callback(true, "Book returned successfully")
            }
            .addOnFailureListener { callback(false, it.message ?: "Failed to return book") }
    }

    override fun getUserBorrowings(
        userId: String,
        callback: (Boolean, List<BookingModel>, String) -> Unit
    ) {
        if (userId.isEmpty()) { callback(false, emptyList(), "User not logged in"); return }

        borrowingsRef.orderByChild("userId").equalTo(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<BookingModel>()
                    for (child in snapshot.children) {
                        val b = child.getValue(BookingModel::class.java)
                        if (b != null) list.add(b.copy(id = child.key ?: b.id))
                    }
                    if (list.isEmpty()) {
                        borrowingsRef.addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snap: DataSnapshot) {
                                val fallback = mutableListOf<BookingModel>()
                                for (child in snap.children) {
                                    val b = child.getValue(BookingModel::class.java)
                                    if (b != null && b.userId == userId)
                                        fallback.add(b.copy(id = child.key ?: b.id))
                                }
                                callback(true, fallback, "Success")
                            }
                            override fun onCancelled(error: DatabaseError) {
                                callback(false, emptyList(), error.message)
                            }
                        })
                    } else {
                        callback(true, list, "Success")
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    callback(false, emptyList(), error.message)
                }
            })
    }

    override fun getAllBorrowings(callback: (Boolean, List<BookingModel>, String) -> Unit) {
        borrowingsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<BookingModel>()
                for (child in snapshot.children) {
                    val b = child.getValue(BookingModel::class.java)
                    if (b != null) list.add(b.copy(id = child.key ?: b.id))
                }
                callback(true, list, "Success")
            }
            override fun onCancelled(error: DatabaseError) {
                callback(false, emptyList(), error.message)
            }
        })
    }


    override fun updateBorrowingStatus(
        bookingId: String,
        status: String,
        callback: (Boolean, String) -> Unit
    ) {
        borrowingsRef.child(bookingId).child("status").setValue(status)
            .addOnSuccessListener {
                // FIX #4: If approving (BORROWED), mark the book unavailable
                if (status == "BORROWED") {
                    borrowingsRef.child(bookingId).child("bookId").get()
                        .addOnSuccessListener { snap ->
                            val bookId = snap.getValue(String::class.java) ?: ""
                            if (bookId.isNotEmpty()) {
                                booksRef.child(bookId).child("isAvailable").setValue(false)
                            }
                        }
                }
                callback(true, "Status updated to $status")
            }
            .addOnFailureListener { callback(false, it.message ?: "Failed to update status") }
    }

    override fun cancelBorrowing(bookingId: String, callback: (Boolean, String) -> Unit) {
        if (bookingId.isEmpty()) { callback(false, "Borrow record ID is empty"); return }
        borrowingsRef.child(bookingId).child("bookId").get()
            .addOnSuccessListener { snap ->
                val bookId = snap.getValue(String::class.java) ?: ""
                borrowingsRef.child(bookingId).removeValue()
                    .addOnSuccessListener {
                        if (bookId.isNotEmpty()) {
                            booksRef.child(bookId).child("isAvailable").setValue(true)
                        }
                        callback(true, "Borrowing cancelled")
                    }
                    .addOnFailureListener { callback(false, it.message ?: "Failed to cancel") }
            }
            .addOnFailureListener { callback(false, it.message ?: "Failed to cancel") }
    }

    // ── Users ──────────────────────────────────────────────────

    override fun getAllUsers(callback: (Boolean, List<UserModel>, String) -> Unit) {
        usersRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<UserModel>()
                for (child in snapshot.children) {
                    val user = child.getValue(UserModel::class.java)
                    if (user != null) list.add(user)
                }
                callback(true, list, "Success")
            }
            override fun onCancelled(error: DatabaseError) {
                callback(false, emptyList(), error.message)
            }
        })
    }

    // ── Image Upload ───────────────────────────────────────────

    override fun uploadImage(context: Context, imageUri: Uri, callback: (String?) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                    ?: throw Exception("Cannot open image stream")
                val response = cloudinary.uploader().upload(inputStream, emptyMap<String, Any>())
                inputStream.close()
                val url = response["secure_url"] as? String
                withContext(Dispatchers.Main) { callback(url) }
            } catch (e: Exception) {
                Log.e("UPLOAD", "Upload failed: ${e.message}", e)
                withContext(Dispatchers.Main) { callback(null) }
            }
        }
    }

    override fun getFileNameFromUri(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else null
            }
        } catch (e: Exception) {
            Log.e("FILE", "getFileNameFromUri failed: ${e.message}", e)
            null
        }
    }
}