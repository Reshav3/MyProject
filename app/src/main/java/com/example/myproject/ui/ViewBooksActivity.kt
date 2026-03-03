package com.example.myproject.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.example.myproject.model.BookModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel

class ViewBooksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val libraryId = intent.getStringExtra("library_id") ?: ""
        setContent { ViewBooksUI(libraryId = libraryId) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewBooksUI(libraryId: String) {
    val context   = LocalContext.current
    val activity  = context as ViewBooksActivity
    val viewModel = remember { LibraryDashboardViewModel() }

    var books     by remember { mutableStateOf<List<BookModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.getBooksForLibrary(libraryId) { success, data, message ->
            isLoading = false
            if (success) books = data
            else Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Books", color = Color.White, fontWeight = FontWeight.Bold) },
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
            books.isEmpty() -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No books found.", color = Color.Gray)
            }
            else -> LazyColumn(Modifier.fillMaxSize().padding(innerPadding)) {
                items(books) { book ->
                    BookListItem(book = book) {
                        val intent = Intent(context, BookDetailActivity::class.java)
                        intent.putExtra("book_data", book)
                        context.startActivity(intent)
                    }
                }
            }
        }
    }
}