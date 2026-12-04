package com.alif.app.feature.lesson.domain

import com.alif.app.core.domain.repository.ConfigRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Beta voice collection: whether `config/app.featureFlags.uploadVoiceRecordings` is on, following the server copy. */
class ObserveVoiceCollectionUseCase(private val config: ConfigRepository) {
    operator fun invoke(): Flow<Boolean> = config.observeConfig().map { it.uploadsRecordings }.distinctUntilChanged()
}
