package com.alif.app.core.ui.avatar

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AvatarControllerTest {
    private val rig = AvatarRig(
        format = "alif-avatar",
        version = 1,
        id = "test",
        name = "Test",
        viewBox = listOf(400f, 480f),
        pivots = mapOf("body" to listOf(200f, 480f), "head" to listOf(200f, 300f)),
        palette = emptyMap(),
        layers = listOf(RigLayer(type = "face")),
        face = FaceSpec(
            eyes = EyesSpec(listOf(172f, 222f), listOf(228f, 222f), 8f, 10f, "#000000"),
            brows = BrowsSpec(listOf(172f, 199f), listOf(228f, 199f), 28f, 4f, "#000000"),
            mouth = MouthSpec(listOf(200f, 276f), 34f, "#000000", "#000000"),
        ),
    )
    private val behaviors = AvatarBehaviors(
        format = "alif-avatar-behaviors",
        version = 1,
        chapter = 1,
        moods = mapOf("neutral" to MoodTarget(smile = 0.35f), "happy" to MoodTarget(smile = 0.95f)),
        events = mapOf("letterPassed" to EventSpec(trigger = "celebrate", mood = "happy", holdMs = 1000)),
    )

    private fun AvatarController.run(seconds: Float): AvatarPose {
        var pose = update(0f)
        repeat((seconds / FRAME).toInt()) { pose = update(FRAME) }
        return pose
    }

    @Test fun passingCelebratesWithSparklesThenSettlesBack() {
        val c = AvatarController(rig, behaviors)
        c.run(1f)
        c.onEvent("letterPassed")
        val celebrating = c.run(0.6f)
        assertTrue(celebrating.smile > 0.8f, "smile ${celebrating.smile}")
        assertTrue(celebrating.sparkles.isNotEmpty())

        val settled = c.run(3f)
        assertTrue(abs(settled.smile - 0.35f) < 0.05f, "smile ${settled.smile}")
        assertTrue(settled.sparkles.isEmpty())
    }

    @Test fun unknownEventsAreIgnored() {
        val c = AvatarController(rig, behaviors)
        c.onEvent("notAnEvent")
        assertEquals(0.35f, c.run(1f).smile, 0.01f)
    }

    @Test fun learnersVoiceMakesTheTeacherLeanIn() {
        val calm = AvatarController(rig, behaviors)
        val attentive = AvatarController(rig, behaviors).apply { setAttention(1f) }
        val calmPose = calm.run(1f)
        val attentivePose = attentive.run(1f)
        assertTrue(attentivePose.browRaise - calmPose.browRaise > 0.25f)
        assertTrue(attentivePose.headScale > calmPose.headScale)
    }

    @Test fun filesFromANewerAppAreRefused() {
        val newer = """{"format":"alif-avatar-behaviors","version":2,"chapter":1}"""
        assertFailsWith<IllegalArgumentException> { AvatarJson.behaviors(newer) }
    }

    private companion object {
        const val FRAME = 1f / 60f
    }
}
