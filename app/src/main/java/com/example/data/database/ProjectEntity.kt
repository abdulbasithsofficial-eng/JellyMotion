package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "editor_projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "PHOTO" or "VIDEO"
    val mediaUri: String, // Source image or video link/URI
    val updatedAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    
    // Sliders
    val exposure: Float = 0f, // range -100 to 100
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val temperature: Float = 0f,
    val brightness: Float = 0f,
    val shadows: Float = 0f,
    val highlights: Float = 0f,
    val sharpness: Float = 0f,
    val blur: Float = 0f,
    
    // Aesthetic
    val filterName: String = "None",
    val cropRatio: String = "Original",
    val rotation: Float = 0f, // 0, 90, 180, 270
    val vignette: Float = 0f,
    
    // Video specific
    val speed: Float = 1.0f,
    val trimStartMs: Long = 0,
    val trimEndMs: Long = 10000,
    val audioTrack: String = "None",
    val isMuted: Boolean = false,
    val subtitlesJson: String = "" // Simulated subtitles list
)
