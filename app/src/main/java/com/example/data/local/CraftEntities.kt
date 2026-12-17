package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "designs")
data class DesignEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val description: String,
    val svgContent: String,
    val tags: String,
    val defaultWidthIn: Float,
    val defaultHeightIn: Float,
    val recommendedMaterial: String,
    val isBuiltIn: Boolean,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cut_history")
data class CutHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val designTitle: String,
    val materialName: String,
    val pressureGrams: Int,
    val bladeType: String,
    val mirrored: Boolean,
    val copies: Int,
    val machineName: String,
    val status: String,
    val pathLengthInches: Float,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tutorial_progress")
data class TutorialProgressEntity(
    @PrimaryKey val tutorialId: String,
    val completedStepsCsv: String = "",
    val isBookmarked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
