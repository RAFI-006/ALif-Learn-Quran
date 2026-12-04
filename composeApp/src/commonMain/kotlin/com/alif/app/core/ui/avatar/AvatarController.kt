package com.alif.app.core.ui.avatar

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
    val bodyY: Float,
    val bodyScaleY: Float,
    val headX: Float,
    val headY: Float,
    val headRot: Float,
    val headScale: Float,
    val smile: Float,
    val open: Float,
    val browRaise: Float,
    val browWorry: Float,
    val squint: Float,
    val blush: Float,
    val blink: Float,
    val lookX: Float,
    val lookY: Float,
    val sparkles: List<SparkleFrame>,
)

data class SparkleFrame(val x: Float, val y: Float, val size: Float, val alpha: Float)

/**
 * The avatar's brain: moods, blinking, idle sway, reactions and sparkles. Pure Kotlin, one per
 * avatar on screen. The numbers mirror `alif-avatar/preview/avatar.js` line for line, so the
 * browser preview shows exactly what the app draws: if you tune one, tune the other.
 */
class AvatarController(val rig: AvatarRig, behaviors: AvatarBehaviors) {

    var behaviors: AvatarBehaviors = behaviors
        private set

    private var t = 0f
    private var mood = behaviors.baseMood
    private var moodUntil = NOT_SET
    private val v = moodTarget(mood).toMutable()
    private var mouthOpen = 0f
    private var talking = false
    private var attention = 0f
    private var attentionTarget = 0f

    private var blink = 0f
    private var nextBlink = rand(FIRST_BLINK_MIN_S, FIRST_BLINK_MAX_S)
    private var blinkStart = NOT_SET
    private var doubleBlink = false

    private var wanderX = 0f
    private var wanderY = 0f
    private var wanderTX = 0f
    private var wanderTY = 0f
    private var nextWander = rand(FIRST_WANDER_MIN_S, FIRST_WANDER_MAX_S)

    private var tapLookX = 0f
    private var tapLookY = 0f
    private var tapLookUntil = NOT_SET

    private class Active(val name: String, val start: Float)
    private val active = mutableListOf<Active>()

    private class Sparkle(val x: Float, val y: Float, val start: Float, val life: Float, val size: Float)
    private val sparkles = mutableListOf<Sparkle>()

    // ---------------- public API ----------------

    /** Swap in the next chapter's behaviour file without recreating the avatar. */
    fun loadBehaviors(next: AvatarBehaviors) {
        behaviors = next
        if (moodUntil < 0) mood = next.baseMood
    }

    fun setMood(name: String, holdMs: Long? = null) {
        mood = name
        moodUntil = if (holdMs != null && holdMs > 0) t + holdMs / MS_PER_SECOND else NOT_SET
    }

    /**
     * How loud the learner is right now (0..1, the recorder's mic level). While they speak the
     * teacher leans in and lifts her brows, so she visibly listens. Pass 0 when recording stops.
     */
    fun setAttention(level: Float) {
        attentionTarget = level.coerceIn(0f, 1f)
    }

    fun trigger(name: String) {
        if (name !in TRIGGER_SECONDS) return
        active.removeAll { it.name == name }
        active += Active(name, t)
        if (name == TRIGGER_CELEBRATE) spawnSparkles(CELEBRATE_SPARKLES)
    }

    /** Fire a lesson event, e.g. "letterPassed". Unknown events are ignored. */
    fun onEvent(eventName: String) {
        val e = behaviors.events[eventName] ?: return
        e.talking?.let { talking = it }
        e.mood?.let { setMood(it, e.holdMs) }
        e.trigger?.let(::trigger)
    }

    /** [x], [y] in rig viewBox units. */
    fun onTap(x: Float, y: Float) {
        val hx = rig.face.mouth.center[0]
        val hy = rig.face.mouth.center[1]
        tapLookX = ((x - hx) / TAP_LOOK_RANGE).coerceIn(-1f, 1f)
        tapLookY = ((y - hy + TAP_LOOK_RAISE) / TAP_LOOK_RANGE).coerceIn(-1f, 1f)
        tapLookUntil = t + TAP_LOOK_SECONDS
        onEvent(EVENT_TAPPED)
    }

    // ---------------- per frame ----------------

    fun update(dtIn: Float): AvatarPose {
        val dt = min(dtIn, MAX_FRAME_SECONDS)
        t += dt
        if (moodUntil > 0 && t >= moodUntil) {
            mood = behaviors.baseMood
            moodUntil = NOT_SET
        }
        easeMood(dt)
        updateBlink()
        updateWander(dt)
        updateMouth(dt)
        attention = approach(attention, attentionTarget, ATTENTION_RATE, dt)
        return buildPose()
    }

    private fun easeMood(dt: Float) {
        val target = moodTarget(mood)
        v.smile = approach(v.smile, target.smile, MOOD_RATE, dt)
        v.browRaise = approach(v.browRaise, target.browRaise, MOOD_RATE, dt)
        v.browWorry = approach(v.browWorry, target.browWorry, MOOD_RATE, dt)
        v.squint = approach(v.squint, target.squint, MOOD_RATE, dt)
        v.blush = approach(v.blush, target.blush, MOOD_RATE, dt)
        v.tilt = approach(v.tilt, target.tilt, MOOD_RATE, dt)
        v.lean = approach(v.lean, target.lean, MOOD_RATE, dt)
        v.lookX = approach(v.lookX, target.lookX, MOOD_RATE, dt)
        v.lookY = approach(v.lookY, target.lookY, MOOD_RATE, dt)
    }

    private fun updateBlink() {
        if (blinkStart < 0 && t >= nextBlink) {
            blinkStart = t
            doubleBlink = Random.nextFloat() < DOUBLE_BLINK_CHANCE
        }
        if (blinkStart < 0) return
        val duration = if (doubleBlink) DOUBLE_BLINK_SECONDS else BLINK_SECONDS
        val p = (t - blinkStart) / BLINK_SECONDS
        val local = p - floor(p)
        blink = if (local < HALF) local * 2 else (1 - local) * 2
        if (t - blinkStart >= duration) {
            blinkStart = NOT_SET
            blink = 0f
            nextBlink = t + rand(BLINK_GAP_MIN_S, BLINK_GAP_MAX_S)
        }
    }

    private fun updateWander(dt: Float) {
        if (t >= nextWander) {
            wanderTX = rand(-WANDER_X, WANDER_X)
            wanderTY = rand(-WANDER_Y, WANDER_Y)
            nextWander = t + rand(WANDER_GAP_MIN_S, WANDER_GAP_MAX_S)
        }
        wanderX = approach(wanderX, wanderTX, WANDER_RATE, dt)
        wanderY = approach(wanderY, wanderTY, WANDER_RATE, dt)
    }

    private fun updateMouth(dt: Float) {
        val openTarget = if (talking) max(0f, sin(t * 11f) * 0.6f + sin(t * 17.3f) * 0.4f) * 0.85f else 0f
        mouthOpen = approach(mouthOpen, openTarget, MOUTH_RATE, dt)
    }

    private fun buildPose(): AvatarPose {
        val breath = sin(TWO_PI * t / BREATH_SECONDS)
        val base = MutablePose(
            headY = -1.2f * breath + v.lean * 4f + attention * 3f,
            headRot = v.tilt + 1.2f * sin(TWO_PI * t / 7.3f) + 0.6f * sin(TWO_PI * t / 3.1f),
            smile = v.smile,
            browRaise = v.browRaise + attention * 0.3f,
            squint = v.squint,
            lookX = if (t < tapLookUntil) tapLookX else v.lookX + wanderX,
            lookY = if (t < tapLookUntil) tapLookY else v.lookY + wanderY,
        )
        active.removeAll { t - it.start >= TRIGGER_SECONDS.getValue(it.name) }
        active.forEach { base.apply(it) }
        return AvatarPose(
            bodyY = base.bodyY,
            bodyScaleY = 1f + 0.012f * breath,
            headX = 0f,
            headY = base.headY,
            headRot = base.headRot,
            headScale = 1f + v.lean * 0.03f + attention * 0.02f,
            smile = base.smile.coerceIn(-1f, 1f),
            open = mouthOpen,
            browRaise = base.browRaise.coerceIn(-1f, 1f),
            browWorry = v.browWorry,
            squint = min(1f, base.squint),
            blush = max(v.blush, rig.baseBlush),
            blink = blink,
            lookX = base.lookX.coerceIn(-1f, 1f),
            lookY = base.lookY.coerceIn(-1f, 1f),
            sparkles = sparkleFrames(),
        )
    }

    private class MutablePose(
        var headY: Float,
        var headRot: Float,
        var smile: Float,
        var browRaise: Float,
        var squint: Float,
        var lookX: Float,
        var lookY: Float,
        var bodyY: Float = 0f,
    )

    /** Reaction motions. Same shapes as the `switch` in avatar.js. */
    private fun MutablePose.apply(a: Active) {
        val p = (t - a.start) / TRIGGER_SECONDS.getValue(a.name)
        val s = sin(PI.toFloat() * p)
        when (a.name) {
            TRIGGER_CELEBRATE -> { bodyY -= 16f * abs(sin(TWO_PI * p)) * (1 - p); smile += 0.2f * s; browRaise += 0.4f * s }
            "nod" -> headY += 5f * sin(2 * TWO_PI * p) * (1 - p)
            "greet" -> { headRot += 6f * s; browRaise += 0.6f * s; smile += 0.3f * s }
            "giggle" -> { bodyY -= 5f * abs(sin(2 * TWO_PI * p)) * (1 - p); squint += 0.6f * s; smile += 0.4f * s }
            "tilt" -> { headRot -= 8f * s; browRaise += 0.5f * s }
            "shake" -> headRot += 5f * sin(5f * PI.toFloat() * p) * (1 - p)
        }
    }

    private fun sparkleFrames(): List<SparkleFrame> {
        sparkles.removeAll { t - it.start >= it.life }
        return sparkles.filter { t >= it.start }.map(::sparkleFrame)
    }

    private fun sparkleFrame(s: Sparkle): SparkleFrame {
        val p = (t - s.start) / s.life
        val k = sin(PI.toFloat() * p)
        return SparkleFrame(s.x, s.y - SPARKLE_RISE * p, s.size * k, k)
    }

    // ---------------- helpers ----------------

    private fun spawnSparkles(n: Int) {
        val cx = rig.viewBox[0] / 2f
        for (i in 0 until n) {
            val a = -PI.toFloat() * (0.1f + 0.8f * (i / (n - 1f)))
            val r = rand(130f, 175f)
            sparkles += Sparkle(cx + cos(a) * r, SPARKLE_CENTER_Y + sin(a) * r * 0.9f, t + i * 0.06f, rand(0.9f, 1.3f), rand(7f, 12f))
        }
    }

    private fun moodTarget(name: String): MoodTarget =
        behaviors.moods[name] ?: behaviors.moods[behaviors.baseMood] ?: MoodTarget()

    private class MutableMood(
        var smile: Float,
        var browRaise: Float,
        var browWorry: Float,
        var squint: Float,
        var blush: Float,
        var tilt: Float,
        var lean: Float,
        var lookX: Float,
        var lookY: Float,
    )

    private fun MoodTarget.toMutable() = MutableMood(smile, browRaise, browWorry, squint, blush, tilt, lean, lookX, lookY)

    private fun approach(cur: Float, target: Float, rate: Float, dt: Float) = cur + (target - cur) * (1f - exp(-rate * dt))

    private fun rand(a: Float, b: Float) = a + Random.nextFloat() * (b - a)

    companion object {
        const val TRIGGER_CELEBRATE = "celebrate"
        const val EVENT_TAPPED = "avatarTapped"

        /** Length of each reaction motion, in seconds. A new motion needs an entry here and in avatar.js. */
        val TRIGGER_SECONDS = mapOf(
            TRIGGER_CELEBRATE to 1.2f, "nod" to 0.9f, "greet" to 1.4f,
            "giggle" to 0.8f, "tilt" to 1.0f, "shake" to 1.0f,
        )

        private const val NOT_SET = -1f
        private const val HALF = 0.5f
        private const val TWO_PI = (2 * PI).toFloat()
        private const val MS_PER_SECOND = 1000f
        private const val MAX_FRAME_SECONDS = 0.05f

        private const val MOOD_RATE = 6f
        private const val WANDER_RATE = 8f
        private const val ATTENTION_RATE = 10f
        private const val MOUTH_RATE = 18f
        private const val BREATH_SECONDS = 4.2f

        private const val FIRST_BLINK_MIN_S = 1.5f
        private const val FIRST_BLINK_MAX_S = 4f
        private const val BLINK_SECONDS = 0.16f
        private const val DOUBLE_BLINK_SECONDS = 0.36f
        private const val DOUBLE_BLINK_CHANCE = 0.2f
        private const val BLINK_GAP_MIN_S = 2.2f
        private const val BLINK_GAP_MAX_S = 5.0f

        private const val FIRST_WANDER_MIN_S = 2f
        private const val FIRST_WANDER_MAX_S = 4f
        private const val WANDER_X = 0.3f
        private const val WANDER_Y = 0.2f
        private const val WANDER_GAP_MIN_S = 2.5f
        private const val WANDER_GAP_MAX_S = 4.5f

        private const val TAP_LOOK_RANGE = 120f
        private const val TAP_LOOK_RAISE = 60f
        private const val TAP_LOOK_SECONDS = 1.2f

        private const val CELEBRATE_SPARKLES = 7
        private const val SPARKLE_CENTER_Y = 215f
        private const val SPARKLE_RISE = 10f
    }
}
