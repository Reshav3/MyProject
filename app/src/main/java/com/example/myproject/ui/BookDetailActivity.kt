package com.example.myproject.ui

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myproject.model.BookModel
import com.example.myproject.model.BookingModel
import com.example.myproject.model.LibraryModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import com.example.myproject.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class BookDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val book: BookModel? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                intent.getSerializableExtra("book_data", BookModel::class.java)
            else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra("book_data") as? BookModel
            }

        val library: LibraryModel? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                intent.getSerializableExtra("library_data", LibraryModel::class.java)
            else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra("library_data") as? LibraryModel
            }

        setContent {
            if (book != null) {
                BookDetailScreen(book = book, library = library)
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Book not found.", color = Color.Gray)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(book: BookModel, library: LibraryModel? = null) {
    val context   = LocalContext.current
    val activity  = context as BookDetailActivity
    val userVm    = remember { UserViewModel() }
    val libraryVm = remember { LibraryDashboardViewModel() }
    var isLoading by remember { mutableStateOf(false) }

    // FIX #7: Read role from database instead of hardcoded email comparison
    var isAdmin by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@LaunchedEffect
        FirebaseDatabase.getInstance()
            .getReference("LibraryUsers")
            .child(uid)
            .child("role")
            .get()
            .addOnSuccessListener { snap ->
                isAdmin = snap.getValue(String::class.java) == "admin"
            }
    }

    val sdf     = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val today   = sdf.format(Date())
    val cal     = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 14) }
    val dueDate = sdf.format(cal.time)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(book.title, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            AsyncImage(
                model = book.imageUrl.ifEmpty { "https://placehold.co/200x280/e8f5e9/2c7a7b?text=Book" },
                contentDescription = book.title,
                modifier = Modifier
                    .width(160.dp).height(220.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(20.dp))

            Text(book.title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("by ${book.author}", fontSize = 15.sp, color = Color.Gray)

            Spacer(Modifier.height(12.dp))

            Text(
                "Borrow Fee: Rs. ${book.price}", fontSize = 16.sp,
                fontWeight = FontWeight.Medium, color = Color(0xFF2C7A7B)
            )

            if (book.description.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(book.description, fontSize = 14.sp, color = Color.DarkGray)
            }

            Spacer(Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (book.isAvailable) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
            ) {
                Text(
                    text = if (book.isAvailable) "Available" else "Currently Borrowed",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 13.sp,
                    color = if (book.isAvailable) Color(0xFF2E7D32) else Color.Red,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(20.dp))


            if (!isAdmin && book.isAvailable) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color(0xFF2C7A7B),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                } else {
                    Button(
                        onClick = {
                            val userId    = userVm.getCurrentUserId()
                            val userEmail = userVm.getCurrentUserEmail()

                            if (userId.isEmpty()) {
                                Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isLoading = true

                            val booking = BookingModel(
                                userId          = userId,
                                userEmail       = userEmail,
                                bookId          = book.id,
                                bookTitle       = book.title,
                                bookAuthor      = book.author,
                                bookImageUrl    = book.imageUrl,
                                bookDescription = book.description,
                                libraryId       = book.libraryId,
                                libraryName     = library?.name ?: "",
                                libraryImageUrl = library?.imageUrl ?: "",
                                borrowFee       = book.price,
                                borrowedDate    = today,
                                dueDate         = dueDate,
                                status          = "PENDING"
                            )

                            libraryVm.borrowBook(booking) { success, msg, _ ->
                                isLoading = false
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (success) activity.finish()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                    ) {
                        Text("Borrow this Book", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}