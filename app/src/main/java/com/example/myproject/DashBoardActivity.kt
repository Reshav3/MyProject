package com.example.myproject.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DashboardUI() }
    }
}

@Composable
fun DashboardUI() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text("Library Dashboard", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Button(onClick = { /* Navigate to View Books */ }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text("View Books")
        }
        Button(onClick = { /* Navigate to Issue Books */ }, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text("Issue Books")
        }
        Button(onClick = { /* Navigate to Return Books */ }, modifier = Modifier.fillMaxWidth()) {
            Text("Return Books")
        }
    }
}
