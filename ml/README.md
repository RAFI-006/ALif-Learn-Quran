# ml/ — everything about the pronunciation model

| Folder | What goes here |
|---|---|
| `models/` | `alif_phoneme_int8.onnx` (and fp32 if you want). **Not in git** (299 MB). Upload to a Hugging Face model repo and set `AppConfig.MODEL_URL`. |
| `config/` | `alif_model_meta.json`, `alif_letter_scorer.json` — master copies. The app bundles copies in `composeApp/src/commonMain/composeResources/files/ml/`. |
| `notebooks/` | `ALIF_v2.ipynb` — Colab pipeline: load IqraEval model → ONNX → int8 → evaluate → scorer config. Re-run it to retune. |
| `reference/` | `alif_letter_scorer_reference.py` — the scoring logic the Kotlin `LetterScorer` mirrors. |
| `testdata/` | `letter_scorer.csv`, `comparison.csv`, sample `.wav` files (wav not in git) — fixtures for parity tests. |
| `poc/` | `alif-pronunciation-poc.html` — browser test page + hands-free recording session. Serve with `python3 -m http.server 8000`. |

Copy from Google Drive `MyDrive/alif/ml_outputs/`: the .onnx → `models/`, the two .json → `config/` **and**
`composeResources/files/ml/`, the .csv files → `testdata/`.

Versioning: bump `model_version` / `scorer` in the JSON and `AppConfig.MODEL_VERSION` / `SCORER_VERSION`
together whenever the model or scoring rules change. Progress rows store both versions.
