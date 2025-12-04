package com.example.shelfscannerapp.ui.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.shelfscannerapp.ui.viewmodel.ScannerViewModel

@Composable
fun DetectionOverlay(vm: ScannerViewModel, modifier: Modifier = Modifier) {
    val list = vm.detections.collectAsState().value

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        list.forEach { item ->
            val left = item.boxLeft * w
            val top = item.boxTop * h
            val right = item.boxRight * w
            val bottom = item.boxBottom * h
            val rectW = right - left
            val rectH = bottom - top

            // bounding box stroke
            drawRect(
                color = Color(0xFF00C853), // green
                topLeft = Offset(left, top),
                size = Size(rectW, rectH),
                style = Stroke(width = 4f)
            )

            // draw tick icon as a circle + check (simple)
            val tickX = right - 28f
            val tickY = top + 28f
            drawCircle(color = Color(0xFF00C853), radius = 18f, center = Offset(tickX, tickY))

            // draw simple check using native canvas (white lines)
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    strokeWidth = 6f
                    style = android.graphics.Paint.Style.STROKE
                    isAntiAlias = true
                }
                drawLine(tickX - 8f, tickY, tickX - 2f, tickY + 8f, paint)
                drawLine(tickX - 2f, tickY + 8f, tickX + 10f, tickY - 8f, paint)
            }
        }
    }
}