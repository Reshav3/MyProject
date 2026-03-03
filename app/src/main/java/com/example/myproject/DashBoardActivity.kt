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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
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
import com.example.myproject.model.LibraryModel
import com.example.myproject.viewmodel.BookingHistory
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import com.example.myproject.viewmodel.UserViewModel

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DashboardUI() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardUI() {
    val context   = LocalContext.current
    val activity  = context as DashboardActivity
    val userVm    = remember { UserViewModel() }
    val libraryVm = remember { LibraryDashboardViewModel() }

    var libraries   by remember { mutableStateOf<List<LibraryModel>>(emptyList()) }
    var isLoading   by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        libraryVm.getLibraries { success, data, message ->
            isLoading = false
            if (success) libraries = data
            else Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val filtered = if (searchQuery.isBlank()) libraries
    else libraries.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.address.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Libraries", color = Color.White, fontWeight = FontWeight.Bold) },
                actions = {
                    // ✅ My Bookings button
                    IconButton(onClick = {
                        context.startActivity(Intent(context, BookingHistory::class.java))
                    }) {
                        Icon(Icons.Default.DateRange, contentDescription = "My Bookings", tint = Color.White)
                    }
                    TextButton(onClick = {
                        userVm.logoutUser()
                        val intent = Intent(context, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
                        activity.finish()
                    }) {
                        Text("Logout", color = Color.White)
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
        ) {
            OutlinedTextField(
                value         = searchQuery,
                onValueChange = { searchQuery = it },
                label         = { Text("Search libraries...") },
                leadingIcon   = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier      = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF2C7A7B))
                }
            } else if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No libraries found.", color = Color.Gray)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(filtered) { library ->
                        LibraryCard(library = library) {
                            val intent = Intent(context, LibraryDetailActivity::class.java)
                            intent.putExtra("library_data", library)
                            context.startActivity(intent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryCard(library: LibraryModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        onClick   = onClick
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model              = library.imageUrl.ifEmpty { "https://via.placeholder.com/80x80?text=Lib" },
                contentDescription = library.name,
                modifier           = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {
                Text(library.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null,
                        tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Text(library.address, color = Color.Gray, fontSize = 13.sp,
                        modifier = Modifier.padding(start = 2.dp))
                }
                Spacer(Modifier.height(2.dp))
                Text("Books: ${library.totalBooks}", color = Color(0xFF2C7A7B),
                    fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}