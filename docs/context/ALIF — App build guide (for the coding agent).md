# ALIF — App build guide (for the coding agent)

Read this together with **ALIF — Product & Design Brief.md** (product, screens, style guide) and **ALIF — Status & next steps.md** (decisions and history). Stitch screen exports (.md) describe the UI. This guide covers what is specific to building the **MVP**.

## MVP scope

- **Chapter 1 only:** the 28 Arabic letters. Each letter: Listen → Say → Write → Result.
- **Onboarding** (sign in, welcome, language, gender, age), **Home**, **Chapter 1 grid**, **Lesson (say it + writing sheet)**, **Profile** — per the brief and Stitch screens.
- **Fully offline learning.** Progress saved on the phone first; syncing to a backend (Supabase or Firebase) can come later. **Never upload audio.**
- Framework: not final. Suggested **Flutter** (the developer builds Flutter apps daily). iOS + Android from one codebase.

## Pronunciation: files

From the model work (Colab notebook `ALIF_v2.ipynb`, outputs in `MyDrive/alif/ml_outputs/`):

| File | What it is |
|---|---|
| `alif_phoneme_int8.onnx` | The model (~299 MB). Runs with **ONNX Runtime Mobile** on iOS and Android. |
| `alif_model_meta.json` | `vocab` (71 sound tokens), `blank` index, `sample_rate` 16000, `input_mode` "dynamic", input/output notes. |
| `alif_letter_scorer.json` | Scoring config: `families`, `token_to_letter`, `first_sound_tokens`, `vowels`, `names`, `pass` (80), `max_tries_before_continue` (3), `rules`. |
| `alif_letter_scorer_reference.py` | Reference implementation of the scorer. **The app must give the same results.** |
| `letter_scorer.csv` | 196 real test clips with expected score/verdict/heard — use as test fixtures. |

**Model delivery:** don't bundle the 299 MB model in the app. Download it once on first use of the Say step (progress bar, retry, resume, checksum), store it in app storage, then everything runs offline. Host: a Hugging Face model repo (direct file URL) or Firebase Storage.

## Pronunciation: pipeline in the app

1. **Record** mono audio, then resample to **16 kHz float32**. Stop automatically about 0.7 s after the learner goes quiet (max about 4 s).
2. **Trim gently:** cut leading/trailing silence only below about **2% of peak**, keep **0.35 s** padding. (A harsher trim cut off quiet sounds like final ف and initial ح.)
3. **Normalise:** remove DC (subtract mean), peak-normalise to **0.9**.
4. **Run the model:** input name **`wav`**, shape `[samples]` float32 (any length). Output **`probs`**, shape `[1, frames, vocab]` (softmax). About 0.8–1 s per clip on a laptop CPU, so show a short "listening…" animation.
5. **Score** with the letter scorer (below).
6. **React:** Noor's response, score, step result.

## Pronunciation: scoring rules (alif-letter-1.1-family)

1. **Greedy CTC decode:** argmax per frame → merge repeats → drop blank and special tokens → list of heard sound tokens.
2. **Heard letter** = the first consonant token (skip vowels `a aa i ii u uu`; a leading hamza `<` only counts if a vowel follows it; doubled tokens like `bb` count as `b`). Map it with `token_to_letter`.
3. **Score:**
   - heard letter == target → **90 + 10 × conf(target)** (pass)
   - heard letter in the **same sound family** as the target → **80 + 9 × share** (pass, "close — modest accent")
   - other family → **79 × share** (fail; tell the learner which letter it sounded like)
   - nothing heard → **0**
   - `conf(g)` = max over frames of the summed probability of g's `first_sound_tokens`; `share = conf(target) / (conf(target) + conf(heard))`.
4. **Pass mark = 80.**

**Sound families** (each letter accepts its family): ا ع ح ه · خ غ ق ك · س ص ث ش ز ذ ظ ض ج · ت ط د ض ذ ظ · ل ن ر · ب م ف و · ي ج

## Learner experience rules

- **3 tries per letter:** after 3 failed tries on the Say step, Noor lets the learner continue ("We'll practise this one again later"). Mark the letter for review.
- **"Nothing heard" doesn't count as a try.** Noor asks: "I couldn't hear you clearly — say it once more."
- **Feedback:** exact → warm praise. Family match (80s) → praise plus a gentle tip for the exact sound. Fail → "That sounded like ك — try the deeper ق from the throat."
- **Mastery (from the brief):** pronunciation 50% + handwriting 50%; a letter unlocks the next at 80% overall (recommended minimum 70% in each skill; still an open decision).
- **Handwriting for the MVP:** a simple tracing check (the stroke covers the guide, starts near the start dot, goes the right direction) is enough.

## Progress data (store locally; sync later)

user · letter · step (Listen / Say / Write / Result) · pronunciation score · handwriting score · heard sounds (as text) · sounded_like · attempts · time spent · model version (`alif-phoneme-1.1.0`) · scorer version (`alif-letter-1.1-family`). **Never audio.**

## Known limits (accepted for the MVP)

- The model was trained on Quran recitation; it sometimes mishears isolated letter names (ش→س, ن→ل, ج→د/ز). Sound families + 3 tries keep learners moving. In tests, 77% of correct tries passed, and 54 of 56 letter/speaker combinations passed within 3 tries.
- Weakest letters: ت ث ج د, then ر ط غ و.
- ح/ه and ق/ك are not strictly separated in the MVP.
- Model size 299 MB. A smaller, more accurate version comes after launch.

## Suggested build order

1. **Spike first (riskiest part):** a bare screen that records → runs the ONNX model on a real Android phone and a real iPhone → prints the scorer result. Check a few clips against `letter_scorer.csv`.
2. Model download manager (first use, progress, retry).
3. Lesson screen: Listen / Say / Write / Result with the scorer and Noor's reactions.
4. Chapter grid, progress and unlocking, Home, Profile, onboarding.
5. Polish, beta test.

## Working style

The developer wants to **learn the AI/model side himself**: for any future model tuning (notebook, scorer, ONNX), explain and guide step by step instead of handing over finished code. App code can be written normally.
