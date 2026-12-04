package com.alif.app.core.domain.usecase

import com.alif.app.core.platform.MicAccess
import com.alif.app.core.platform.MicPermission

/** Asks for the microphone (system dialog) — from the Microphone Access screen or the lesson mic. */
class RequestMicAccessUseCase(private val mic: MicPermission) {
    suspend operator fun invoke(): MicAccess = mic.request()
}
