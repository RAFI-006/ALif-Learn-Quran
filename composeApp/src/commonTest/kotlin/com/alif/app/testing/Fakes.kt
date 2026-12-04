package com.alif.app.testing

import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.AuthUser
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.domain.repository.ProfileRepository
import com.alif.app.core.domain.repository.ProgressRepository
import com.alif.app.ml.audio.AudioRecorder
import com.alif.app.ml.model.ModelMeta
import com.alif.app.ml.model.ModelFailure
import com.alif.app.ml.model.ModelRepository
import com.alif.app.ml.model.ModelState
import com.alif.app.ml.model.PhonemeModel
import com.alif.app.ml.model.ScorerConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.math.sin

/** In-memory progress store. */
class FakeProgressRepository(initial: List<LetterProgress> = emptyList(), attemptTimes: List<Long> = emptyList()) : ProgressRepository {
    val progress = MutableStateFlow(initial.associateBy { it.glyph })
    val times = MutableStateFlow(attemptTimes)
    val attempts = mutableListOf<Attempt>()

    override fun observeAll(): Flow<List<LetterProgress>> = progress.map { it.values.toList() }
    override fun observe(glyph: String): Flow<LetterProgress> = progress.map { it[glyph] ?: LetterProgress(glyph) }
    override fun observeAttemptTimes(): Flow<List<Long>> = times

    override suspend fun saveAttempt(attempt: Attempt) {
        attempts += attempt
        times.update { it + attempt.createdAtMillis }
    }

    override suspend fun updateProgress(progress: LetterProgress) = this.progress.update { it + (progress.glyph to progress) }
}

/** Tiny vocabulary and scorer rules, the same shape as LetterScorerTest. */
object TestScoring {
    val vocab = listOf("<pad>", "q", "k", "s", "S", "b", "m", "aa", "a", "f", "<", "n")
    val meta = ModelMeta(vocab = vocab, blank = 0, modelVersion = "test")
    val config = ScorerConfig(
        scorer = "alif-letter-1.1-family",
        families = listOf(listOf("ا", "ع", "ح", "ه"), listOf("خ", "غ", "ق", "ك"), listOf("س", "ص"), listOf("ب", "م", "ف", "و")),
        tokenToLetter = mapOf("q" to "ق", "k" to "ك", "s" to "س", "S" to "ص", "b" to "ب", "m" to "م", "f" to "ف", "<" to "ا", "n" to "ن"),
        vowels = listOf("a", "aa", "i", "ii", "u", "uu"),
        firstSoundTokens = mapOf(
            "ق" to listOf("q"), "ك" to listOf("k"), "س" to listOf("s"), "ص" to listOf("S"),
            "ب" to listOf("b"), "م" to listOf("m"), "ف" to listOf("f"), "ا" to listOf("<"), "ن" to listOf("n"),
        ),
    )

    /** Model output where each token is the clear winner for 3 frames. */
    fun clip(vararg tokens: String): Array<FloatArray> = tokens.flatMap { tok ->
        List(3) { FloatArray(vocab.size) { 0.01f }.also { it[vocab.indexOf(tok)] = 0.9f } }
    }.toTypedArray()
}

/**
 * Noor's model, Ready unless [ready] is false. [ensureModel] then finishes the download at once, fails while
 * [offline], or stays downloading while [holdDownload] (to test the screens in between).
 */
class FakeModelRepository(ready: Boolean = true, var offline: Boolean = false, var holdDownload: Boolean = false) : ModelRepository {
    override val state = MutableStateFlow<ModelState>(if (ready) READY else ModelState.NotInstalled)
    override var downloadsInBackground: Boolean = true
    val ensureCalls = mutableListOf<Boolean>()
    var retries = 0
    var cancels = 0

    override suspend fun ensureModel(userConfirmedCellular: Boolean) {
        ensureCalls += userConfirmedCellular
        if (state.value is ModelState.Ready) return
        state.value = when {
            offline -> ModelState.Failed(ModelFailure.OFFLINE, canRetry = true)
            holdDownload -> ModelState.Downloading(0L, TOTAL_BYTES)
            else -> READY
        }
    }

    override suspend fun retry() {
        retries++
        ensureModel(userConfirmedCellular = false)
    }

    override fun cancel() {
        cancels++
        state.value = ModelState.Failed(ModelFailure.CANCELLED, canRetry = true)
    }

    override suspend fun discardModel() { state.value = ModelState.NotInstalled }
    override suspend fun loadMeta(ready: ModelState.Ready) = TestScoring.meta
    override suspend fun loadScorerConfig(ready: ModelState.Ready) = TestScoring.config

    companion object {
        val READY = ModelState.Ready("test.onnx", metaPath = null, scorerPath = null)
        const val TOTAL_BYTES = 299_000_000L
    }
}

/** Returns whatever [output] the test sets ("what the model heard"); fails to load while [broken]. */
class FakePhonemeModel : PhonemeModel {
    var output: Array<FloatArray> = TestScoring.clip("aa")
    var broken = false
    override var isLoaded = false
    override suspend fun load(modelPath: String) {
        check(!broken) { "Not a valid model file" }
        isLoaded = true
    }
    override suspend fun infer(wav: FloatArray) = output
    override fun close() = Unit
}

/** Says something (a short tone) unless [silent]; reports one mic level. */
class FakeAudioRecorder : AudioRecorder {
    var silent = false
    var lastLevel = 0.6f

    override suspend fun recordUtterance(maxMillis: Long, silenceStopMillis: Long, onLevel: (Float) -> Unit): FloatArray? {
        onLevel(lastLevel)
        return if (silent) null else FloatArray(SAMPLES) { sin(it * TONE_STEP) * TONE_GAIN }
    }

    override fun cancel() = Unit

    private companion object {
        const val SAMPLES = 16_000
        const val TONE_STEP = 0.05f
        const val TONE_GAIN = 0.5f
    }
}

/** In-memory onboarding answers. */
class FakeProfileRepository(initial: UserProfile = UserProfile()) : ProfileRepository {
    val profile = MutableStateFlow(initial)

    override fun observeProfile(): Flow<UserProfile> = profile
    override suspend fun getProfile(): AppResult<UserProfile> = AppResult.Success(profile.value)
    override suspend fun saveTeachingLanguage(language: TeachingLanguage) = save { copy(teachingLanguage = language) }
    override suspend fun saveAddressAs(addressAs: AddressAs) = save { copy(addressAs = addressAs, teacher = Teacher.forLearner(addressAs)) }
    override suspend fun saveAgeGroup(ageGroup: AgeGroup?) = save { copy(ageGroup = ageGroup) }
    override suspend fun saveTeacher(teacher: Teacher) = save { copy(teacher = teacher) }
    override suspend fun markOnboarded() = save { copy(onboarded = true) }

    private fun save(change: UserProfile.() -> UserProfile): AppResult<Unit> {
        profile.update(change)
        return AppResult.Success(Unit)
    }
}

/** Auth without Firebase: [nextSignIn] is what the next Google sign-in returns. */
class FakeAuthRepository(signedIn: AuthUser? = null) : AuthRepository {
    private val user = MutableStateFlow(signedIn)
    var nextSignIn: AppResult<AuthUser> = AppResult.Success(TEST_USER)
    var signInCalls = 0

    override val currentUser: StateFlow<AuthUser?> = user

    override suspend fun signInWithGoogle(): AppResult<AuthUser> {
        signInCalls++
        return nextSignIn.also { if (it is AppResult.Success) user.value = it.data }
    }

    var lastSignOutCleared: Boolean? = null

    override suspend fun signOut(clearLocalData: Boolean): AppResult<Unit> {
        lastSignOutCleared = clearLocalData
        user.value = null
        return AppResult.Success(Unit)
    }

    companion object {
        val TEST_USER = AuthUser("uid-1", "Rafi", "r@example.com", null, listOf("google"))
    }
}
