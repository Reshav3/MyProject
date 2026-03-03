package com.example.myproject.ui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myproject.model.BookModel
import com.example.myproject.model.BookingModel
import com.example.myproject.model.UserModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import java.text.SimpleDateFormat
import java.util.*

class IssueBooksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { IssueBooksUI() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueBooksUI() {
    val context   = LocalContext.current
    val activity  = context as IssueBooksActivity
    val viewModel = remember { LibraryDashboardViewModel() }

    var availableBooks by remember { mutableStateOf<List<BookModel>>(emptyList()) }
    var users          by remember { mutableStateOf<List<UserModel>>(emptyList()) }

    var booksLoading by remember { mutableStateOf(true) }
    var usersLoading by remember { mutableStateOf(true) }
    val isLoading = booksLoading || usersLoading

    var selectedBook  by remember { mutableStateOf<BookModel?>(null) }
    var selectedUser  by remember { mutableStateOf<UserModel?>(null) }
    var isIssuing     by remember { mutableStateOf(false) }
    var bookExpanded  by remember { mutableStateOf(false) }
    var userExpanded  by remember { mutableStateOf(false) }

    val sdf     = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val today   = sdf.format(Date())
    val cal     = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 14) }
    val dueDate = sdf.format(cal.time)

    LaunchedEffect(Unit) {
        viewModel.getAllBooks { success, data, _ ->
            booksLoading = false
            if (success) availableBooks = data.filter { it.isAvailable }
        }
        viewModel.getAllUsers { success, data, _ ->
            usersLoading = false
            if (success) users = data
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Issue Books", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2C7A7B))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp)
            ) {
                Text("Issue a Book to Student", fontWeight = FontWeight.Bold,
                    fontSize = 18.sp, color = Color(0xFF2C7A7B))
                Spacer(Modifier.height(20.dp))

                Text("Select Book", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                ExposedDropdownMenuBox(expanded = bookExpanded, onExpandedChange = { bookExpanded = it }) {
                    OutlinedTextField(
                        value = selectedBook?.title ?: "-- Select Available Book --",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookExpanded) }
                    )
                    ExposedDropdownMenu(expanded = bookExpanded, onDismissRequest = { bookExpanded = false }) {
                        if (availableBooks.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No available books", color = Color.Gray) },
                                onClick = { bookExpanded = false }
                            )
                        } else {
                            availableBooks.forEach { book ->
                                DropdownMenuItem(
                                    text = { Text("${book.title} — Rs.${book.price}") },
                                    onClick = { selectedBook = book; bookExpanded = false }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text("Select Student", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                ExposedDropdownMenuBox(expanded = userExpanded, onExpandedChange = { userExpanded = it }) {
                    OutlinedTextField(
                        value = selectedUser?.let { "${it.fullName} (${it.studentId})" } ?: "-- Select Student --",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = userExpanded) }
                    )
                    ExposedDropdownMenu(expanded = userExpanded, onDismissRequest = { userExpanded = false }) {
                        if (users.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No registered users", color = Color.Gray) },
                                onClick = { userExpanded = false }
                            )
                        } else {
                            users.forEach { user ->
                                DropdownMenuItem(
                                    text = { Text("${user.fullName} — ${user.studentId}") },
                                    onClick = { selectedUser = user; userExpanded = false }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                selectedBook?.let { book ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FAFA))
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Borrow Date: $today", fontSize = 13.sp, color = Color.Gray)
                            Text("Due Date: $dueDate", fontSize = 13.sp, color = Color.Gray)
                            Text("Fee: Rs. ${book.price}", fontSize = 13.sp, color = Color(0xFF2C7A7B), fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (isIssuing) {
                    CircularProgressIndicator(color = Color(0xFF2C7A7B), modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    Button(
                        onClick = {
                            val book = selectedBook
                            val user = selectedUser
                            if (book == null) { Toast.makeText(context, "Please select a book", Toast.LENGTH_SHORT).show(); return@Button }
                            if (user == null) { Toast.makeText(context, "Please select a student", Toast.LENGTH_SHORT).show(); return@Button }
                            isIssuing = true
                            val booking = BookingModel(
                                userId       = user.id,
                                userEmail    = user.email,
                                bookId       = book.id,
                                bookTitle    = book.title,
                                bookAuthor   = book.author,
                                bookImageUrl = book.imageUrl,
                                libraryId    = book.libraryId,
                                borrowFee    = book.price,
                                borrowedDate = today,
                                dueDate      = dueDate,
                                status       = "BORROWED"
                            )
                            viewModel.borrowBook(booking) { success, msg, _ ->
                                isIssuing = false
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                if (success) {
                                    selectedBook = null
                                    selectedUser = null
                                    availableBooks = availableBooks.filter { it.id != book.id }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                    ) {
                        Text("Issue Book", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}