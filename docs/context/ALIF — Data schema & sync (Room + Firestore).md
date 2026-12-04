# ALIF — Data schema & sync (Room + Firestore)

Spec for the coding agent. Read this before writing any database, repository, sync or Firebase code.
Status: agreed 29 Nov 2026. Fields marked **(future)** are part of the schema now (nullable or defaulted) but not used by the MVP yet. Add them to the models anyway, so later features need no migration.

---

## 1. Architecture rules

1. **Offline-first.** Room (KMP) on the phone is the **source of truth**. The UI only reads and writes Room, never Firestore directly.
2. **Firestore is the sync target.** A sync job copies local changes up and remote changes down. Do **not** also rely on Firestore's own offline cache: one sync path only (disable Firestore persistence or ignore it).
3. **Online-only parts:**
   - First sign-in on a phone.
   - The model download (once, from Hugging Face).
   - Teacher voice lines that are not cached on the phone yet (see section 6).
   Everything else (onboarding, profile, lessons, scoring, progress) works with no internet.
4. **Same schema everywhere.** Room tables mirror Firestore collections. Field names are identical camelCase in Room, Firestore and Kotlin models.
5. **Firebase projects:**
   - `alif-dev`: testing only, test users only. Nothing is migrated from it.
   - Production: the **existing Firebase project of the developer's other app**. Auth users are shared (same Google account → same UID, no new Auth entry).
   - In **both** projects, ALIF data lives in a **named Firestore database `alif`**. Never write to the `(default)` database: it belongs to the other app.
6. **Never stored anywhere off the phone:** the learner's voice recordings, handwriting stroke images, date of birth (store `ageGroup` only).
   **Exception, beta only:** in `alif-dev`, Say-step recordings are uploaded to Storage `recordings/{uid}/` for training when `config/app.featureFlags.uploadVoiceRecordings = true`. Production never uploads audio. See **ALIF — Beta voice collection.md**.

---

## 2. Shared conventions

| Rule | Detail |
|---|---|
| IDs | Created on the phone as UUID v4 strings (attempts, sessions, feedback). The same ID is used in Firestore, so retries never duplicate. |
| User key | Firebase Auth `uid`. |
| Letter key | `letterId` from the table in section 9 (ASCII, e.g. `baa`). Same IDs as the voice-line keys (`tip_baa`, `like_baa`). |
| Timestamps | Room: `Long` epoch milliseconds (UTC). Firestore: `Timestamp`. Convert in the mapper. Client-made times use the phone clock; `syncedAt` uses server time. |
| Enums | Stored as lowercase strings (e.g. `"pass"`), never ordinals. Unknown values from newer app versions must not crash: map to `unknown`. |
| `schemaVersion` | Int on every synced document. Starts at `1`. Bump when a document's meaning changes. |
| Soft delete | `deleted: Boolean` + `updatedAt`. Rows are hard-deleted only by account/data deletion (section 8). |

### Sync columns (Room only, on every synced table)

| Column | Type | Meaning |
|---|---|---|
| `syncState` | String: `pending` / `synced` / `failed` | `pending` after any local change. |
| `updatedAt` | Long | Last local change. Used for "newest wins". |
| `syncedAt` | Long? | When the server last accepted this row. |
| `syncError` | String? | Last error message, for debugging. |
| `syncAttempts` | Int | Retry count; back off after failures. |

These are **not** written to Firestore (Firestore gets `updatedAt` and its own `syncedAt` server timestamp).

---

## 3. Firestore collections (database `alif`)

Overview:

| # | Path | Owner | Sync direction | MVP |
|---|---|---|---|---|
| 1 | `users/{uid}` | user | two-way | yes |
| 2 | `users/{uid}/attempts/{attemptId}` | user | up only | yes |
| 3 | `users/{uid}/progress/{letterId}` | user | two-way (merge) | yes |
| 4 | `users/{uid}/sessions/{sessionId}` | user | up only | **(future)** |
| 5 | `users/{uid}/devices/{installationId}` | user | up only | **(future)** |
| 6 | `responses/{lang}` | admin | down only | yes |
| 7 | `voiceLines/{teacherId}_{lang}_{key}` | Cloud Function | none (console only) | yes |
| 8 | `config/app`, `config/manifest` | admin | down only | yes |
| 9 | `feedback/{feedbackId}` | user (create only) | up only | **(future)** |

### 3.1 `users/{uid}` — profile

| Field | Type | Notes |
|---|---|---|
| `uid` | string | Auth UID. |
| `displayName` | string? | From Google/Apple. |
| `email` | string? | Optional copy for support. Apple may give a relay address. |
| `photoUrl` | string? | |
| `authProviders` | string[] | `google`, `apple`. |
| `appLanguage` | string | UI language: `ar`, `en`, `hi`, `id`, `bn`, `ml`. |
| `teacherLanguage` | string | Language of the teacher's spoken lines. MVP: `en`. |
| `gender` | string | `male` / `female` / `prefer_not_to_say`. |
| `ageGroup` | string | Matches the onboarding age screen: `under_13`, `13_17`, `18_24`, `25_39`, `40_59`, `60_plus`, `prefer_not_to_say`. Never a birth date. |
| `isMinor` | bool | `true` for `under_13` and `13_17`. Treat `prefer_not_to_say` as minor for adult-only options (e.g. voice donation). |
| `teacherId` | string | `noor` or `khurram`. |
| `onboardingCompleted` | bool | |
| `onboardingStep` | string? | Last finished step (`language`, `gender`, `age`) for resuming. |
| `onboardingCompletedAt` | timestamp? | |
| `currentChapterId` | string | `ch1_alphabet` for the MVP. |
| `currentLetterId` | string? | Where "Continue" resumes. |
| `totalPracticeMs` | number | Running total. |
| `lettersMastered` | number | Cached count for Home/Profile. |
| `streakCurrent` | number | Daily streak (shown on Home and Profile). |
| `streakLongest` | number | |
| `lastActiveDate` | string? | `YYYY-MM-DD` in the user's time zone, for streaks. |
| `dailyGoalMinutes` | number? | **(future)** |
| `timeZone` | string | IANA, e.g. `Asia/Kolkata`. |
| `reminderEnabled` | bool | Profile → Daily reminder toggle (local notification in the MVP). |
| `reminderTime` | string? | `HH:mm` local, e.g. `20:00`. |
| `appearance` | string | `light` / `dark` / `system`. Default `system`. |
| `textSize` | string | `small` / `default` / `large`. |
| `voiceSpeed` | string | `slow` / `normal`. Applied as audio **playback rate** on the phone (e.g. 0.8×); the MP3s are always generated at normal speed. |
| `soundEffects` | bool | Default `true`. |
| `notificationsOptIn` | bool | **(future)** |
| `analyticsOptIn` | bool | Default per local law; ask in onboarding if required. |
| `marketingOptIn` | bool | **(future)** Default `false`. |
| `voiceDonationOptIn` | bool | **(future)** Default `false`. Adults only. |
| `voiceDonationOptInAt` | timestamp? | **(future)** |
| `privacyPolicyVersion` | string? | Version the user accepted. |
| `termsVersion` | string? | |
| `subscriptionPlan` | string? | **(future)** `free` / `premium`. |
| `subscriptionStatus` | string? | **(future)** `active` / `expired` / `grace` / `cancelled`. |
| `subscriptionExpiresAt` | timestamp? | **(future)** Written by a server function from store receipts, never by the app. |
| `referralCode` | string? | **(future)** |
| `firstSeenApp` | string | `alif` or the other app's id. Useful because Auth is shared. |
| `createdAt` | timestamp | |
| `updatedAt` | timestamp | |
| `lastLoginAt` | timestamp | |
| `appVersion` | string | Last app version used. |
| `platform` | string | `android` / `ios`. |
| `schemaVersion` | number | `1` |

### 3.2 `users/{uid}/attempts/{attemptId}` — every try (append-only)

| Field | Type | Notes |
|---|---|---|
| `attemptId` | string | UUID from the phone. |
| `sessionId` | string? | **(future)** links to `sessions`. |
| `chapterId` | string | `ch1_alphabet`. |
| `letterId` | string | e.g. `baa`. |
| `letterChar` | string | e.g. `ب` (readability in the console). |
| `lessonItemId` | string? | **(future)** for Chapter 2 items (letter + vowel). |
| `step` | string | `listen` / `say` / `write` / `result`. |
| `mode` | string | `name` / `sound` (scorer mode). |
| `attemptNo` | number | Try number for this letter + step in this visit (1, 2, 3). |
| `countsAsTry` | bool | `false` for "nothing heard". |
| `result` | string | `pass` / `close` / `fail` / `nothing_heard` / `skipped` / `continued_after_max_tries`. |
| `pronunciationScore` | number? | 0–100. Say step only. |
| `heardLetterId` | string? | What the scorer heard. |
| `heardTokens` | string? | Decoded sound tokens as text (e.g. `b aa`). Never audio. |
| `confidence` | number? | 0–1, scorer's `conf(target)`. |
| `soundedLikeLetterId` | string? | For fail feedback. |
| `recordingMs` | number? | Length of the recording (audio itself is discarded). |
| `inferenceMs` | number? | Model run time on the device (performance tracking). |
| `handwritingScore` | number? | 0–100. Write step only. |
| `strokeCount` | number? | Write step. |
| `tracingCoverage` | number? | 0–1. Write step. |
| `startPointOk` | bool? | Write step. |
| `directionOk` | bool? | Write step. |
| `timeSpentMs` | number | Time on this step. |
| `teacherId` | string | Teacher at the time. |
| `responseKeys` | string[] | Voice lines played, in order, e.g. `["like_taa","tip_baa","fail_try_1"]`. |
| `misheardFlag` | bool | **(future)** user tapped "Noor misheard me". Default `false`. |
| `misheardAt` | timestamp? | **(future)** |
| `modelVersion` | string | e.g. `alif-phoneme-1.1.0`. |
| `scorerVersion` | string | e.g. `alif-letter-1.1-family`. |
| `appVersion` | string | |
| `platform` | string | |
| `deviceModel` | string? | e.g. `Pixel 7`. Helps find mic/device problems. |
| `osVersion` | string? | |
| `createdAt` | timestamp | Phone time of the try. |
| `syncedAt` | timestamp | Server time (set on upload). |
| `schemaVersion` | number | `1` |

Attempts are never edited after creation, except `misheardFlag`/`misheardAt` **(future)**.

### 3.3 `users/{uid}/progress/{letterId}` — current state per letter

| Field | Type | Notes |
|---|---|---|
| `letterId` | string | Doc ID too. |
| `chapterId` | string | |
| `status` | string | `locked` / `unlocked` / `in_progress` / `mastered`. |
| `unlockedAt` | timestamp? | |
| `startedAt` | timestamp? | |
| `masteredAt` | timestamp? | |
| `bestPronunciationScore` | number | 0 if none. |
| `bestHandwritingScore` | number | |
| `lastPronunciationScore` | number? | |
| `lastHandwritingScore` | number? | |
| `overallScore` | number | `pronunciation × 0.5 + handwriting × 0.5` (weights from `config/app`). |
| `attemptsCount` | number | Tries that counted. |
| `passCount` | number | |
| `failCount` | number | |
| `needsReview` | bool | Set when the learner continued after max tries. |
| `reviewDueAt` | timestamp? | **(future)** spaced repetition. |
| `reviewCount` | number | **(future)** |
| `timeSpentMs` | number | |
| `lastPracticedAt` | timestamp? | |
| `updatedAt` | timestamp | |
| `schemaVersion` | number | `1` |

Progress is a **summary**. It can always be rebuilt from attempts.

### 3.4 `users/{uid}/sessions/{sessionId}` **(future)**

`sessionId`, `chapterId`, `letterIds` (string[]), `startedAt`, `endedAt`, `durationMs`, `attemptsCount`, `lettersMastered`, `appVersion`, `platform`, `schemaVersion`. For streaks, daily goals and "time practised" stats.

### 3.5 `users/{uid}/devices/{installationId}` **(future)**

`installationId`, `platform`, `deviceModel`, `osVersion`, `appVersion`, `fcmToken`, `locale`, `timeZone`, `modelDownloaded` (bool), `modelVersion`, `lastSeenAt`, `createdAt`. For push reminders and "which devices have the model".

### 3.6 `responses/{lang}` — teacher lines (read-only for apps)

```json
{
  "version": 2,
  "lang": "en",
  "updatedAt": "<timestamp>",
  "lines": {
    "pass_1": "[warmly] Beautiful, that's exactly right.",
    "tip_baa": "[calmly] Press your lips together, then release them with a soft pop."
  }
}
```
- Keys are defined in `responses_en.json` (127 lines for Chapter 1). Groups: `pass_*`, `close_*`, `nothing_*`, `fail_try_*`, `move_on_*`, `intro_{letterId}`, `say_{letterId}`, `like_{letterId}`, `tip_{letterId}`.
- `[warmly]` etc. are ElevenLabs audio tags. **Strip `[...]` before showing text on screen.**
- The same keys are used for every teacher. The voice comes from `teacherId`.

**Which lines play after scoring:**

| Result | Playlist (pick a random variant where a group has several) |
|---|---|
| `pass` | `pass_*` |
| `close` | `close_*` → `tip_{target}` |
| `fail` (try 1–2) | `like_{heard}` → `tip_{target}` → `fail_try_*` |
| `fail` (3rd try) | `like_{heard}` → `move_on_*` |
| `nothing_heard` | `nothing_*` (does not count as a try) |

### 3.7 `voiceLines/{teacherId}_{lang}_{key}` — generated audio records

Written **only** by the `getVoiceLine` Cloud Function. Apps don't read it.
Fields: `teacherId`, `lang`, `key`, `text`, `voiceId`, `model`, `hash`, `storagePath`, `bytes`, `createdAt`.

### 3.8 `config/app`

| Field | Value (MVP) |
|---|---|
| `unlockThreshold` | `80` |
| `minSkillScore` | `70` (open decision) |
| `pronunciationWeight` | `0.5` |
| `handwritingWeight` | `0.5` |
| `maxTriesBeforeContinue` | `3` |
| `nothingHeardCountsAsTry` | `false` |
| `passMark` | `80` |
| `recordingMaxMs` | e.g. `3000` |
| `minSupportedAppVersion` | force-update gate |
| `maintenanceMode` | `false` |
| `maintenanceMessage` | string? |
| `featureFlags` | map, e.g. `{ "misheardButton": false, "voiceDonation": false, "streaks": false }` |
| `updatedAt` | timestamp |

### 3.9 `config/manifest` — latest downloadable content

```json
{
  "manifestVersion": 1,
  "model":   { "version": "alif-phoneme-1.1.0", "url": "https://huggingface.co/.../alif_phoneme_int8.onnx", "sha256": "…", "sizeBytes": 313000000, "minAppVersion": "1.0.0" },
  "modelMeta": { "version": "1.1.0", "url": ".../alif_model_meta.json", "sha256": "…" },
  "scorer":  { "version": "alif-letter-1.1-family", "url": ".../alif_letter_scorer.json", "sha256": "…" },
  "avatars": {
    "noor":    { "rigVersion": 1, "rigUrl": null, "behaviorsVersion": 1, "behaviorsUrl": null },
    "khurram": { "rigVersion": 1, "rigUrl": null, "behaviorsVersion": 1, "behaviorsUrl": null }
  },
  "responses": { "en": 2 },
  "updatedAt": "<timestamp>"
}
```
- `null` URL = use the copy bundled in the app.
- The app downloads only items whose version is newer than its local copy, verifies `sha256`, then swaps atomically.
- Model, scorer and response versions must be released together when scoring rules change.

### 3.10 `feedback/{feedbackId}` **(future)**

`feedbackId`, `uid`, `category` (`bug` / `idea` / `pronunciation` / `other`), `message`, `letterId?`, `appVersion`, `platform`, `deviceModel`, `createdAt`, `status` (`new` / `read` / `done`, admin only). Create-only for users. For the Profile → "Help and feedback" screen.

---

## 4. Room tables (on the phone)

| Room table | Mirrors | Primary key | Extra local columns |
|---|---|---|---|
| `profile` | `users/{uid}` | `uid` | sync columns |
| `attempts` | `users/{uid}/attempts` | `attemptId` | sync columns |
| `progress` | `users/{uid}/progress` | `uid + letterId` | sync columns |
| `sessions` **(future)** | `users/{uid}/sessions` | `sessionId` | sync columns |
| `response_lines` | `responses/{lang}` | `lang + key` | `version` |
| `app_config` | `config/app` | single row (`id = 1`) | `fetchedAt` |
| `content_manifest` | `config/manifest` | single row | `fetchedAt`, local versions of each item |
| `voice_cache` | none (local index) | `teacherId + lang + key` | see below |
| `pending_feedback` **(future)** | `feedback` | `feedbackId` | sync columns |

`voice_cache` columns: `teacherId`, `lang`, `key`, `text` (exact text the file was made from), `hash`, `filePath`, `bytes`, `downloadedAt`, `lastPlayedAt`.

Lists (`authProviders`, `responseKeys`, `letterIds`) are stored in Room as JSON strings via a TypeConverter.

---

## 5. Sync rules

**When:** app start, after each lesson step result, when connectivity returns, and periodically in the background (WorkManager on Android with a network constraint; BGTaskScheduler / foreground resume on iOS).

**Upload (local → Firestore):** every row with `syncState = pending`, oldest first, in batches (max 500 writes per batch). Use `set(…, merge = true)` with the phone-made ID. On success: `syncState = synced`, `syncedAt = now`. On failure: `failed`, `syncAttempts++`, exponential back-off.

**Download (Firestore → local):**
- After sign-in on a phone with no local data: download `users/{uid}`, all `progress`, then `config/*` and `responses/{lang}`. Attempts are **not** needed to start; download them in the background only if a screen needs history.
- On each sync: refresh `config/app`, `config/manifest`, `responses/{lang}` if their `version` / `updatedAt` changed.

**Conflict rules (same user on two phones):**

| Data | Rule |
|---|---|
| `profile` | Field-level "newest `updatedAt` wins". |
| `attempts` | No conflicts: append-only with unique IDs. |
| `progress` | **Merge, never overwrite:** `best*` = max; `status` = the more advanced (`mastered` > `in_progress` > `unlocked` > `locked`); counts and `timeSpentMs` = max; dates = earliest for `unlockedAt`/`startedAt`/`masteredAt`, latest for `lastPracticedAt`; `needsReview` = local OR remote, cleared only when mastered after the flag. If in doubt, rebuild progress from attempts. |
| `config`, `responses`, `manifest` | Server always wins. |

**Signing out:** finish a final upload if online, then clear user tables (`profile`, `attempts`, `progress`, `sessions`). Keep content caches (model, `voice_cache`, `response_lines`, `config`).

---

## 6. Teacher voice lines (the only "online" interaction)

Three levels, the first that has the line wins:

1. **Phone:** `voice_cache` row with the same `teacherId + lang + key`, the same `text` as the current `response_lines` row, and the file exists → play offline.
2. **Firebase:** call the callable function `getVoiceLine({ teacherId, lang, key })`. It returns `{ key, text, hash, storagePath }`. If the MP3 already exists in Storage, ElevenLabs is **not** called.
3. **ElevenLabs:** only the function calls it, only when Storage doesn't have that exact voice + model + text. It saves the MP3 to Storage, so every later user gets it from level 2.

Then the app downloads `storagePath` with the Storage SDK, saves it under app files as `{hash}.mp3`, upserts `voice_cache`, and plays it.

- **Prefetch:** after sign-in (and when `responses` version changes) call the **batch** function `getVoiceLines({ teacherId, lang, keys })` once with every key not yet in `voice_cache`. It returns `{ lines: [{ key, text, hash, storagePath }], missing, failed, generatedCount }`. Download each `storagePath` in the background (about 127 small MP3s) and retry `failed` keys on the next sync. Use the single `getVoiceLine` only when a line is missing during a lesson.
- **No internet and not cached:** show the line's text (tags stripped) in the teacher's speech area; the avatar still plays `teacherSpeaking` briefly.
- **Avatar events:** `onEvent("teacherSpeaking")` when a clip starts, `onEvent("teacherDone")` when the playlist ends.
- The app never calls ElevenLabs and never contains the API key.

**Teachers:**

| `teacherId` | Name | ElevenLabs voice ID |
|---|---|---|
| `noor` | Ustadha Noor | `bfNUPYO1fFX2a75GvgPD` |
| `khurram` | Ustaad Khurram | `4fOB5g3e4B6o9wtPDNIi` |

Model: `eleven_v4` (supports audio tags). Voice IDs and model live **only in the Cloud Function**; the app only sends `teacherId`.

**Teacher → avatar rig** (avatar guide uses `girl` / `boy` / `child` rigs): `noor` → `girl.json`, `khurram` → `boy.json` (the rig was drafted as "Ustadh Yusuf"; the teacher is now **Ustaad Khurram**). The `child` rig (Amal) has no voice and is not offered at launch. Keep this mapping in one place (`Teachers.kt`).

---

## 7. Storage layout

| Path | Content | Access |
|---|---|---|
| `tts/{teacherId}/{lang}/{hash}.mp3` | Generated teacher lines | Read: signed-in users. Write: function only. |
| `tts/{teacherId}/{lang}/{hash}.env.json` | **(future)** mouth envelope for lip sync | Same |
| `avatars/{teacherId}/…` | **(future)** remote rig/behaviour files | Read: signed-in users |

The pronunciation model is hosted on Hugging Face, not Firebase Storage.

---

## 8. Account and data deletion

Two separate actions in Profile (required by both stores):

1. **Delete my ALIF data:** deletes `users/{uid}` and all its subcollections in the `alif` database, the Storage folder `recordings/{uid}/` (beta voice collection), plus local user tables and the local `recordings/{uid}/` folder. The Auth account stays, because the user's other app uses it.
2. **Delete my account:** everything in (1), then deletes the Firebase Auth user. Show a clear warning that this also removes their account in the developer's other app.

Implement both as Cloud Functions (deleting subcollections from the client is slow and partial). Re-authenticate before (2).

---

## 9. Letter IDs (Chapter 1, `ch1_alphabet`)

| # | `letterId` | Char | Spoken name | # | `letterId` | Char | Spoken name |
|---|---|---|---|---|---|---|---|
| 1 | `alif` | ا | Alif | 15 | `daad` | ض | Daad |
| 2 | `baa` | ب | Baa | 16 | `ttaa` | ط | the heavy Taa |
| 3 | `taa` | ت | Taa | 17 | `zhaa` | ظ | the heavy Dhaa |
| 4 | `thaa` | ث | Thaa | 18 | `ayn` | ع | Ayn |
| 5 | `jeem` | ج | Jeem | 19 | `ghayn` | غ | Ghayn |
| 6 | `hhaa` | ح | the deep Haa | 20 | `faa` | ف | Faa |
| 7 | `khaa` | خ | Khaa | 21 | `qaaf` | ق | Qaaf |
| 8 | `daal` | د | Daal | 22 | `kaaf` | ك | Kaaf |
| 9 | `dhaal` | ذ | Dhaal | 23 | `laam` | ل | Laam |
| 10 | `raa` | ر | Raa | 24 | `meem` | م | Meem |
| 11 | `zaay` | ز | Zaay | 25 | `noon` | ن | Noon |
| 12 | `seen` | س | Seen | 26 | `haa` | ه | the soft Haa |
| 13 | `sheen` | ش | Sheen | 27 | `waaw` | و | Waaw |
| 14 | `saad` | ص | Saad | 28 | `yaa` | ي | Yaa |

If the scorer JSON uses other keys (e.g. the Arabic character), map them to these IDs in one place (`LetterIds.kt`).

---

## 10. Firestore security rules (database `alif`)

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function signedIn() { return request.auth != null; }
    function isOwner(uid) { return signedIn() && request.auth.uid == uid; }

    match /users/{uid} {
      // subscription fields are written by the server only (future)
      allow read: if isOwner(uid);
      allow create: if isOwner(uid)
        && !request.resource.data.keys()
             .hasAny(['subscriptionPlan','subscriptionStatus','subscriptionExpiresAt']);
      allow update: if isOwner(uid)
        && !request.resource.data.diff(resource.data).affectedKeys()
             .hasAny(['subscriptionPlan','subscriptionStatus','subscriptionExpiresAt']);
      allow delete: if false;   // deletion goes through a Cloud Function (section 8)

      match /attempts/{attemptId} {
        allow read, create: if isOwner(uid);
        allow update: if isOwner(uid)
          && request.resource.data.diff(resource.data).affectedKeys()
               .hasOnly(['misheardFlag','misheardAt','syncedAt']);
        allow delete: if false;
      }
      match /progress/{letterId} { allow read, write: if isOwner(uid); }
      match /sessions/{sessionId} { allow read, create: if isOwner(uid); }
      match /devices/{installationId} { allow read, write: if isOwner(uid); }
    }

    match /responses/{lang}   { allow read: if signedIn(); allow write: if false; }
    match /config/{name}      { allow read: if signedIn(); allow write: if false; }
    match /voiceLines/{id}    { allow read: if signedIn(); allow write: if false; }
    match /feedback/{id}      { allow create: if signedIn() && request.resource.data.uid == request.auth.uid;
                                allow read, update, delete: if false; }
  }
}
```
Storage rules:
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /tts/{all=**}     { allow read: if request.auth != null; allow write: if false; }
    match /avatars/{all=**} { allow read: if request.auth != null; allow write: if false; }

    // Beta voice collection: only the alif-dev bucket accepts uploads.
    match /recordings/{uid}/{file} {
      allow create, update: if bucket == 'alif-dev.firebasestorage.app'
        && request.auth != null && request.auth.uid == uid
        && request.resource.contentType == 'audio/wav'
        && request.resource.size < 400 * 1024;
      allow read, delete: if false;
    }
  }
}
```

**Indexes:** `attempts` ordered by `createdAt` (single-field, automatic). Add composite indexes only when a query needs them.

---

## 11. Build checklist for the agent

1. Kotlin data models for every document above (shared `commonMain`), with Room entities + DAOs and Firestore mappers.
2. Repository layer: UI → repository → Room. Repository marks rows `pending`.
3. `SyncManager` (upload, download, merge rules, back-off), triggered as in section 5.
4. `ConfigRepository` + `ManifestRepository` (download, version compare, sha256 check, atomic swap).
5. `VoiceLineRepository` implementing section 6: batch prefetch via `getVoiceLines`, single `getVoiceLine` on a miss, and the text fallback.
6. Deletion flows (section 8) calling Cloud Functions.
7. Unit tests: progress merge rules, playlist selection per result, voice cache hit/miss/stale-text, attempt upload idempotency.
