# ALIF architecture

## 1. Feature first
Each feature owns its folder: `feature/<name>/{domain, presentation, di}` (+ `data` when it has
private data). Shared things live in `core/`. Features never import each other; navigation between
them happens only in `core/navigation/AlifNavHost.kt` via callbacks.

## 2. Clean Architecture layers
```
presentation (Compose screens, ViewModels)  →  domain (models, use cases, repository interfaces)  ←  data (Room, DataStore, Ktor, ONNX)
```
- **domain** has no Android/iOS/Compose imports. Pure Kotlin, easy to unit test.
- **data** implements domain interfaces (`ProgressRepositoryImpl : ProgressRepository`).
- **presentation** talks to use cases, never to Room/Ktor/ONNX directly.

## 3. SOLID in practice
- **S**: one use case = one action (`RecordAndScoreUseCase`, `SaveLetterResultUseCase`).
- **O**: new scoring rules → new `ScorerConfig` JSON / new scorer class, not edits all over the UI.
- **L**: `PhonemeModel` / `AudioRecorder` implementations are swappable (Android, iOS, fakes in tests).
- **I**: small interfaces (`ProfileRepository` vs `ProgressRepository`).
- **D**: features depend on interfaces; Koin wires implementations (`platformModule` for platform code).

## 4. State management (MVI on multiplatform ViewModel)
- `State`: one immutable data class per screen, exposed as `StateFlow`.
- `Intent`: user actions → `vm.onIntent(...)`.
- `Effect`: one-off events (navigate, play audio, message) via a `Channel`.
- Screens are split into `XxxRoute` (wires the ViewModel) and stateless `XxxScreen(state, onIntent)`.

## 5. Offline first
- Room is the single source of truth; UI observes `Flow`s from it.
- Every write is local first; rows carry `synced = false`; `SyncManager` pushes later (no-op in MVP).
- Settings in DataStore. The model downloads once, then everything works offline.
- **Never store or upload audio** — only scores and heard sounds as text. One exception, beta only:
  with `config/app.featureFlags.uploadVoiceRecordings = true` (set in `alif-dev` only) each Say-step recording is
  saved as WAV and uploaded to Storage `recordings/{uid}/` for training (`RecordingRepository`,
  `SaveRecordingUseCase`, upload in the sync pass). See `docs/context/ALIF — Beta voice collection.md`.

## 6. Routing
Type-safe `@Serializable` routes in `core/navigation/Routes.kt`. Arguments are fields
(`Route.Lesson(glyph)`); ViewModels receive them via Koin `parametersOf`.

## 7. DI
Koin modules: `platformModule` (expect/actual) + `coreModule` + one module per feature, started in
`initKoin()` from `AlifApplication` (Android) and `MainViewController` (iOS).

## 8. Responsive UI
Wrap with `AlifTheme` (provides `ScreenUtil`). Use `20.w` for horizontal sizes, `56.h` for vertical,
`24.r` for radii/square sizes, `16.ssp` for text. Design size: 393 × 852 (iPhone 15).

## 9. Pronunciation (ML)
`PronunciationEngine` = download (first use) → load → `AudioPreprocessor` → `PhonemeModel.infer` →
`LetterScorer`. Rules and numbers: `docs/context/ALIF — App build guide (for the coding agent).md`.
Model-side tuning is done by the developer himself (notebook in `ml/notebooks`); the app only reads the JSON configs.
