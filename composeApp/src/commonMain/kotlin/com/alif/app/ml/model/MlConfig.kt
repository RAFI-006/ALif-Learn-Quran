package com.alif.app.ml.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** alif_model_meta.json (exported by the notebook). Unknown keys are ignored. */
@Serializable
data class ModelMeta(
    val vocab: List<String>,
    val blank: Int,
    @SerialName("sample_rate") val sampleRate: Int = 16_000,
    @SerialName("model_version") val modelVersion: String,
    @SerialName("input_mode") val inputMode: String = "dynamic",
    @SerialName("fixed_samples") val fixedSamples: Int? = null,
)

/** alif_letter_scorer.json (scorer alif-letter-1.1-family). */
@Serializable
data class ScorerConfig(
    val scorer: String,
    val pass: Int = 80,
    @SerialName("max_tries_before_continue") val maxTriesBeforeContinue: Int = 3,
    val families: List<List<String>>,
    @SerialName("token_to_letter") val tokenToLetter: Map<String, String>,
    val vowels: List<String>,
    @SerialName("first_sound_tokens") val firstSoundTokens: Map<String, List<String>>,
)

val MlJson = Json { ignoreUnknownKeys = true; isLenient = true }
