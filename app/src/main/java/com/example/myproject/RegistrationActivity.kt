package com.example.myproject.ui

import android.app.Activity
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
import com.example.myproject.model.UserModel
import com.example.myproject.viewmodel.UserViewModel

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RegisterUI() }
    }
}

@Composable
fun RegisterUI() {

    var name by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val context = LocalContext.current
    val activity = context as Activity
    val vm = remember { UserViewModel(UserRepoImpl()) }

    Column(modifier = Modifier.padding(24.dp)) {

        Text("Library Registration", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(name, { name = it }, label = { Text("Full Name") })
        OutlinedTextField(studentId, { studentId = it }, label = { Text("Student ID") })
        OutlinedTextField(email, { email = it }, label = { Text("Email") })
        OutlinedTextField(password, { password = it }, label = { Text("Password") })

        Spacer(Modifier.height(20.dp))

        Button(onClick = {
            vm.register(email, password) { success, msg, uid ->
                if (success) {
                    val user = UserModel(uid, name, email, studentId)
                    vm.addUserToDatabase(uid, user) { _, _ ->
                        Toast.makeText(context, "Registered Successfully", Toast.LENGTH_SHORT).show()
                        activity.finish()
                    }
                } else Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("Register")
        }
    }
}
