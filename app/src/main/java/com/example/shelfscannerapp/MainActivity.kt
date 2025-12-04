package com.example.shelfscannerapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.shelfscannerapp.ui.screen.ScannerScreen
import com.example.shelfscannerapp.ui.theme.ShelfScannerAppTheme

class MainActivity : ComponentActivity() {

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val hasCamera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (!hasCamera) requestPermission.launch(Manifest.permission.CAMERA)

        setContent {
            ShelfScannerAppTheme {
                ScannerScreen()
            }
        }
    }
}