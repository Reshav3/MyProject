package com.example.myproject.viewmodel

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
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
import com.example.myproject.model.BookingModel

class BookingHistory : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { BookingHistoryScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen() {
    var borrowings by remember { mutableStateOf<List<BookingModel>>(emptyList()) }
    var isLoading  by remember { mutableStateOf(true) }
    val context    = LocalContext.current
    val viewModel  = remember { BookingHistoryViewModel() }

    LaunchedEffect(Unit) {
        viewModel.getUserBorrowings { success, data, message ->
            isLoading = false
            if (success) borrowings = data
            else Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("My Borrowed Books", color = Color.White, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { (context as Activity).finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF2C7A7B)
                )
                borrowings.isEmpty() -> NoBorrowingsView()
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(borrowings) { record ->
                        BorrowRecordCard(record)
                    }
                }
            }
        }
    }
}

@Composable
fun BorrowRecordCard(record: BookingModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AsyncImage(
                model = record.bookImageUrl.ifEmpty { "https://via.placeholder.com/80x110?text=Book" },
                contentDescription = record.bookTitle,
                modifier = Modifier
                    .width(75.dp).height(105.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Text(record.bookTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("by ${record.bookAuthor}", color = Color.Gray, fontSize = 13.sp)

                Spacer(Modifier.height(6.dp))

                if (record.libraryName.isNotEmpty()) {
                    Text(
                        "Library: ${record.libraryName}",
                        color = Color(0xFF2C7A7B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(4.dp))

                if (record.borrowedDate.isNotEmpty())
                    Text("Borrowed: ${record.borrowedDate}", color = Color.Gray, fontSize = 12.sp)

                if (record.dueDate.isNotEmpty())
                    Text("Due: ${record.dueDate}", color = Color(0xFFE65100), fontSize = 12.sp)

                if (record.returnedDate.isNotEmpty())
                    Text("Returned: ${record.returnedDate}", color = Color(0xFF1565C0), fontSize = 12.sp)

                Spacer(Modifier.height(6.dp))

                Text(
                    "Borrow Fee: Rs. ${record.borrowFee}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2C7A7B),
                    fontSize = 14.sp
                )
            }


            // PENDING   → yellow  (waiting for admin approval)
            // BORROWED  → blue    (admin approved, book is with user)
            // RETURNED  → green   (book has been returned)
            // CANCELLED → red     (booking was rejected or cancelled)
            val (badgeBg, badgeTextColor) = when (record.status) {
                "BORROWED"  -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
                "RETURNED"  -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
                "CANCELLED" -> Color(0xFFFFEBEE) to Color.Red
                else        -> Color(0xFFFFF8E1) to Color(0xFFF57F17) // PENDING
            }

            Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                Text(
                    text = record.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeTextColor
                )
            }
        }
    }
}

@Composable
fun NoBorrowingsView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.AutoMirrored.Filled.LibraryBooks,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = Color(0xFFB0BEC5)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "You haven't borrowed any books yet",
            color = Color.Gray,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp
        )
    }
}