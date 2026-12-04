package com.alif.app.feature.home.domain

import com.alif.app.core.domain.model.Alphabet
import com.alif.app.core.domain.model.ArabicLetter
import com.alif.app.core.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class ChapterProgress(val mastered: Int, val total: Int, val nextLetter: ArabicLetter) {
    val percent: Int get() = mastered * 100 / total
}

class ObserveChapterProgressUseCase(private val progress: ProgressRepository) {
    operator fun invoke(): Flow<ChapterProgress> = progress.observeAll().map { list ->
        val mastered = list.filter { it.mastered }.map { it.glyph }.toSet()
        val next = Alphabet.letters.firstOrNull { it.glyph !in mastered } ?: Alphabet.letters.last()
        ChapterProgress(mastered.size, Alphabet.letters.size, next)
    }
}
