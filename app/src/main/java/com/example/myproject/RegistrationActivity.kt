package com.example.myproject.ui

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myproject.model.UserModel
import com.example.myproject.viewmodel.UserViewModel

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RegisterUI() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterUI() {
    var name      by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var email     by remember { mutableStateOf("") }
    var password  by remember { mutableStateOf("") }
    var agree     by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val context  = LocalContext.current
    val activity = context as Activity
    val vm       = remember { UserViewModel() }

    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        topBar = {
            TopAppBar(
                title = { Text("Register", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Create your library account",
                fontSize = 14.sp,
                color    = Color.Gray,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value         = name,
                onValueChange = { name = it },
                label         = { Text("Full Name") },
                modifier      = Modifier.fillMaxWidth().testTag("fullname"),
                singleLine    = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value         = studentId,
                onValueChange = { studentId = it },
                label         = { Text("Student ID") },
                modifier      = Modifier.fillMaxWidth(),
                singleLine    = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value         = email,
                onValueChange = { email = it },
                label         = { Text("Email") },
                modifier      = Modifier.fillMaxWidth().testTag("email"),
                singleLine    = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value                = password,
                onValueChange        = { password = it },
                label                = { Text("Password") },
                modifier             = Modifier.fillMaxWidth().testTag("password"),
                singleLine           = true,
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(Modifier.height(15.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier          = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked         = agree,
                    onCheckedChange = { agree = it },
                    modifier        = Modifier.testTag("agree")
                )
                Text("I agree to Terms & Conditions")
            }

            Spacer(Modifier.height(20.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFF2C7A7B))
            } else {
                Button(
                    enabled  = agree,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("button"),
                    colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B)),
                    onClick  = {
                        when {
                            name.isBlank()       -> Toast.makeText(context, "Please enter your full name", Toast.LENGTH_SHORT).show()
                            studentId.isBlank()  -> Toast.makeText(context, "Please enter your student ID", Toast.LENGTH_SHORT).show()
                            email.isBlank()      -> Toast.makeText(context, "Please enter your email", Toast.LENGTH_SHORT).show()
                            !email.contains("@") -> Toast.makeText(context, "Please enter a valid email", Toast.LENGTH_SHORT).show()
                            password.isBlank()   -> Toast.makeText(context, "Please enter a password", Toast.LENGTH_SHORT).show()
                            password.length < 6  -> Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                            else -> {
                                isLoading = true
                                vm.registerUser(email.trim(), password.trim()) { success, msg, uid ->
                                    if (success) {
                                        val user = UserModel(
                                            id        = uid,
                                            fullName  = name.trim(),
                                            email     = email.trim(),
                                            studentId = studentId.trim(),
                                            role      = "user"
                                        )
                                        vm.addUserToDatabase(uid, user) { _, _ ->
                                            isLoading = false
                                            Toast.makeText(context, "Registered Successfully!", Toast.LENGTH_SHORT).show()
                                            activity.finish()
                                        }
                                    } else {
                                        isLoading = false
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text("Register", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}