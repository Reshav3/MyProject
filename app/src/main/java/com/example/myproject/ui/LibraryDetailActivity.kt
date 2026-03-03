package com.example.myproject.ui

import android.content.Intent
import android.os.Build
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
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
import com.example.myproject.model.LibraryModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LibraryDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val library: LibraryModel? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                intent.getSerializableExtra("library_data", LibraryModel::class.java)
            else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra("library_data") as? LibraryModel
            }

        setContent {
            if (library != null) {
                LibraryDetailScreen(library = library)
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Library not found.", color = Color.Gray)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryDetailScreen(library: LibraryModel) {
    var books     by remember { mutableStateOf<List<BookModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val context   = LocalContext.current
    val activity  = context as ComponentActivity
    val viewModel = remember { LibraryDashboardViewModel() }

    // FIX #8: Check role from database so only admins see the Add Book FAB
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

    LaunchedEffect(library.id) {
        viewModel.getBooksForLibrary(library.id) { success, data, message ->
            isLoading = false
            if (success) books = data
            else Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(library.name, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        },
        floatingActionButton = {
            // FIX #8: Only show FAB to admin users
            if (isAdmin) {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(context, AddBookActivity::class.java)
                        intent.putExtra("library_id", library.id)
                        context.startActivity(intent)
                    },
                    containerColor = Color(0xFF2C7A7B)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Book", tint = Color.White)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                AsyncImage(
                    model = library.imageUrl.ifEmpty { "https://placehold.co/400x200/e8f5e9/2c7a7b?text=Library" },
                    contentDescription = library.name,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(library.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C7A7B))
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${library.librarianName} · ${library.phoneNumber}", color = Color.Gray, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(library.address, color = Color.Gray, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = null, tint = Color(0xFF2C7A7B), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Total Books: ${library.totalBooks}", color = Color(0xFF2C7A7B), fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    }
                }
            }

            item {
                Text("Books in this Library",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C7A7B))
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF2C7A7B))
                    }
                }
            } else if (books.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = null,
                                modifier = Modifier.size(56.dp), tint = Color.LightGray)
                            Spacer(Modifier.height(8.dp))
                            Text("No books added yet", color = Color.Gray)
                            if (isAdmin) Text("Tap + to add a book", color = Color.LightGray, fontSize = 13.sp)
                        }
                    }
                }
            } else {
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

@Composable
fun BookListItem(book: BookModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = book.imageUrl.ifEmpty { "https://placehold.co/80x100/e8f5e9/2c7a7b?text=Book" },
                contentDescription = book.title,
                modifier = Modifier.width(60.dp).height(80.dp).clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(book.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("by ${book.author}", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text("Borrow Fee: Rs. ${book.price}", color = Color(0xFF2C7A7B),
                    fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (book.isAvailable) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
            ) {
                Text(
                    text = if (book.isAvailable) "Available" else "Borrowed",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    color = if (book.isAvailable) Color(0xFF2E7D32) else Color.Red
                )
            }
        }
    }
}