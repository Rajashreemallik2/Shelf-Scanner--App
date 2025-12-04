package com.example.shelfscannerapp.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shelfscannerapp.ui.camera.CameraPreviewBox
import com.example.shelfscannerapp.ui.camera.DetectionOverlay
import com.example.shelfscannerapp.ui.viewmodel.ScannerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(vm: ScannerViewModel = viewModel()) {
    val isScanning by vm.isScanning.collectAsState()

    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = {
            Text("Infilect - Product Scanner") })
    }) { padding ->

        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                CameraPreviewBox(vm = vm, modifier = Modifier.fillMaxSize())
                DetectionOverlay(vm = vm, modifier = Modifier.fillMaxSize())
            }
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { vm.toggleScanning() }) {
                    Text(if (isScanning) "Stop" else "Scan")
                }
                Button(onClick = { vm.clearDetections() }) {
                    Text("Clear")
                }
            }
        }
    }
}