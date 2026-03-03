package com.example.myproject.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.myproject.model.BookingModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import java.text.SimpleDateFormat
import java.util.*

class ReturnBooksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ReturnBooksUI() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnBooksUI() {
    val context   = LocalContext.current
    val activity  = context as ReturnBooksActivity
    val viewModel = remember { LibraryDashboardViewModel() }

    var borrowings by remember { mutableStateOf<List<BookingModel>>(emptyList()) }
    var isLoading  by remember { mutableStateOf(true) }

    fun reload() {
        isLoading = true
        viewModel.getAllBorrowings { success, data, msg ->
            isLoading = false
            if (success) borrowings = data.filter { it.status == "BORROWED" || it.status == "PENDING" }
            else Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) { reload() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Return Books", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2C7A7B))
            }
            borrowings.isEmpty() -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No active borrowings found.", color = Color.Gray)
            }
            else -> LazyColumn(Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(borrowings) { booking ->
                    BorrowingCard(booking = booking) {
                        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                        viewModel.returnBook(booking.id, today) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (success) reload()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BorrowingCard(booking: BookingModel, onReturn: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(booking.bookTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("by ${booking.bookAuthor}", color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Text("Student: ${booking.userEmail}", fontSize = 13.sp, color = Color.DarkGray)
            Text("Borrowed: ${booking.borrowedDate}", fontSize = 13.sp, color = Color.Gray)
            Text("Due: ${booking.dueDate}", fontSize = 13.sp,
                color = Color.Red.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onReturn,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
            ) {
                Text("Mark as Returned")
            }
        }
    }
}