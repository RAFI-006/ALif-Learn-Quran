package com.alif.app.core.domain.usecase

import com.alif.app.core.platform.MicPermission

/** The system won't ask again: send the learner to the app's Settings page to turn the mic on. */
class OpenMicSettingsUseCase(private val mic: MicPermission) {
    operator fun invoke() = mic.openSettings()
}
