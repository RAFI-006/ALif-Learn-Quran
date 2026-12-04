package com.alif.avatar

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/** Everything the renderer needs for one frame. */
data class AvatarPose(
    val bodyY: Float, val bodyScaleY: Float,
    val headX: Float, val headY: Float, val headRot: Float, val headScale: Float,
    val smile: Float, val open: Float,
    val browRaise: Float, val browWorry: Float,
    val squint: Float, val blush: Float, val blink: Float,
    val lookX: Float, val lookY: Float,
    val sparkles: List<SparkleFrame>,
)

data class SparkleFrame(val x: Float, val y: Float, val size: Float, val alpha: Float)

/**
 * The avatar's brain. Same maths as preview/avatar.js — keep them in step.
 * Call the public functions from the UI thread; the composable calls update() every frame.
 */
class AvatarController(val rig: AvatarRig, behaviors: AvatarBehaviors) {

    var behaviors: AvatarBehaviors = behaviors
        private set

    private var t = 0f
    private var mood = behaviors.baseMood
    private var moodUntil = -1f
    private var v = moodTarget(mood).toMutable()
    private var mouthOpen = 0f
    var talking = false
        private set
    private var externalLevel: Float? = null

    private var blink = 0f
    private var nextBlink = rand(1.5f, 4f)
    private var blinkStart = -1f
    private var doubleBlink = false

    private var wanderX = 0f; private var wanderY = 0f
    private var wanderTX = 0f; private var wanderTY = 0f
    private var nextWander = rand(2f, 4f)

    private var tapLookX = 0f; private var tapLookY = 0f; private var tapLookUntil = -1f

    private class Active(val name: String, val start: Float)
    private val active = mutableListOf<Active>()

    private class Sparkle(val x: Float, val y: Float, val start: Float, val life: Float, val size: Float)
    private val sparkles = mutableListOf<Sparkle>()

    // ---------------- public API ----------------

    /** Swap in the next chapter's behaviour file without recreating the avatar. */
    fun loadBehaviors(next: AvatarBehaviors) { behaviors = next; if (moodUntil < 0) mood = next.baseMood }

    fun setMood(name: String, holdMs: Long? = null) {
        mood = name
        moodUntil = if (holdMs != null && holdMs > 0) t + holdMs / 1000f else -1f
    }

    fun setTalking(on: Boolean) { talking = on; if (!on) externalLevel = null }

    /** 0..1 from the audio envelope, or null to go back to automatic. */
    fun setMouthLevel(level: Float?) { externalLevel = level?.coerceIn(0f, 1f) }

    fun trigger(name: String) {
        if (name !in TRIGGER_SECONDS) return
        active.removeAll { it.name == name }
        active += Active(name, t)
        if (name == "celebrate") spawnSparkles(7)
    }

    /** Fire a lesson event, e.g. "letterPassed". Unknown events are ignored. */
    fun onEvent(eventName: String) {
        val e = behaviors.events[eventName] ?: return
        e.talking?.let { setTalking(it) }
        e.mood?.let { setMood(it, e.holdMs) }
        e.trigger?.let { trigger(it) }
    }

    /** x, y in rig viewBox units. */
    fun onTap(x: Float, y: Float) {
        val hx = rig.face.mouth.center[0]; val hy = rig.face.mouth.center[1]
        tapLookX = ((x - hx) / 120f).coerceIn(-1f, 1f)
        tapLookY = ((y - hy + 60f) / 120f).coerceIn(-1f, 1f)
        tapLookUntil = t + 1.2f
        onEvent("avatarTapped")
    }

    // ---------------- per frame ----------------

    fun update(dtIn: Float): AvatarPose {
        val dt = min(dtIn, 0.05f)
        t += dt

        if (moodUntil > 0 && t >= moodUntil) { mood = behaviors.baseMood; moodUntil = -1f }

        val target = moodTarget(mood)
        v.smile = approach(v.smile, target.smile, 6f, dt)
        v.browRaise = approach(v.browRaise, target.browRaise, 6f, dt)
        v.browWorry = approach(v.browWorry, target.browWorry, 6f, dt)
        v.squint = approach(v.squint, target.squint, 6f, dt)
        v.blush = approach(v.blush, target.blush, 6f, dt)
        v.tilt = approach(v.tilt, target.tilt, 6f, dt)
        v.lean = approach(v.lean, target.lean, 6f, dt)
        v.lookX = approach(v.lookX, target.lookX, 6f, dt)
        v.lookY = approach(v.lookY, target.lookY, 6f, dt)

        // blink
        if (blinkStart < 0 && t >= nextBlink) { blinkStart = t; doubleBlink = Random.nextFloat() < 0.2f }
        if (blinkStart >= 0) {
            val d = if (doubleBlink) 0.36f else 0.16f
            val p = (t - blinkStart) / 0.16f
            val local = p - floor(p)
            blink = if (local < 0.5f) local * 2 else (1 - local) * 2
            if (t - blinkStart >= d) { blinkStart = -1f; blink = 0f; nextBlink = t + rand(2.2f, 5.0f) }
        }

        // eye wander
        if (t >= nextWander) { wanderTX = rand(-0.3f, 0.3f); wanderTY = rand(-0.2f, 0.2f); nextWander = t + rand(2.5f, 4.5f) }
        wanderX = approach(wanderX, wanderTX, 8f, dt)
        wanderY = approach(wanderY, wanderTY, 8f, dt)

        // mouth
        val openTarget = externalLevel
            ?: if (talking) max(0f, sin(t * 11f) * 0.6f + sin(t * 17.3f) * 0.4f) * 0.85f else 0f
        mouthOpen = approach(mouthOpen, openTarget, 18f, dt)

        // base pose
        val breath = sin(2f * PI.toFloat() * t / 4.2f)
        var bodyY = 0f
        val bodyScaleY = 1f + 0.012f * breath
        var headY = -1.2f * breath + v.lean * 4f
        var headRot = v.tilt + 1.2f * sin(2f * PI.toFloat() * t / 7.3f) + 0.6f * sin(2f * PI.toFloat() * t / 3.1f)
        val headScale = 1f + v.lean * 0.03f
        var smile = v.smile
        var browRaise = v.browRaise
        var squint = v.squint
        var lookX = v.lookX + wanderX
        var lookY = v.lookY + wanderY
        if (t < tapLookUntil) { lookX = tapLookX; lookY = tapLookY }

        // triggers
        active.removeAll { t - it.start >= TRIGGER_SECONDS.getValue(it.name) }
        for (a in active) {
            val p = (t - a.start) / TRIGGER_SECONDS.getValue(a.name)
            val s = sin(PI.toFloat() * p)
            when (a.name) {
                "celebrate" -> { bodyY -= 16f * abs(sin(2f * PI.toFloat() * p)) * (1 - p); smile += 0.2f * s; browRaise += 0.4f * s }
                "nod" -> headY += 5f * sin(4f * PI.toFloat() * p) * (1 - p)
                "greet" -> { headRot += 6f * s; browRaise += 0.6f * s; smile += 0.3f * s }
                "giggle" -> { bodyY -= 5f * abs(sin(4f * PI.toFloat() * p)) * (1 - p); squint += 0.6f * s; smile += 0.4f * s }
                "tilt" -> { headRot -= 8f * s; browRaise += 0.5f * s }
                "shake" -> headRot += 5f * sin(5f * PI.toFloat() * p) * (1 - p)
            }
        }

        // sparkles
        sparkles.removeAll { t - it.start >= it.life }
        val sparkleFrames = sparkles.filter { t >= it.start }.map {
            val p = (t - it.start) / it.life
            val k = sin(PI.toFloat() * p)
            SparkleFrame(it.x, it.y - 10f * p, it.size * k, k)
        }

        return AvatarPose(
            bodyY = bodyY, bodyScaleY = bodyScaleY,
            headX = 0f, headY = headY, headRot = headRot, headScale = headScale,
            smile = smile.coerceIn(-1f, 1f), open = mouthOpen,
            browRaise = browRaise.coerceIn(-1f, 1f), browWorry = v.browWorry,
            squint = min(1f, squint), blush = max(v.blush, rig.baseBlush), blink = blink,
            lookX = lookX.coerceIn(-1f, 1f), lookY = lookY.coerceIn(-1f, 1f),
            sparkles = sparkleFrames,
        )
    }

    // ---------------- helpers ----------------

    private fun spawnSparkles(n: Int) {
        val cx = rig.viewBox[0] / 2f
        for (i in 0 until n) {
            val a = -PI.toFloat() * (0.1f + 0.8f * (i / (n - 1f)))
            val r = rand(130f, 175f)
            sparkles += Sparkle(cx + cos(a) * r, 215f + sin(a) * r * 0.9f, t + i * 0.06f, rand(0.9f, 1.3f), rand(7f, 12f))
        }
    }

    private fun moodTarget(name: String): MoodTarget =
        behaviors.moods[name] ?: behaviors.moods[behaviors.baseMood] ?: MoodTarget()

    private class MutableMood(
        var smile: Float, var browRaise: Float, var browWorry: Float, var squint: Float, var blush: Float,
        var tilt: Float, var lean: Float, var lookX: Float, var lookY: Float,
    )

    private fun MoodTarget.toMutable() = MutableMood(smile, browRaise, browWorry, squint, blush, tilt, lean, lookX, lookY)

    private fun approach(cur: Float, target: Float, k: Float, dt: Float) = cur + (target - cur) * (1f - exp(-k * dt))
    private fun rand(a: Float, b: Float) = a + Random.nextFloat() * (b - a)

    companion object {
        val TRIGGER_SECONDS = mapOf(
            "celebrate" to 1.2f, "nod" to 0.9f, "greet" to 1.4f,
            "giggle" to 0.8f, "tilt" to 1.0f, "shake" to 1.0f,
        )
    }
}
