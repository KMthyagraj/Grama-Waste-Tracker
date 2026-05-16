package com.gramawastetracker.models

data class BlackspotModel(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrl: String = "",
    val description: String = "",
    val timestamp: Long = 0,
    val reportedBy: String = "",
    val status: String = "Pending" // Pending, Cleaned
)
