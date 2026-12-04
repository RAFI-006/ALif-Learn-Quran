package com.alif.app.platform

import android.content.Context

/** Set once in AlifApplication; used by expect/actual helpers that need a Context. */
object AndroidContextHolder {
    lateinit var context: Context
}
