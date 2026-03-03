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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myproject.model.BookingModel
import com.example.myproject.viewmodel.LibraryDashboardViewModel
import java.text.SimpleDateFormat
import java.util.*

class AllBookingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AllBookingsUI() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllBookingsUI() {
    val context    = LocalContext.current
    val activity   = context as AllBookingsActivity
    val viewModel  = remember { LibraryDashboardViewModel() }

    var bookings    by remember { mutableStateOf<List<BookingModel>>(emptyList()) }
    var isLoading   by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf("All", "Pending", "Borrowed", "Returned")

    fun reload() {
        isLoading = true
        viewModel.getAllBorrowings { success, data, msg ->
            isLoading = false
            if (success) bookings = data
            else Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) { reload() }

    val filtered = when (selectedTab) {
        1    -> bookings.filter { it.status == "PENDING" }
        2    -> bookings.filter { it.status == "BORROWED" }
        3    -> bookings.filter { it.status == "RETURNED" }
        else -> bookings
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Bookings", color = Color.White, fontWeight = FontWeight.Bold) },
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
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF2C7A7B)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick  = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize   = 13.sp
                            )
                        }
                    )
                }
            }

            when {
                isLoading -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2C7A7B))
                }

                filtered.isEmpty() -> Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No bookings found.", color = Color.Gray)
                }

                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered) { booking ->
                        AdminBookingCard(
                            booking   = booking,
                            onApprove = {
                                viewModel.updateBorrowingStatus(booking.id, "BORROWED") { success, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (success) reload()
                                }
                            },
                            onReject  = {
                                viewModel.cancelBorrowing(booking.id) { success, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (success) reload()
                                }
                            },
                            onReturn  = {
                                val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                                viewModel.returnBook(booking.id, today) { success, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (success) reload()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBookingCard(
    booking   : BookingModel,
    onApprove : () -> Unit,
    onReject  : () -> Unit,
    onReturn  : () -> Unit
) {
    val (bgColor, textColor) = when (booking.status) {
        "PENDING"  -> Color(0xFFFFF8E1) to Color(0xFFF57F17)
        "BORROWED" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        "RETURNED" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        else       -> Color(0xFFF5F5F5) to Color.Gray
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model              = booking.bookImageUrl.ifEmpty { "https://placehold.co/60x80/e8f5e9/2C7A7B?text=Book" },
                    contentDescription = booking.bookTitle,
                    modifier           = Modifier
                        .width(50.dp)
                        .height(70.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.bookTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                    Text("by ${booking.bookAuthor}", color = Color.Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Surface(shape = RoundedCornerShape(4.dp), color = bgColor) {
                        Text(
                            booking.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                    }
                }
            }


            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF0F0F0))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Student", fontSize = 11.sp, color = Color.Gray)
                    Text(booking.userEmail, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Fee", fontSize = 11.sp, color = Color.Gray)
                    Text("Rs. ${booking.borrowFee}", fontSize = 13.sp,
                        color = Color(0xFF2C7A7B), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Borrowed", fontSize = 11.sp, color = Color.Gray)
                    Text(booking.borrowedDate.ifEmpty { "—" }, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Due Date", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        booking.dueDate.ifEmpty { "—" },
                        fontSize = 13.sp,
                        color = Color.Red.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            when (booking.status) {
                "PENDING" -> {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick  = onReject,
                            modifier = Modifier.weight(1f),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                        ) {
                            Text("Reject", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick  = onApprove,
                            modifier = Modifier.weight(1f),
                            colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                        ) {
                            Text("Approve", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "BORROWED" -> {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick  = onReturn,
                        modifier = Modifier.fillMaxWidth(),
                        colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
                    ) {
                        Text("Mark as Returned", fontWeight = FontWeight.Bold)
                    }
                }
                "RETURNED" -> {
                    if (booking.returnedDate.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Returned on: ${booking.returnedDate}",
                            fontSize = 12.sp,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}