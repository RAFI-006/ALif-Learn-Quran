package com.alif.app.core.domain.usecase

import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The learner's teacher (Noor or Khurram), following the saved profile. */
class ObserveTeacherUseCase(private val profiles: ProfileRepository) {
    operator fun invoke(): Flow<Teacher> = profiles.observeProfile().map { it.teacher }.distinctUntilChanged()
}
