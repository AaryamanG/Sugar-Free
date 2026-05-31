package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val scanType: String, // "BARCODE", "NUTRITION_LABEL", "INGREDIENTS", "CAMERA"
    val sugarGrams: Double?,
    val addedSugarGrams: Double?,
    val sugarLevel: String, // "LOW", "MEDIUM", "HIGH", "VERY_HIGH"
    val healthRating: String, // "HEALTHY", "MODERATE", "UNHEALTHY"
    val confidenceScore: Double?,
    val hiddenSugarsFound: String, // Comma-separated names
    val explanation: String,
    val timestamp: Long = System.currentTimeMillis(),
    val portionSize: String,
    val isMockResult: Boolean
)
