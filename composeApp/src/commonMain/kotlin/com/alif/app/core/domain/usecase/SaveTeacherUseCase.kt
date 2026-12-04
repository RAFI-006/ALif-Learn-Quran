package com.alif.app.core.domain.usecase

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.repository.ProfileRepository

/** Profile: the learner picks their teacher (Noor or Khurram) by hand. */
class SaveTeacherUseCase(private val profiles: ProfileRepository) {
    suspend operator fun invoke(teacher: Teacher): AppResult<Unit> = profiles.saveTeacher(teacher)
}
