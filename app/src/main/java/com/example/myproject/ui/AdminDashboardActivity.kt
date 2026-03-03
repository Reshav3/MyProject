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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myproject.model.LibraryModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import com.example.myproject.viewmodel.UserViewModel

class AdminDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AdminDashboardScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen() {
    val context   = LocalContext.current
    val activity  = context as AdminDashboardActivity
    val vm        = remember { UserViewModel() }
    val libraryVm = remember { LibraryDashboardViewModel() }

    var showLibraryPicker by remember { mutableStateOf(false) }
    var libraries         by remember { mutableStateOf<List<LibraryModel>>(emptyList()) }

    // --- NEW STATE VARIABLE ---
    // Used to determine if the picker is for viewing or adding
    var isPickingForView by remember { mutableStateOf(false) }
    // --------------------------

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Admin Dashboard", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            Text("Library Management Panel", fontSize = 13.sp, color = Color.Gray)
            Spacer(Modifier.height(24.dp))


            AdminButton("➕ Add New Library") {
                context.startActivity(Intent(context, AddLibraryActivity::class.java))
            }

            // --- UPDATED BUTTON ---
            AdminButton("📚 View Books") {
                libraryVm.getLibraries { success, data, _ ->
                    if (success && data.isNotEmpty()) {
                        libraries = data
                        isPickingForView = true // Set flag for viewing
                        showLibraryPicker = true
                    } else {
                        Toast.makeText(context, "No libraries found.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            // ----------------------

            AdminButton("➕ Add New Book") {
                libraryVm.getLibraries { success, data, _ ->
                    if (success && data.isNotEmpty()) {
                        libraries = data
                        isPickingForView = false // Set flag for adding
                        showLibraryPicker = true
                    } else {
                        Toast.makeText(
                            context,
                            "No libraries found. Add a library first.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            AdminButton("📋 All Bookings") {
                context.startActivity(Intent(context, AllBookingsActivity::class.java))
            }
            AdminButton("👥 Manage Users") {
                context.startActivity(Intent(context, ManageUsersActivity::class.java))
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
                onClick = {
                    vm.logoutUser()

                    val intent = Intent(context, LoginActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    }
                    context.startActivity(intent)
                    activity.finish()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout")
            }
        }
    }

    if (showLibraryPicker) {
        AlertDialog(
            onDismissRequest = { showLibraryPicker = false },
            // --- UPDATED TITLE ---
            title = { Text(if (isPickingForView) "Select Library to View" else "Select Library", fontWeight = FontWeight.Bold) },
            // ---------------------
            text  = {
                LazyColumn {
                    items(libraries) { library ->
                        TextButton(
                            onClick = {
                                showLibraryPicker = false
                                // --- UPDATED CLICK LOGIC ---
                                if (isPickingForView) {
                                    val intent = Intent(context, ViewBooksActivity::class.java).apply {
                                        putExtra("library_id", library.id)
                                    }
                                    context.startActivity(intent)
                                } else {
                                    val intent = Intent(context, AddBookActivity::class.java).apply {
                                        putExtra("library_id", library.id)
                                    }
                                    context.startActivity(intent)
                                }
                                // --------------------------
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                library.name,
                                color        = Color(0xFF2C7A7B),
                                fontWeight   = FontWeight.Medium,
                                modifier     = Modifier.fillMaxWidth()
                            )
                        }
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showLibraryPicker = false }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun AdminButton(label: String, onClick: () -> Unit) {
    Button(
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
    ) {
        Text(label)
    }
}