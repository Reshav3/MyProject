package com.example.myproject.ui

import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue                  // ✅ ADDED - required for 'by' delegate
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue                  // ✅ ADDED - required for 'by' delegate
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
import com.example.myproject.viewmodel.LibraryDashboardViewModel

class AddBookActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val libraryId = intent.getStringExtra("library_id") ?: ""
        setContent { AddBookUI(libraryId = libraryId) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookUI(libraryId: String) {
    val context   = LocalContext.current
    val activity  = context as AddBookActivity
    val viewModel = remember { LibraryDashboardViewModel() }

    var title          by remember { mutableStateOf("") }
    var author         by remember { mutableStateOf("") }
    var price          by remember { mutableStateOf("") }
    var description    by remember { mutableStateOf("") }
    var imageUri       by remember { mutableStateOf<Uri?>(null) }
    var imageUrl       by remember { mutableStateOf("") }
    var useUrl         by remember { mutableStateOf(false) }
    var isLoading      by remember { mutableStateOf(false) }
    var uploadingImage by remember { mutableStateOf(false) }

    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                imageUri = uri
                useUrl = false
            }
        }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            imagePicker.launch("image/*")            // ✅ FIXED: was "*/*", should be "image/*"
        } else {
            Toast.makeText(
                context,
                "Permission denied. Please allow photo access in Settings.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun pickImage() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            else -> {
                imagePicker.launch("image/*")        // ✅ FIXED: was "*/*"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Add Book",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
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
            Box(
                modifier = Modifier
                    .size(140.dp, 180.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))
                    .clickable { pickImage() },
                contentAlignment = Alignment.Center
            ) {
                val previewModel = when {
                    imageUri != null -> imageUri
                    useUrl && imageUrl.isNotBlank() -> imageUrl
                    else -> null
                }
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "Book cover",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AddPhotoAlternate, contentDescription = null,
                            tint = Color.Gray, modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("Tap to pick from gallery", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Use image URL instead", fontSize = 13.sp, color = Color.Gray)
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = useUrl,
                    onCheckedChange = {
                        useUrl = it
                        if (it) imageUri = null
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF2C7A7B))
                )
            }

            if (useUrl) {
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL") },
                    placeholder = { Text("https://...", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tip: Go to Google Images → right click any image → Copy image address",
                    fontSize = 11.sp, color = Color.Gray
                )
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Book Title") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = author, onValueChange = { author = it },
                label = { Text("Author") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = price, onValueChange = { price = it },
                label = { Text("Borrow Fee (Rs.)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Description (optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3, maxLines = 5
            )
            Spacer(Modifier.height(24.dp))

            if (isLoading || uploadingImage) {
                CircularProgressIndicator(color = Color(0xFF2C7A7B))
                Spacer(Modifier.height(8.dp))
                Text(
                    if (uploadingImage) "Uploading image..." else "Saving book...",
                    color = Color.Gray, fontSize = 13.sp
                )
            } else {
                Button(
                    onClick = {
                        when {
                            title.isBlank() -> Toast.makeText(context, "Please enter book title", Toast.LENGTH_SHORT).show()
                            author.isBlank() -> Toast.makeText(context, "Please enter author name", Toast.LENGTH_SHORT).show()
                            price.isBlank() -> Toast.makeText(context, "Please enter borrow fee", Toast.LENGTH_SHORT).show()
                            else -> {
                                fun saveBook(finalImageUrl: String) {
                                    isLoading = true
                                    val book = BookModel(
                                        libraryId = libraryId,
                                        title = title.trim(),
                                        author = author.trim(),
                                        price = price.trim(),
                                        description = description.trim(),
                                        imageUrl = finalImageUrl,
                                        isAvailable = true
                                    )
                                    viewModel.addBook(book) { success, msg ->
                                        isLoading = false
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        if (success) activity.finish()
                                    }
                                }

                                when {
                                    imageUri != null -> {
                                        uploadingImage = true
                                        viewModel.uploadImage(context, imageUri!!) { url ->
                                            uploadingImage = false
                                            saveBook(url ?: "")
                                        }
                                    }
                                    useUrl && imageUrl.isNotBlank() -> saveBook(imageUrl.trim())
                                    else -> saveBook("")
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                ) {
                    Text("Save Book", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}