package com.example.myproject.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myproject.Repository.UserRepoImpl
import com.example.myproject.viewmodel.UserViewModel

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoginUI() }
    }
}

@Composable
fun LoginUI() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current
    val activity = context as Activity
    val vm = remember { UserViewModel(UserRepoImpl()) }

    Column(modifier = Modifier.padding(24.dp)) {

        Text("Library Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(email, { email = it }, label = { Text("Email") })
        OutlinedTextField(password, { password = it }, label = { Text("Password") })

        Spacer(Modifier.height(20.dp))

        Button(onClick = {
            vm.login(email, password) { success, msg ->
                if (success) {
                    context.startActivity(Intent(context, DashboardActivity::class.java))
                    activity.finish()
                } else Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("Login")
        }

        TextButton(onClick = {
            context.startActivity(Intent(context, RegistrationActivity::class.java))
        }) {
            Text("New user? Register")
        }

        TextButton(onClick = {
            context.startActivity(Intent(context, ForgetPasswordActivity::class.java))
        }) {
            Text("Forgot Password?")
        }
    }
}
