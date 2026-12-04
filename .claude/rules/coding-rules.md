# ALIF coding rules (Kotlin + Compose Multiplatform) — always follow

Follow these rules for every line of app code, together with `docs/ARCHITECTURE.md`.
If a rule gets in the way, ask the developer; don't quietly break it.

## 1. Callbacks: one line, logic in named functions
- Every UI callback (`onClick`, `onValueChange`, `onDismiss`, …) is a single call. In screens that is
  `onIntent(...)` or a function reference; the real work happens in the ViewModel.
- Any other lambda that runs logic (`launch { }`, `collect { }`, `map { }`, `onEach { }`) has at most
  2 lines. More than that → move it into a named function. (One call wrapped over several lines counts as one.)
- Not covered: composable content (`Column { … }`, see section 7) and builder DSLs (`module { }`, `NavHost { }`).

```kotlin
// ✅
AlifPrimaryButton(text, onClick = { onIntent(LessonIntent.TapMic) })
LaunchedEffect(Unit) { vm.effects.collect { it.handle(onOpenLesson, onOpenChapter) } }

// ❌ logic inside the callback
onClick = {
    if (state.tries >= 3) showSheet = true
    onIntent(LessonIntent.TapMic)
}
```

## 2. Single-expression style (Kotlin's `=`, like Dart's `=>`)
- A function that is one expression uses an expression body:
  `fun isPassed(score: Float) = score >= AppConfig.UNLOCK_THRESHOLD`
- `onIntent` is a `when` with one call per branch; each branch calls a private, named function:

```kotlin
override fun onIntent(intent: LessonIntent) = when (intent) {
    LessonIntent.TapMic -> recordAttempt()
    LessonIntent.ContinueAnyway -> continueWithoutPass()
    // …one line per intent
}
```

## 3. A separate ViewModel for each piece of business logic
- Every screen has its own ViewModel. A self-contained part with its own logic (e.g. the writing-canvas
  sheet) gets its own ViewModel too. Never share one ViewModel between screens.
- Logic needed in more than one place goes into a use case (`domain/`); each ViewModel calls it.
- Composables contain no business logic: no calculations, no repository/engine calls, no rules like
  "3 tries". They render `State` and send intents. Anything the UI shows (percentages, labels, flags
  like `canContinue`) is computed in the ViewModel and put in `State`.
- ViewModels don't use Android, iOS or Compose UI types (`Color`, `Dp`, `Context`…).

## 4. Imports
Kotlin has no `export` or barrel files like Dart, so keep imports clean this way:
- A feature's Route, Screen, ViewModel and Contract (State / Intent / Effect) live in the same
  `presentation` package. Same package = no imports between them.
- UI files import only Compose, `koinViewModel`, `core.ui.*`, `Res`, their own package and plain
  domain models. Never `ml.*`, `core.data.*`, repositories or use cases: whatever the screen needs
  comes through `State`.
- Our design-system packages may be imported with `*`: `core.ui.theme.*`, `core.ui.responsive.*`,
  `core.ui.components.*`. Import everything else explicitly.
- No unused imports, no fully qualified names in code, no `typealias` tricks to fake re-exports.

## 5. Sizes: always ScreenUtil
- Every size in screens and components uses the ScreenUtil extensions:
  `.w` horizontal (widths, horizontal padding) · `.h` vertical (heights, vertical padding, spacers) ·
  `.r` radii and square things (icons, avatars, round buttons) · `.ssp` text.
- No raw `.dp` / `.sp` outside `core/ui/theme` and `core/ui/responsive`.
- Text uses a `MaterialTheme.typography` style; if a custom size is truly needed, use `.ssp`.

```kotlin
// ✅
Modifier.padding(horizontal = 20.w, vertical = 16.h).size(96.r)
// ❌
Modifier.padding(20.dp).size(96.dp)
```

## 6. Extensions
- Prefer extension functions/properties to utility classes for reusable helpers: mappers
  (`Entity.toDomain()`, `Domain.toEntity()`), repeated modifier chains (`Modifier.alifCard()`),
  small helpers (`Int.asPercentText()`), effect handlers (`HomeEffect.handle(...)`).
- Put them in `XxxExt.kt` next to what they extend; shared ones go under `core/…/ext/`. Make them
  `private` when only one file uses them.
- Don't add extensions on very general types (`String`, `Int`, `Any`) unless several places use them.

## 7. Compose UI
- Each screen = `XxxRoute` (gets the ViewModel, collects effects) + stateless `XxxScreen(state, onIntent)`.
- Keep composables small: over ~40 lines → split into private composables in the same file.
- Reusable composables take `modifier: Modifier = Modifier` and apply it to their root.
- Colours, fonts and text styles come only from the theme (`AlifColors`, `AlifFonts`,
  `MaterialTheme.typography`). No `Color(0x…)` in features. Arabic text always uses `AlifFonts.Arabic`.
- All user-visible text, Noor's lines included, comes from string resources
  (`stringResource(Res.string.…)`): the app ships in 6 languages. No hard-coded text.
- Icons and images get a `contentDescription` (`null` only if purely decorative).
- Every `XxxScreen` gets a `@Preview` with a sample `State`.
- Shared UI lives in `core/ui/components` with an `Alif` prefix.

## 8. Kotlin safety
- No `!!`. Use `?.`, `?:`, an early `return`, or `requireNotNull(x) { "why" }`.
- Prefer `val`. State classes are immutable (`List`, not `MutableList`) and change through `copy`.
- `when` over a sealed type is exhaustive with no `else`, so a new case breaks the build.
- No magic numbers: pass mark, tries and timings come from `AppConfig`, the scorer JSON, or a named constant.
- No commented-out code. Every `TODO` says what is missing.

## 9. Coroutines and errors
- Start work in `viewModelScope`; never `GlobalScope` or `runBlocking` in app code.
- Inject `DispatcherProvider` instead of using `Dispatchers.X` directly.
- Expose read-only `StateFlow` / `Flow`; keep the mutable ones private. UI collects with
  `collectAsStateWithLifecycle()`.
- Data and ML code returns `AppResult`; the ViewModel turns a failure into `State` or an `Effect`.
  The UI never sees an exception.
- Never swallow `CancellationException`: rethrow it.

## 10. Naming and DI
- Suffixes: `XxxRoute`, `XxxScreen`, `XxxViewModel`, `XxxState` / `XxxIntent` / `XxxEffect`,
  `XxxUseCase`, `XxxRepository` / `XxxRepositoryImpl`.
- Intents are the user's action, verb first (`TapMic`, `SelectLanguage`); functions are verbs
  (`recordAttempt()`); booleans read `isX` / `hasX` / `canX`.
- One main class per file, named after it.
- Constructor injection only; register new classes in the feature's Koin module. No `KoinComponent`
  or `get()` inside classes.

## 11. Before saying "done"
- Small, focused changes. Don't refactor unrelated code or add a library without asking.
- Follow the existing patterns in the codebase before inventing new ones.
- New use cases and ViewModel logic get unit tests in `commonTest`, using fakes (no mocking library).
- Build and test (`./gradlew :composeApp:testDebugUnitTest :composeApp:assembleDebug`) and report the
  real result, failures included.
