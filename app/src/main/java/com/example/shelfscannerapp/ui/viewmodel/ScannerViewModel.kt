package com.example.shelfscannerapp.ui.viewmodel

import android.graphics.Rect
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shelfscannerapp.data.model.DetectedItemUi
import com.example.shelfscannerapp.productscanner.ml.MLKItObjectDetector
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.*

class ScannerViewModel: ViewModel(){

    private val detector = MLKItObjectDetector()

    // public flow for UI overlay (normalized boxes 0..1)
    private val _detections = MutableStateFlow<List<DetectedItemUi>>(emptyList())
    val detections: StateFlow<List<DetectedItemUi>> = _detections

    // scanning flag
    val isScanning = MutableStateFlow(false)

    // dedupe: prefer ML Kit tracking ids
    private val seenTrackingIds = mutableSetOf<Int>()
    private val seenBoxes = mutableListOf<Box>()

    private val processing = AtomicBoolean(false)
    private var nextId = 1

    fun toggleScanning() {
        isScanning.value = !isScanning.value
    }

    fun clearDetections() {
        seenTrackingIds.clear()
        seenBoxes.clear()
        _detections.value = emptyList()
    }

    fun analyzeImageProxy(imageProxy: ImageProxy) {
        if (!isScanning.value) {
            imageProxy.close()
            return
        }
        if (!processing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            processing.set(false)
            return
        }

        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        viewModelScope.launch(Dispatchers.Default) {
            val results = detector.detect(input)
            handleResults(results, imageProxy.width, imageProxy.height)
            imageProxy.close()
            processing.set(false)
        }
    }

    private fun handleResults(results: List<com.google.mlkit.vision.objects.DetectedObject>, imageWidth: Int, imageHeight: Int) {
        val newDetected = mutableListOf<DetectedItemUi>()

        results.forEach { obj ->
            val tracking = obj.trackingId
            // If tracking id exists and already seen — skip
            if (tracking != null && seenTrackingIds.contains(tracking)) return@forEach

            val rect = obj.boundingBox
            val norm = normalize(rect, imageWidth, imageHeight)

            // If tracking id present, add and mark seen
            if (tracking != null) {
                seenTrackingIds.add(tracking)
                seenBoxes.add(Box(norm.left, norm.top, norm.right, norm.bottom))
                newDetected.add(DetectedItemUi(nextId++, norm.left, norm.top, norm.right, norm.bottom, obj.labels.firstOrNull()?.text, obj.labels.firstOrNull()?.confidence?.toFloat()))
            } else {
                // fallback: compare IoU with previous seen boxes
                val overlaps = seenBoxes.any { iou(it.left, it.top, it.right, it.bottom, norm.left, norm.top, norm.right, norm.bottom) > 0.45f }
                if (!overlaps) {
                    seenBoxes.add(Box(norm.left, norm.top, norm.right, norm.bottom))
                    newDetected.add(DetectedItemUi(nextId++, norm.left, norm.top, norm.right, norm.bottom, obj.labels.firstOrNull()?.text, obj.labels.firstOrNull()?.confidence?.toFloat()))
                }
            }
        }

        if (newDetected.isNotEmpty()) {
            // append to current list (keep bounded)
            val merged = (_detections.value + newDetected).takeLast(200)
            _detections.value = merged
        }
    }

    private data class NormRect(val left: Float, val top: Float, val right: Float, val bottom: Float)
    private data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float)

    private fun normalize(rect: Rect, w: Int, h: Int): NormRect {
        val left = rect.left.toFloat() / w.toFloat()
        val top = rect.top.toFloat() / h.toFloat()
        val right = rect.right.toFloat() / w.toFloat()
        val bottom = rect.bottom.toFloat() / h.toFloat()
        return NormRect(left.coerceIn(0f,1f), top.coerceIn(0f,1f), right.coerceIn(0f,1f), bottom.coerceIn(0f,1f))
    }

    private fun iou(l1: Float, t1: Float, r1: Float, b1: Float, l2: Float, t2: Float, r2: Float, b2: Float): Float {
        val left = max(l1, l2)
        val top = max(t1, t2)
        val right = min(r1, r2)
        val bottom = min(b1, b2)
        val inter = max(0f, right - left) * max(0f, bottom - top)
        val area1 = max(0f, r1 - l1) * max(0f, b1 - t1)
        val area2 = max(0f, r2 - l2) * max(0f, b2 - t2)
        return if (area1 + area2 - inter <= 0f) 0f else inter / (area1 + area2 - inter)
    }

    override fun onCleared() {
        super.onCleared()
        detector.close()
    }

}