package com.example.shelfscannerapp.data.model

data class DetectedItemUi (
    val id: Int,
    val boxLeft: Float,
    val boxTop: Float,
    val boxRight: Float,
    val boxBottom: Float,
    val label: String?,
    val score: Float?
)