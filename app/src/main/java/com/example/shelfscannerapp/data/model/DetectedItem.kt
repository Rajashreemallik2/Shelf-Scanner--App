package com.example.shelfscannerapp.data.model

import android.graphics.Rect

data class DetectedItem(
    val id: Int,
    val trackingId: Int?,
    val box: Rect,
    val label: String?,
    val score: Float?
)
