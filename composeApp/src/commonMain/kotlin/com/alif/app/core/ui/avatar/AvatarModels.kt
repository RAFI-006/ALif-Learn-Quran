package com.alif.app.core.ui.avatar

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * JSON shared by the app and the web preview (`alif-avatar/preview`). Rigs live in
 * `composeResources/files/avatars/<id>.json`, behaviours in `files/avatars/behaviors/chapter<N>.json`.
 */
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
    val group: String = GROUP_BODY,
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
    val left: List<Float>,
    val right: List<Float>,
    val rx: Float,
    val ry: Float,
    val color: String,
    val lid: Boolean = false,
    val lash: Boolean = false,
)

@Serializable
data class BrowsSpec(val left: List<Float>, val right: List<Float>, val width: Float, val thickness: Float, val color: String)

@Serializable
data class MouthSpec(val center: List<Float>, val width: Float, val color: String, val inner: String, val strokeWidth: Float = 3f)

@Serializable
data class BlushSpec(val left: List<Float>, val right: List<Float>, val rx: Float, val ry: Float, val color: String)

/** Per-chapter behaviour: moods, and which lesson event does what. */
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
    val smile: Float = 0f,
    val browRaise: Float = 0f,
    val browWorry: Float = 0f,
    val squint: Float = 0f,
    val blush: Float = 0f,
    val tilt: Float = 0f,
    val lean: Float = 0f,
    val lookX: Float = 0f,
    val lookY: Float = 0f,
)

@Serializable
data class EventSpec(
    val trigger: String? = null,
    val mood: String? = null,
    val holdMs: Long? = null,
    val talking: Boolean? = null,
)

const val GROUP_BODY = "body"
const val GROUP_HEAD = "head"
const val LAYER_FACE = "face"

/** Parses rig and behaviour files, refusing files newer than this app understands. */
object AvatarJson {
    private const val SUPPORTED_VERSION = 1
    private const val RIG_FORMAT = "alif-avatar"
    private const val BEHAVIORS_FORMAT = "alif-avatar-behaviors"

    private val json = Json { ignoreUnknownKeys = true }

    fun rig(text: String): AvatarRig = json.decodeFromString(AvatarRig.serializer(), text).also(::checkRig)

    fun behaviors(text: String): AvatarBehaviors =
        json.decodeFromString(AvatarBehaviors.serializer(), text).also(::checkBehaviors)

    private fun checkRig(rig: AvatarRig) {
        require(rig.format == RIG_FORMAT) { "Not an ALIF avatar rig" }
        require(rig.version <= SUPPORTED_VERSION) { "Rig version ${rig.version} needs a newer app" }
    }

    private fun checkBehaviors(behaviors: AvatarBehaviors) {
        require(behaviors.format == BEHAVIORS_FORMAT) { "Not an ALIF behaviors file" }
        require(behaviors.version <= SUPPORTED_VERSION) { "Behaviors version ${behaviors.version} needs a newer app" }
    }
}
