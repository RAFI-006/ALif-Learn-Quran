package com.alif.app.core.domain.usecase

import com.alif.app.core.platform.MicPermission

/** True once the learner has allowed the microphone (decides whether the Microphone Access screen is shown). */
class HasMicAccessUseCase(private val mic: MicPermission) {
    operator fun invoke(): Boolean = mic.isGranted()
}
