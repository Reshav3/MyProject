package com.example.myproject.ui

import android.app.Activity
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.myproject.model.LibraryModel
import com.example.myproject.ui.theme.ImageUtils
import com.example.myproject.viewmodel.LibraryDashboardViewModel

class AddLibraryActivity : ComponentActivity() {
    private lateinit var imageUtils: ImageUtils

    private val _selectedImageUri = mutableStateOf<Uri?>(null)
    private var selectedImageUri: Uri?
        get() = _selectedImageUri.value
        set(value) { _selectedImageUri.value = value }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        imageUtils = ImageUtils(this, this)
        imageUtils.registerLaunchers { uri -> selectedImageUri = uri }

        val libraryToEdit: LibraryModel? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                intent.getSerializableExtra("library_data", LibraryModel::class.java)
            else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra("library_data") as? LibraryModel
            }

        setContent {
            val imageUri by _selectedImageUri
            AddLibraryScreen(
                selectedImageUri = imageUri,
                onPickImage      = { imageUtils.launchImagePicker() },
                libraryToEdit    = libraryToEdit
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLibraryScreen(
    selectedImageUri : Uri?,
    onPickImage      : () -> Unit,
    libraryToEdit    : LibraryModel? = null
) {
    val isEditing = libraryToEdit != null

    var name        by remember { mutableStateOf(libraryToEdit?.name ?: "") }
    var librarian   by remember { mutableStateOf(libraryToEdit?.librarianName ?: "") }
    var phone       by remember { mutableStateOf(libraryToEdit?.phoneNumber ?: "") }
    var totalBooks  by remember { mutableStateOf(libraryToEdit?.totalBooks?.toString() ?: "") }
    var address     by remember { mutableStateOf(libraryToEdit?.address ?: "") }
    var imageUrl    by remember { mutableStateOf(libraryToEdit?.imageUrl ?: "") }
    var useUrl      by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }

    val viewModel = remember { LibraryDashboardViewModel() }
    val context   = LocalContext.current
    val activity  = context as? Activity

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Library" else "Add New Library",
                        color = Color.White, fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { activity?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C7A7B))
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Image preview box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { if (!useUrl) onPickImage() }
                ) {
                    val previewModel = when {
                        selectedImageUri != null && !useUrl -> selectedImageUri
                        useUrl && imageUrl.isNotBlank()     -> imageUrl
                        libraryToEdit?.imageUrl?.isNotEmpty() == true -> libraryToEdit.imageUrl
                        else -> null
                    }

                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Library image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Tap to add library photo", color = Color.Gray)
                                    Text("(Optional)", color = Color.LightGray, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Use image URL instead", fontSize = 13.sp, color = Color.Gray)
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = useUrl,
                        onCheckedChange = { useUrl = it },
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
                    Text(
                        "Tip: Go to Google Images → right click any image → Copy image address",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(Modifier.height(4.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Library Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = librarian,
                    onValueChange = { librarian = it },
                    label = { Text("Librarian Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Contact Number *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = totalBooks,
                    onValueChange = { totalBooks = it },
                    label = { Text("Total Books *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address *") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(Modifier.height(20.dp))

                if (isUploading) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF2C7A7B))
                    }
                } else {
                    Button(
                        onClick = {
                            if (name.isBlank() || librarian.isBlank() ||
                                phone.isBlank() || totalBooks.isBlank() || address.isBlank()
                            ) {
                                Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isUploading = true

                            fun saveLibrary(finalImageUrl: String) {
                                val library = LibraryModel(
                                    id            = libraryToEdit?.id ?: "",
                                    name          = name.trim(),
                                    librarianName = librarian.trim(),
                                    phoneNumber   = phone.trim(),
                                    totalBooks    = totalBooks.trim(),
                                    address       = address.trim(),
                                    imageUrl      = finalImageUrl
                                )
                                val action: (LibraryModel, (Boolean, String) -> Unit) -> Unit =
                                    if (isEditing) viewModel::updateLibrary else viewModel::addLibrary
                                action(library) { success, msg ->
                                    isUploading = false
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    if (success) activity?.finish()
                                }
                            }

                            when {
                                selectedImageUri != null && !useUrl -> {
                                    viewModel.uploadImage(context, selectedImageUri!!) { url ->
                                        if (url != null) saveLibrary(url)
                                        else {
                                            isUploading = false
                                            Toast.makeText(context, "Image upload failed", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                                useUrl && imageUrl.isNotBlank() -> saveLibrary(imageUrl.trim())
                                else -> saveLibrary(libraryToEdit?.imageUrl ?: "")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C7A7B))
                    ) {
                        Text(
                            if (isEditing) "Update Library" else "Save & Publish Library",
                            fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}