package com.alif.app.core.ui.theme

/** Animation durations (ms). Calm and short: motion explains a change, it never delays the learner. */
object AlifMotion {
    const val QUICK_MS = 200
    const val STANDARD_MS = 320
    const val EMPHASIZED_MS = 600

    /** Tab switch "fade through": the old tab fades out, then the new one fades in. */
    const val TAB_FADE_OUT_MS = 90
    const val TAB_FADE_IN_MS = 210

    /** How far (as a fraction of its height) content slides while it fades in. */
    const val SLIDE_FRACTION = 4

    /** On a screen push/pop, the screen underneath moves 1/n of the width (standard parallax). */
    const val PARALLAX_FRACTION = 3
}
