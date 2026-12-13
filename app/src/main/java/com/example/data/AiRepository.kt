package com.example.data

import kotlinx.coroutines.delay

/**
 * Clean abstraction for all CineSpark AI generative capabilities.
 * Because Firebase AI Logic setup was declined in this workspace, this routes calls
 * through a transparent preview implementation with clear setup disclosures.
 */
interface AiRepository {
    val isCloudConnected: Boolean
    val providerStatusMessage: String

    suspend fun generateCreativePlan(
        prompt: String,
        toolCategory: String,
        resolution: String,
        onProgress: (String, Float) -> Unit
    ): AiGenerationResult
}

data class AiGenerationResult(
    val success: Boolean,
    val title: String,
    val summary: String,
    val storyboardSteps: List<String>,
    val isPreviewSample: Boolean,
    val notice: String? = null
)

class PreviewAiRepository : AiRepository {
    override val isCloudConnected: Boolean = false
    override val providerStatusMessage: String =
        "Cloud Gemini & video rendering endpoints require Firebase AI Logic or a connected rendering backend. Showing structured preview output."

    override suspend fun generateCreativePlan(
        prompt: String,
        toolCategory: String,
        resolution: String,
        onProgress: (String, Float) -> Unit
    ): AiGenerationResult {
        val cleanPrompt = prompt.trim().ifBlank { "Cinematic studio scene" }
        val stages = listOf(
            "Validating $toolCategory parameters & $resolution profile..." to 0.25f,
            "Building storyboard & camera blocking for '$cleanPrompt'..." to 0.55f,
            "Preparing preview render metadata & asset references..." to 0.85f,
            "Preview package ready (connect Firebase AI Logic for live cloud generation)" to 1.0f
        )
        for ((msg, progress) in stages) {
            onProgress(msg, progress)
            delay(350)
        }

        val steps = listOf(
            "Shot 1 (Establishing): Wide 24mm anamorphic dolly-in on '$cleanPrompt' with volumetric rim lighting.",
            "Shot 2 (Hero Action): 50mm tracking shot at $resolution with PBR surface reflections and shallow depth of field.",
            "Shot 3 (Finale): Slow-motion crane reveal synced with spatial soundtrack stem."
        )

        return AiGenerationResult(
            success = true,
            title = cleanPrompt.take(36),
            summary = "Sample $toolCategory plan for \"$cleanPrompt\" ($resolution). Connect Firebase AI Logic in AI Studio to run live cloud Gemini generation.",
            storyboardSteps = steps,
            isPreviewSample = true,
            notice = providerStatusMessage
        )
    }
}
