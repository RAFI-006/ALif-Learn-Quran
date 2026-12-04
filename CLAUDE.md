# Instructions for coding agents (Claude in Antigravity, etc.)

Read first: `README.md`, `docs/ARCHITECTURE.md`, then `docs/context/` (Status & next steps, Product &
Design Brief, App build guide) and `docs/stitch/` (UI designs).

Rules:
- Follow the architecture in `docs/ARCHITECTURE.md` (feature first, clean layers, MVI ViewModels,
  type-safe routes, Koin modules, ScreenUtil sizes, offline first, never store audio except the beta voice collection in
  `docs/context/ALIF — Beta voice collection.md`).
- Follow the coding rules in `.claude/rules/coding-rules.md` for all app code (Claude Code loads that
  file automatically in every session).
- Match the "Midnight lapis" style guide and the Stitch screens.
- The pronunciation rules live in `ml/config/alif_letter_scorer.json` + `LetterScorer.kt`. Keep the Kotlin
  scorer identical to `ml/reference/alif_letter_scorer_reference.py`.
- **Model-side work (notebook, scorer rules, ONNX export, calibration) is done by the developer himself
  to learn: explain and guide step by step; don't rewrite it for him.** App code can be written normally.
- Git: never add `Co-Authored-By` (or any Claude/AI attribution) lines to commit messages or PRs.
- Build order: (1) Android spike — record → ONNX → score on a real phone, check against
  `ml/testdata/letter_scorer.csv`; (2) model download manager; (3) lesson screen; (4) other screens; (5) iOS.
- Don't add Co-Authored-By lines to commit messages.