# ALIF — Kotlin Multiplatform (Android + iOS)

Learn Arabic, one letter at a time. Compose Multiplatform app, shared UI and logic, offline first,
with on-device pronunciation scoring (ONNX).

> Boilerplate created 27 Nov 2026. **Not compiled yet** (it was written without network access).
> First step: open in Android Studio, sync Gradle, fix any version that doesn't resolve
> (see `gradle/libs.versions.toml`), then run the unit tests and the Android app.

## Stack

| Concern | Choice |
|---|---|
| UI | Compose Multiplatform (Material 3), shared for Android + iOS |
| Architecture | Feature-first packages, Clean Architecture layers (presentation → domain ← data), SOLID |
| State management | Multiplatform `ViewModel` + `StateFlow` (MVI: State / Intent / Effect) — `core/presentation/MviViewModel` |
| Routing | Navigation Compose (multiplatform) with **type-safe `@Serializable` routes** — `core/navigation` |
| DI / service locator | Koin (`koinViewModel()`, modules per feature) |
| Local storage (offline first) | **Room KMP** for progress + attempts (source of truth), **DataStore** for settings (the "Hive box" equivalent) |
| Responsive | `ScreenUtil` (flutter_screenutil style): `20.w`, `56.h`, `24.r`, `16.ssp`, design size 393 × 852 |
| Networking | Ktor client (model download now, progress sync later) |
| On-device ML | ONNX Runtime (Android: `onnxruntime-android`; iOS: `onnxruntime-objc`, TODO) |

## Project layout

```
Alif/
├── composeApp/src/
│   ├── commonMain/kotlin/com/alif/app/
│   │   ├── app/                 App root + AppViewModel (start destination)
│   │   ├── core/
│   │   │   ├── common/          AppResult, AppError, UseCase, DispatcherProvider, AppConfig
│   │   │   ├── presentation/    MviViewModel (state management base)
│   │   │   ├── navigation/      Routes (type-safe) + AlifNavHost (only place that navigates)
│   │   │   ├── di/              coreModule, expect platformModule, initKoin
│   │   │   ├── ui/              theme (Midnight lapis), responsive (ScreenUtil), components
│   │   │   ├── domain/          shared models (Alphabet, LetterProgress…) + repository interfaces
│   │   │   ├── data/            Room (db), DataStore, repository implementations
│   │   │   ├── sync/            SyncManager (offline first; no-op for MVP)
│   │   │   └── platform/        expect helpers (files dir, time)
│   │   ├── ml/                  PronunciationEngine, audio (recorder interface, preprocessing),
│   │   │                        model (PhonemeModel, ModelRepository, configs), scoring (LetterScorer)
│   │   └── feature/
│   │       ├── onboarding/      domain · presentation · di
│   │       ├── home/            domain · presentation · di
│   │       ├── chapter/         domain · presentation · di   (28-letter grid, RTL)
│   │       ├── lesson/          domain · presentation · di   (Listen → Say → Write → Result, 3-tries rule)
│   │       └── profile/         presentation · di
│   ├── commonMain/composeResources/   files/ml (scorer + meta JSON), font, drawable
│   ├── commonTest/              LetterScorerTest
│   ├── androidMain/             Application, MainActivity, ONNX model, AudioRecord recorder, platformModule
│   └── iosMain/                 MainViewController, platformModule, ONNX + recorder stubs (TODO)
├── iosApp/                      SwiftUI entry (see iosApp/README.md to add the Xcode project)
├── ml/                          models, config, notebooks, reference scorer, testdata, POC
└── docs/
    ├── context/                 Status & next steps · Product & Design Brief · App build guide
    ├── stitch/                  your Stitch exports
    ├── ARCHITECTURE.md
    └── IOS_ONNX.md
```

## Before the first run

1. Copy `alif_model_meta.json` and `alif_letter_scorer.json` into `composeApp/src/commonMain/composeResources/files/ml/`.
2. Upload `alif_phoneme_int8.onnx` to a Hugging Face model repo and set `AppConfig.MODEL_URL`.
3. Android: run `composeApp` on a real device (microphone). iOS: follow `iosApp/README.md` and `docs/IOS_ONNX.md`.

See `docs/ARCHITECTURE.md` for the rules every new feature should follow.
