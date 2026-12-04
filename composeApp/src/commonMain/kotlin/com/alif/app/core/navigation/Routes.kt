package com.alif.app.core.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe routes (Navigation Compose for Compose Multiplatform). Arguments are fields,
 * checked at compile time — no string paths.
 * Flow: Splash → SignIn → Welcome → Language → Gender → Age → Main (Home · Learn · Profile tabs, see MainTabs).
 * Lessons start only from the Learn tab: Main → Lesson, or Main → VoiceSetup → Lesson while the
 * listening model isn't on the phone yet (VoiceSetup replaces itself with the lesson once it is ready).
 * At the first Say attempt the lesson opens MicAccess (while the mic isn't allowed), which returns to it.
 */
sealed interface Route {
    @Serializable data object Splash : Route
    @Serializable data object SignIn : Route
    @Serializable data object Welcome : Route
    @Serializable data object Language : Route
    @Serializable data object Gender : Route
    @Serializable data object Age : Route
    @Serializable data object Main : Route
    @Serializable data class MicAccess(val glyph: String) : Route
    @Serializable data class VoiceSetup(val glyph: String) : Route
    @Serializable data class Lesson(val glyph: String) : Route
}
