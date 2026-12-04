# ALIF — Status & next steps (updated 29 Nov 2026)

Handoff note from the planning chats. Read this first. **The section "Latest decisions (28–29 Nov 2026)" overrides anything older in this file, in the Product & Design Brief, or in the App build guide.**

## Latest decisions (28–29 Nov 2026) — these win over older docs

- **Framework:** Kotlin Multiplatform + Compose Multiplatform (`alif-kmp`). Older mentions of Flutter / React Native are out of date.
- **Backend:** **Firebase.** Development in project `alif-dev`; production in the developer's **existing Firebase project** (shared Auth with his other app: same Google account → same user). ALIF data lives in a **named Firestore database `alif`** in both. See **ALIF — Data schema & sync (Room + Firestore).md** and **ALIF — Firebase backend setup (for the coding agent).md**.
- **Offline-first:** Room is the source of truth; a sync job uploads/downloads. Onboarding, profile, progress and lessons work offline. The learner's **voice never leaves the phone**.
- **Teachers:** **Ustadha Noor** (`noor`) and **Ustaad Khurram** (`khurram`). Avatars are code-drawn (rigs `girl` → Noor, `boy` → Khurram; the `child` rig is not used at launch). Older "Ustadh Yusuf" = Khurram.
- **Teacher voice:** ElevenLabs, model `eleven_v4`, one designed voice per teacher. All spoken lines are **text in `responses/{lang}`** (127 English lines for Chapter 1, with audio tags like `[warmly]`). Each line is generated **once** by a Cloud Function, stored in Firebase Storage, then cached on the phone. The app never calls ElevenLabs and never holds the key. This replaces "pre-generated language packs" in the brief.
- **Arabic letter sounds:** for the MVP, the teacher voice says the letter names inside the lines (e.g. "Hmm, that sounded like Baa."). Human-recorded letter sounds remain a later improvement.
- **Model delivery:** the 299 MB ONNX model is downloaded once (Hugging Face), listed in `config/manifest` with version + sha256.
- **Age groups** follow the onboarding screen: Under 13, 13–17, 18–24, 25–39, 40–59, 60+, prefer not to say (stored as `ageGroup`, never a birth date).
- **Account deletion:** two options — "Delete my ALIF data" and "Delete my account" (the second also removes the shared Firebase login).
- **Training from users:** not in the MVP. Possible later as opt-in, adults-only voice donation; until then no audio is uploaded.

## Working style (user preference)

For any future tuning or model-side changes (notebook, scorer, ONNX, calibration), the user wants to **do it himself to learn**: guide step by step, explain the logic, let him write/edit. Small edit instructions over new files. App and backend code can be written normally.

## DECIDED (26 Nov 2026): MVP first

Launch an MVP quickly and tune later. Deferred until after launch: int8 accuracy/size tuning (93% verdict agreement, 299 MB accepted), other Iqra'Eval models, fine-tuning, stricter rules.

## Where things stand

- **Model work for the MVP is DONE (26 Nov 2026).** App files in `MyDrive/alif/ml_outputs/`: `alif_phoneme_int8.onnx`, `alif_model_meta.json`, `alif_letter_scorer.json` (scorer `alif-letter-1.1-family`).
- **Platforms (DECIDED 27 Nov 2026): Kotlin Multiplatform + Compose Multiplatform** (Android + iOS, shared UI). Boilerplate `alif-kmp` created 27 Nov (not compiled yet): feature-first + clean architecture, MVI on multiplatform ViewModel + StateFlow, type-safe Navigation Compose routes, Koin DI, Room KMP + DataStore (offline first), ScreenUtil-style responsive sizes (393×852), Ktor model download, ONNX Runtime on Android (iOS ONNX + recorder are TODO stubs), Kotlin port of scorer 1.1 with unit tests, `ml/` folder (models, config, notebooks, reference, testdata, POC), `docs/context/` with these docs, `CLAUDE.md` for coding agents.
- **Firebase dev backend LIVE (29 Nov 2026):** `alif-dev` on Blaze with a budget alert; Firestore database `alif`, Storage bucket, ElevenLabs key in Secret Manager (`ELEVENLABS_API_KEY`). Cloud Functions `getVoiceLines` (batch) and `getVoiceLine` deployed on **Node.js 24**, with Firestore and Storage rules. Seeded `responses/en` (127 lines, version 2), `config/app`, `config/manifest` (model URLs/sha256 still `REPLACE`). **All 127 English lines generated for both Noor and Khurram** in Storage `tts/{teacher}/en/`. App Check is off in dev (`.env.alif-dev`).
- **ElevenLabs (28 Nov 2026):** voices designed and tested; Noor `bfNUPYO1fFX2a75GvgPD`, Khurram `4fOB5g3e4B6o9wtPDNIi`; model `eleven_v4`; audio tags work. English Chapter 1 lines cost about $1 for both teachers, generated once.
- **Pronunciation engine:** IqraEval `Iqra_wav2vec2_base` (Apache-2.0) + Qari Space code (`Alayoob/ghabat-alhuroof`, Apache-2.0; needs `vendor/MSA_phonetiser`).
- **Conversion:** dynamic-length ONNX export; fp32 vs PyTorch identical; int8 verdict 93%, 299 MB, ~1 s per clip on Colab CPU.

## DECIDED (26 Nov 2026): MVP pronunciation scoring = sound families + 3 tries

- **Scorer alif-letter-1.1-family:** greedy CTC decode; heard letter = first consonant token (a leading hamza counts only if a vowel follows). Exact letter heard → 90 + 10·conf; same sound family → 80–89 (pass); other family → below 80 (fail, "sounded like X"); nothing heard → 0. Families: ا ع ح ه · خ غ ق ك · س ص ث ش ز ذ ظ ض ج · ت ط د ض ذ ظ · ل ن ر · ب م ف و · ي ج.
- **App rule:** after **3 tries** on one letter, Noor lets the learner continue ("we'll practise it again later"). In the config as `max_tries_before_continue: 3`.
- **App rule:** a "nothing heard" result (score 0, no letter heard) does not count as a try; ask them to speak again.
- This relaxes the user's earlier strict pairs (ح/ه, ق/ك, ز/ج) for the MVP because the model can't reliably separate them yet; the user accepted this. The user's original accent rules (ص/ث → س, ذ/ظ/ض → ز pass) are covered by the families.

## Final MVP test (26 Nov 2026): 196 clips, 28 letters, 2 speakers (rafi, mehnaz)

- **Correct clips passing: 150/196 (77%)**; 79 of those with the exact letter heard. With 3 tries, **54 of 56** letter-per-speaker combinations passed at least once.
- Weakest letters: ت ث ج د (3/7), ر ط غ و (4/7). 7 clips heard only a vowel (onset lost or very quiet start).
- Earlier strict scorer (1.0) for comparison: 35% correct passing, 1.5% wrong passing.
- Model behaviour: Quran-recitation model often mishears isolated letter names (ش→s, ن→l, ج→d/z, د→b/l/n); ح often heard as h and ع as hamza for both speakers.

## Files

- `alif-pronunciation-poc.html`: test page with hands-free **Recording session** and **Download everything (.zip)**. Mic permission persists if served via `python3 -m http.server 8000` (localhost).
- `ALIF_v2.ipynb`: Colab notebook, 4 cells: (1) mount Drive; (2) private Python 3.11 venv via uv at `/content/py311`; (3) `%%writefile /content/alif_pipeline.py` (pipeline + export patches + scorer 1.0 block + scorer 1.1 family block at the end); (4) run with `/content/py311/bin/python`.
- `alif_letter_scorer_reference.py`: standalone reference of scorer 1.1 for porting into the app.
- Backend: `firebase/functions/src/index.ts`, `tools/seed_content.mjs`, `tools/warm_voice_lines.mjs`, `content/responses_en.json`.

## MVP next steps

1. Upload the three model files to a Hugging Face model repo; put URLs + sha256 in `config/manifest`.
2. ~~Firebase dev backend~~ done 29 Nov. Next: app side — cleanup, Room profile (move onboarding/settings out of DataStore), Google sign-in, SyncManager, VoiceLineRepository (replace hardcoded Noor lines).
3. Build the Chapter 1 MVP: download model on first use → record (16 kHz mono, gentle trim) → ONNX Runtime → scorer 1.1 → teacher reacts (voice lines + avatar) → 3-tries rule → save to Room → sync to Firestore. Simple tracing check for handwriting.
4. Beta-test; after launch improve pronunciation (better model or fine-tuning, stricter rules, smaller int8). The user will do the model-side work himself with guidance.
5. Before launch: move to the production Firebase project (see the backend setup doc), Apple sign-in under the same Apple developer team as the other app, privacy policy mentions the shared account.