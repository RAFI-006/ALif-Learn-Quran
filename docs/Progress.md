# ALIF — Progress (as of 30 Nov 2026)

What is done, what is half-done, and what is still open. Built from the code in `composeApp/`,
the `ml/` folder and `docs/context/ALIF — Status & next steps.md`.

## Firebase migration phases (read this first in a new chat)

- [x] 1. Backend folder `firebase/` — files from `alif-firebase-dev/` placed; rules = schema §10; runtime kept at Node 24 (developer's choice, doc says 20); `npm install` + `npm run build` clean. Not deployed.
- [x] 2. Cleanup — no Supabase/Flutter/RN code or audio packs existed. `Teacher` = `noor`/`khurram` (+ `id`, rig girl/boy; Yusuf/Amal removed). `AgeRange` → `AgeGroup` with schema ids + `PREFER_NOT_TO_SAY`; `AddressAs` stores schema `gender` ids. DataStore profile → Room and glyph → `letterId` keys moved to Phase 3 (need the new tables). Build + 49 tests green.
- [x] 3. Data layer — Room v2: all 9 tables of §4 (`profile`, `attempts`, `progress`, `sessions`, `response_lines`, `app_config`, `content_manifest`, `voice_cache`, `pending_feedback`) with embedded `SyncColumns`; DAOs incl. pending/markSynced/markFailed/reassign. Firestore DTOs (`core/data/remote/model`, GitLive 2.8.0 `Timestamp`; subscription fields never uploaded). Mappers in `core/data/mapper`. `LetterIds.kt` (glyph ↔ letterId; domain still uses glyphs), `Teachers.kt`. Profile moved DataStore → Room. Rows use `LOCAL_UID` until Phase 4 re-keys them. DB v1 → destructive (dev data only). 76 tests green.
- [x] 4. Firebase wiring — GitLive 2.8.0 auth/firestore/functions/storage (`firebaseModule`; Firestore db `alif`, memory cache only; functions us-central1); google-services plugin 4.6.0. Google sign-in = Credential Manager 1.6.0 + googleid 1.2.1 (`GetSignInWithGoogleOption`, web client from google-services.json); iOS stub. `AuthRepository` + `AuthUserIdProvider` (uid flow; repos re-query on change). Sign-in claims `LOCAL_UID` rows (`UserDataDao.claim`) unless the phone already has that user. Sign-in screen wired (error text, cancel = no error). Not yet tested on a real phone. 81 tests green.
- [x] 5. Sync — `FirestoreSyncManager` (profile newest-wins per doc + server-only fields; progress merge per §5 with server read → merge → write; attempts batched ≤500, same id = same doc). `UserRemoteDataSource` (Firestore impl). Triggers: app start/sign-in (`SyncTriggers`), after every local write (repos → `SyncScheduler.requestSync`), Android WorkManager 2.12.0 (one-off on network + periodic 6 h, exponential retry; Koin `workManagerFactory`), iOS foreground + `SyncBackOff`. `SignOutUseCase`: final upload, clear local rows only if it succeeded. Config/responses refresh → Phases 6/7. 102 tests green.
- [x] 6. Config + manifest — `ConfigRepository` (defaults until fetched), `ManifestRepository` (installed versions), `FirestoreContentSync` (config/app + config/manifest each sync pass, best effort; scorer/meta downloaded only if newer than installed-or-bundled and URL isn't `REPLACE`). `KtorFileDownloader`: `.part` → sha256 (pure-Kotlin `Sha256`, skipped if placeholder) → atomic move. **Model: local file first** — `ModelFiles(modelsDir())` = Android `getExternalFilesDir("models")`; if `alif_phoneme_int8.onnx` exists it's used as-is (no download, no sha256). Otherwise download from manifest; `REPLACE`/missing URL → `ModelNotHostedException` naming the folder. `AppConfig.MODEL_URL` removed. ViewModels still use `AppConfig` constants (switch to `ConfigRepository` in Phase 9). 116 tests green.
- [x] 7. Voice lines — `VoiceLineRepositoryImpl` (§6: `voice_cache` hit with same text + file → offline; else `getVoiceLine` → Storage download URL → `voice/{teacher}/{lang}/{hash}.mp3`, 4 s timeout; else caption only). Prefetch = `VoicePrefetch` in every sync pass (batch `getVoiceLines` for missing/stale keys, ≤300 per call; failed keys retried next pass). `FirestoreContentSync` refreshes `responses/{lang}` when the manifest version is newer. `VoicePlaylist` (§3.6) + `Speech`; `SpeakUseCase` plays lines in order at `VoiceSpeed.rate`, caption-only lines get a reading pause. `AudioPlayer`: Android MediaPlayer, iOS AVAudioPlayer (compiles, untested). Lesson: intro → say at start, playlists after scoring, captions = `NoorLine.Spoken`, tapping the mic cuts the teacher off, avatar `teacherSpeaking`/`teacherDone`. Languages without lines fall back to English. Not yet heard on a real phone. 141 tests green.
- [ ] 8. Onboarding + profile on Room, returning user, "Restoring your progress…"
  - Plan (agreed 29 Nov, not started): after sign-in check `users/{uid}` → new learner = Welcome/onboarding; returning = "Restoring your progress…" (download profile + progress into Room, Retry on failure, never write a blank profile) → Home. Splash: signed in + mid-onboarding → resume at `onboardingStep`. Home greeting with the Google first name. Remove leftover DataStore onboarding data. Tests for each path.
  - Open: "Restoring your progress…" has no Stitch design yet — developer will decide later (simple Midnight-lapis placeholder vs. design first).
- [ ] 9. Lesson flow (record → ONNX → score → Room → teacher reaction → 3 tries)
- [ ] 10. Deletion flows (§8) + Cloud Functions `deleteAlifData` / `deleteAccount`
- [x] **Offline Voice Setup (model download), 30 Nov.** `ModelRepository` (`ml/model`) exposes `StateFlow<ModelState>` (NotInstalled / NeedsConfirmation / Downloading / Verifying / Ready / Failed) with `ensureModel` / `retry` / `cancel`. Ready check: installed version = manifest version for meta, scorer and model, file exists, size matches → no request. Pre-checks: offline → Failed(OFFLINE); free space < size × 1.2 → Failed(STORAGE); mobile data → NeedsConfirmation. Download order meta → scorer → onnx with Ktor (redirects, no total timeout, 30 s socket/connect) + okio into `<appFiles>/models/tmp/<file>.part` (64 KB chunks; progress every 1% / 250 ms). Resume with `Range` (206 appends, 200 restarts, `.part.version` note → new manifest version deletes the old part); 3 retries with back-off. Verify size + streaming sha256 (okio `HashingSink`), one re-download on mismatch, then Failed(CHECKSUM). Install = atomic move to `models/<version>/<file>` + ONE Room transaction (`content_manifest` gained `local*Path`, DB v3 auto-migration), then old version folders deleted (folders with an open ONNX session kept). `ModelSessionProvider` = the one shared ONNX session, opened lazily from `modelPath`. **Debug switch kept:** no model URL (or placeholder) → the hand-copied file in `getExternalFilesDir("models")` is used. A manifest entry without real URL + sha256 + size counts as not hosted. Content sync now only refreshes the manifest (server wins, installed columns kept in the same transaction); it no longer downloads scorer/meta. Platform: `freeSpaceBytes` / `isOnline` / `isUnmeteredNetwork` (Android ConnectivityManager + StatFs, iOS NWPathMonitor + NSFileManager). Android: WorkManager unique work `alif-model-download` as a dataSync foreground job with a progress notification (Pause action) and a "Noor is ready" notification; the repository reads WorkInfo. iOS: in-process download only (TODO: background URLSession). UI: Stitch "ALIF - Offline Voice Setup" as an overlay with its own `VoiceSetupViewModel`. Opening any lesson starts the download on Wi-Fi only; tapping the mic before Ready opens the screen; states downloading (MB of MB, time left, Pause), paused/Resume, verifying, mobile-data question, errors with Retry (offline, storage, checksum, network, not hosted). When Ready the learner goes straight into recording. 188 tests green (+26: 17 download tests with a fake HTTP engine + fake file system, 7 voice-setup VM, 4 time-left estimate, lesson tests updated); Android + iOS compile.
  - **Order changed (30 Nov, developer's call): model download before the mic permission.** Chapter → Lesson always (no Microphone Access gate before the lesson). Tapping the mic: no model → voice setup; model Ready but no mic → `LessonEffect.OpenMicAccess` opens the Microphone Access screen, which pops back to the same lesson (`MicAccessEffect.BackToLesson`); on return (`LessonIntent.ReturnToLesson`) allowed → recording starts, skipped → Noor's "I need the mic" line. Blocked mic → Settings is handled only by the Microphone Access screen (`NoorLine.MicBlocked` + `noor_mic_blocked` removed). 189 tests green.
  - Open: real HF URLs, sha256 and sizes in `config/manifest` (until then the debug switch is used); the 52 new `voice_setup_*` strings are English only; the Android 13+ notification permission is never requested at runtime (the download still runs, the notification is just hidden); not yet tried on a real phone. The plan had auto-start on "Letter 1's Listen step"; there is no Listen step yet (Noor's intro plays at the start of Say), so it starts when any lesson opens.
- [x] **Beta voice collection, 2 Dec** (`docs/context/ALIF — Beta voice collection.md`). With `config/app.featureFlags.uploadVoiceRecordings = true` (alif-dev only) each scored Say recording is saved as WAV (PCM16, 16 kHz, mono) to `<appFiles>/recordings/{uid}/{letterId}_{mode}_{result}_{attemptId}.wav` and uploaded by the sync pass to Storage `recordings/{uid}/…`, then deleted locally. `SaveRecordingUseCase` (AppScope, after the result), `RecordingRepositoryImpl` (save + `RecordingUpload`), `WavEncoder`, `FirebaseRecordingRemoteDataSource`. Flag off → nothing saved, waiting files deleted. `storage.rules` updated with the alif-dev bucket check, **deployed to alif-dev 2 Dec**. 222 tests green; Android + iOS compile.
  - Open: set the flag in alif-dev `config/app`; Phase 10 deletion must also delete `recordings/{uid}/`; beta privacy policy + Play Data safety (developer).
- ⏳ Waiting for developer "go": `firebase deploy`, seed + warm-up scripts, secrets.

## Summary

| Area | Status |
|---|---|
| Model work for the MVP (ONNX, scorer 1.1, test on 196 clips) | ✅ Done (26 Nov) |
| KMP project setup (architecture, DI, navigation, storage) | ✅ Done, compiles |
| Android debug build | ✅ Builds (`composeApp-debug.apk`, 28 Nov) |
| Unit tests | ✅ 45 tests in 8 suites, all passing (28 Nov) |
| Screens: Splash → Sign-in → Onboarding → Home → Chapter → Lesson | ✅ Built to the Stitch designs |
| Profile screen | 🟡 Placeholder only |
| Model download manager (Offline Voice Setup) | ✅ Resume, sha256, WorkManager foreground job, UI; waiting for real HF URLs in the manifest |
| Real-phone check of record → ONNX → score against `letter_scorer.csv` | ⬜ Not confirmed yet |
| Google sign-in, progress sync to a server | ⬜ Not started (stubs) |
| iOS (ONNX + recorder) | ⬜ Not started (`TODO()` stubs) |

## 1. Model side (`ml/`) — done

- Pronunciation model: IqraEval `Iqra_wav2vec2_base`, exported to ONNX with dynamic length.
  `ml/models/alif_phoneme_int8.onnx` (299 MB, 93% verdict agreement with fp32) and the fp32 copy.
- Scorer **alif-letter-1.1-family**: exact letter → 90–100, same sound family → 80–89 (pass),
  other family → below 80 ("sounded like X"), nothing heard → 0. 3 tries, then Noor lets the learner continue.
- Config files: `ml/config/alif_letter_scorer.json`, `alif_model_meta.json`, `alif_expected_sounds.json`.
  The two app configs are also copied into `composeResources/files/ml/`.
- Python reference: `ml/reference/alif_letter_scorer_reference.py`. Test data: `ml/testdata/` (wav clips) + `letter_scorer.csv`.
- MVP test: 150/196 correct clips pass (77%); with 3 tries, 54 of 56 letter-per-speaker combinations pass.
- Tools: Colab notebook `ml/notebooks/ALIF_v2.ipynb`, browser recorder `ml/poc/alif-pronunciation-poc.html`.

## 2. App foundation (`core/`) — done

- Feature-first packages, clean layers, MVI base (`MviViewModel`: State / Intent / Effect).
- Type-safe routes (`Route`) and one `AlifNavHost` that owns all navigation.
- Koin modules for core, platform and each feature.
- Offline first: Room KMP (letter progress + attempts, never audio) and DataStore (settings, onboarding answers).
- `AppResult` / `AppError`, `DispatcherProvider`, `AppConfig` (pass mark 80, skill minimum 70, 3 tries).
- ScreenUtil sizes (`.w .h .r .ssp`, design size 393 × 852).
- "Midnight lapis" theme: colours, fonts (Arabic font), type scale, brushes, shadows, motion.
- Shared components: buttons, badges, bottom bar, mastery bar, note card, page dots, step bar,
  star canopy, khatam watermark, logo arch, screen scaffold.
- Animated teacher (Noor): avatar art, canvas, controller with cues (has unit tests).
- Strings in 6 languages: English, Arabic, Bengali, Hindi, Indonesian, Malayalam.

## 3. Screens

| Screen | Status | Notes |
|---|---|---|
| Splash | ✅ | Sends to Sign-in or Home depending on onboarding |
| Sign-in | 🟡 UI done | Google sign-in not wired; the button skips ahead. Terms / Privacy links have no URL yet |
| Welcome | ✅ | 3 swipeable intro pages: Iqra, Seeking knowledge, Meet ALIF (Stitch, Dec 2026 redesign) |
| Language | ✅ | Saves teaching language |
| Gender (how to address the learner) | ✅ | |
| Age | ✅ | Finishes onboarding → Home |
| Home | ✅ | Chapter progress, continue lesson. Bookmarks and Progress buttons go nowhere yet (screens not designed) |
| Chapter (28-letter grid, RTL) | ✅ | Progress per letter, practice streak. "How to read" sheet and Progress screen not designed yet |
| Lesson (Listen → Say → Write → Result) | ✅ | Noor's lines, captions, mic levels, 3-tries rule, "nothing heard" doesn't count as a try, Continue anyway, next letter |
| Writing sheet (tracing) | ✅ | Own ViewModel; glyph guide + simple tracing score |
| Profile | 🟡 Placeholder | Waiting for the Stitch "Profile" design; teacher picker not built |

## 4. Pronunciation pipeline in the app

- ✅ `AndroidAudioRecorder` (AudioRecord, 16 kHz mono) and `AudioPreprocessor` (gentle trim).
- ✅ `OnnxPhonemeModel` on Android (onnxruntime-android).
- ✅ `LetterScorer.kt` — Kotlin port of scorer 1.1, unit-tested (`LetterScorerTest`).
- ✅ `PronunciationEngine`, `PrepareModelUseCase`, `RecordAndScoreUseCase` (saves the attempt, never audio),
  `SaveLetterResultUseCase` (best scores, 50% pronunciation + 50% handwriting ≥ 80 = mastered).
- ✅ `ModelRepository` + `ModelInstaller`: resumable download (Range), sha256, atomic install, WorkManager
  foreground job on Android (see "Offline Voice Setup" above). Still missing: the real Hugging Face URLs,
  sha256 and sizes in `config/manifest`.
- ⬜ Real-phone check against `ml/testdata/letter_scorer.csv` (build order step 1) not yet recorded as done.

## 5. Tests (last run 28 Nov 2026, all green)

| Suite | Tests |
|---|---|
| LessonViewModelTest | 11 |
| ObserveChapterOverviewUseCaseTest | 6 |
| PracticeStreakTest | 6 |
| ScoreHandwritingUseCaseTest | 6 |
| ChapterViewModelTest | 4 |
| WritingViewModelTest | 4 |
| AvatarControllerTest | 4 |
| LetterScorerTest | 4 |
| **Total** | **45** |

Fakes live in `commonTest/.../testing/Fakes.kt` (no mocking library).

## 6. Open items (from the code's TODOs)

**Needed for the Android MVP**
1. Put the Hugging Face `resolve/<commit>` URLs, sha256 and sizeBytes of the three ML files into `config/manifest` (until then the hand-copied model is used).
2. Run the spike on a real phone and compare scores with `ml/testdata/letter_scorer.csv`.
3. ~~Model download: sha256 check and resume support.~~ Done 30 Nov (Offline Voice Setup).
4. Ask for the mic permission at the first Say step (with Noor explaining why), not at app launch;
   handle "denied".
5. Translations: English has 194 strings, the other 5 languages have ~171 — about 23 strings still to translate.

**After designs exist**
- Profile screen (Stitch design), teacher picker.
- Progress screen, Bookmarks screen, "how to read right-to-left" sheet.
- Dark mode palette.

**Later**
- Google sign-in (Credential Manager / GoogleSignIn) via an `AuthRepository`; learner's first name on Home.
- Progress sync to a backend (`SyncManager` is a no-op).
- Terms and Privacy Policy URLs.
- iOS: ONNX Runtime (`IosOnnxPhonemeModel`, see `docs/IOS_ONNX.md`), recorder (`IosAudioRecorder`,
  AVAudioEngine), Xcode project (`iosApp/README.md`).
- Model tuning after launch (smaller int8, better model or fine-tuning, stricter rules) — done by you, with guidance.

## 7. Docs that are out of date

- `README.md` still says "Not compiled yet"; the app now builds and the tests pass.
