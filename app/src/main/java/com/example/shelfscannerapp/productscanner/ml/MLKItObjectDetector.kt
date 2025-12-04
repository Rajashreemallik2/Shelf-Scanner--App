package com.example.shelfscannerapp.productscanner.ml

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.DetectedObject
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import kotlinx.coroutines.tasks.await

class MLKItObjectDetector {
    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableMultipleObjects()
        .enableClassification() // enable labels when available
        .build()

    private val detector = ObjectDetection.getClient(options)

    suspend fun detect(input: InputImage): List<DetectedObject> {
        return try {
            detector.process(input).await()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun close() {
        detector.close()
    }
}