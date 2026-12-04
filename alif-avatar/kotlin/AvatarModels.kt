package com.alif.avatar

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** JSON shared by the app and the web preview. See rigs/<id>.json. */
@Serializable
data class AvatarRig(
    val format: String,
    val version: Int,
    val id: String,
    val name: String,
    val viewBox: List<Float>,                    // [width, height]
    val pivots: Map<String, List<Float>>,        // "body", "head" -> [x, y]
    val palette: Map<String, String>,
    val layers: List<RigLayer>,
    val face: FaceSpec,
    val baseBlush: Float = 0f,
    val sparkleColor: String = "#D9B875",
)

@Serializable
data class RigLayer(
    val id: String? = null,
    val type: String? = null,      // "face" = draw eyes/brows/mouth/blush here
    val group: String = "body",    // "body" or "head"
    val d: String? = null,         // SVG path data
    val fill: String? = null,      // palette key or #hex
    val stroke: String? = null,
    val strokeWidth: Float = 2f,
    val opacity: Float = 1f,
)

@Serializable
data class FaceSpec(val eyes: EyesSpec, val brows: BrowsSpec, val mouth: MouthSpec, val blush: BlushSpec? = null)

@Serializable
data class EyesSpec(
    val left: List<Float>, val right: List<Float>,
    val rx: Float, val ry: Float, val color: String,
    val lid: Boolean = false, val lash: Boolean = false,
)

@Serializable
data class BrowsSpec(val left: List<Float>, val right: List<Float>, val width: Float, val thickness: Float, val color: String)

@Serializable
data class MouthSpec(val center: List<Float>, val width: Float, val color: String, val inner: String, val strokeWidth: Float = 3f)

@Serializable
data class BlushSpec(val left: List<Float>, val right: List<Float>, val rx: Float, val ry: Float, val color: String)

/** Per-chapter behaviour. See behaviors/chapter<N>.json. */
@Serializable
data class AvatarBehaviors(
    val format: String,
    val version: Int,
    val chapter: Int,
    val baseMood: String = "neutral",
    val moods: Map<String, MoodTarget> = emptyMap(),
    val events: Map<String, EventSpec> = emptyMap(),
)

@Serializable
data class MoodTarget(
    val smile: Float = 0f, val browRaise: Float = 0f, val browWorry: Float = 0f,
    val squint: Float = 0f, val blush: Float = 0f, val tilt: Float = 0f,
    val lean: Float = 0f, val lookX: Float = 0f, val lookY: Float = 0f,
)

@Serializable
data class EventSpec(
    val trigger: String? = null,
    val mood: String? = null,
    val holdMs: Long? = null,
    val talking: Boolean? = null,
)

/** Loudness curve made by tools/make_envelope.py, one per teacher audio clip. */
@Serializable
data class MouthEnvelope(val format: String, val version: Int, val frameMs: Int, val levels: List<Float>) {
    fun levelAt(positionMs: Long): Float {
        val i = (positionMs / frameMs).toInt()
        return if (i < 0 || i >= levels.size) 0f else levels[i]
    }
}

object AvatarJson {
    val json = Json { ignoreUnknownKeys = true }
    const val SUPPORTED_VERSION = 1

    fun rig(text: String): AvatarRig = json.decodeFromString(AvatarRig.serializer(), text).also {
        require(it.format == "alif-avatar") { "Not an ALIF avatar rig" }
        require(it.version <= SUPPORTED_VERSION) { "Rig version ${it.version} needs a newer app" }
    }

    fun behaviors(text: String): AvatarBehaviors = json.decodeFromString(AvatarBehaviors.serializer(), text).also {
        require(it.format == "alif-avatar-behaviors") { "Not an ALIF behaviors file" }
        require(it.version <= SUPPORTED_VERSION) { "Behaviors version ${it.version} needs a newer app" }
    }

    fun envelope(text: String): MouthEnvelope = json.decodeFromString(MouthEnvelope.serializer(), text)
}
