package com.example.myproject.ui.theme

import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts

class ImageUtils(
    private val activity: ComponentActivity,
    private val lifecycleOwner: ComponentActivity
) {
    private var launcher: ActivityResultLauncher<String>? = null
    private var onImagePicked: ((Uri?) -> Unit)? = null

    fun registerLaunchers(onImagePicked: (Uri?) -> Unit) {
        this.onImagePicked = onImagePicked
        launcher = lifecycleOwner.registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            onImagePicked(uri)
        }
    }

    fun launchImagePicker() {
        launcher?.launch("image/*")
    }
}