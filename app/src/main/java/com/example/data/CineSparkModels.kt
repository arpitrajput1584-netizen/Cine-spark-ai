package com.example.data

import androidx.compose.ui.graphics.Color

data class CreationItem(
    val id: String,
    val title: String,
    val type: CreationType,
    val resolution: String,
    val duration: String,
    val thumbnailUrl: String,
    val prompt: String,
    val createdAt: String,
    val isLiked: Boolean = false,
    val folder: String = "All Projects",
    val version: Int = 1,
    val isSamplePreview: Boolean = false
)

enum class CreationType {
    TEXT_TO_VIDEO,
    IMAGE_TO_VIDEO,
    AI_MOVIE,
    AI_ANIMATION,
    AI_PHOTO,
    VOICEOVER,
    THREE_D_ASSET,
    VIRTUAL_PRODUCTION
}

data class VideoClip(
    val id: String,
    val title: String,
    val durationSec: Float,
    val startTimeSec: Float,
    val trackIndex: Int,
    val color: Color,
    val speed: Float = 1.0f,
    val filterName: String = "Normal",
    val isReversed: Boolean = false,
    val isFrozen: Boolean = false,
    val opacity: Float = 1.0f,
    val hasChromaKey: Boolean = false
)

data class PhotoAdjustment(
    val brightness: Float = 0f, // -1 to 1
    val contrast: Float = 1f, // 0.5 to 2
    val saturation: Float = 1f, // 0 to 2
    val warmth: Float = 0f, // -1 to 1
    val sharpness: Float = 0f, // 0 to 1
    val blur: Float = 0f,
    val rotationDeg: Float = 0f,
    val flipHorizontal: Boolean = false,
    val filter: String = "Original",
    val overlayText: String = "",
    val overlayTextSizeSp: Float = 22f
)
