# ALIF — Beta voice collection

Status: decided 2 Dec 2026. **The app flow stays exactly as it is.** The only addition: each recording the
learner makes in the Say step is also saved as a **.wav file and uploaded to Firebase Storage**, so the
developer can use it to train the letter model.

This applies to the **`alif-dev` (beta) build only**. Production never uploads audio.

---

## 1. What is saved

- The **same audio buffer** the Say step records and scores (raw 16 kHz mono samples, before trimming).
- Format: **WAV, PCM 16-bit, 16 kHz, mono**.
- Saved **after** the result is shown, off the main thread. It never slows down scoring.
- "Nothing heard" tries are not saved (they don't create an attempt either).

## 2. Where it goes

```
recordings/{uid}/{letterId}_{mode}_{result}_{attemptId}.wav
```

Example: `recordings/abc123/baa_name_pass_7f3c….wav`

- `letterId`, `mode`, `result` come from the attempt (Data schema doc, §3.2 and §9).
- `attemptId` links the file to `users/{uid}/attempts/{attemptId}`, which already holds the score, heard
  letter, device, app and model version. No extra metadata.

## 3. Upload

- The WAV is written to `<appFiles>/recordings/{uid}/` and uploaded with the Storage SDK
  (`contentType = audio/wav`) by the normal sync pass. On Android that pass runs in WorkManager with a
  network constraint and exponential back-off. The local file is deleted after a successful upload.
- A failed upload keeps the file; it is tried again in the next sync pass (after the next attempt, on app
  start or sign-in, and every 6 h). A recording failure never fails the sync of progress or attempts.
- Signed out: nothing is saved (Storage needs the learner's uid).

## 4. Only in the beta

- `config/app.featureFlags.uploadVoiceRecordings = true` in `alif-dev` only. If the flag is `false` or missing,
  nothing is saved or uploaded, and files still waiting on the phone are deleted.
- Storage rule (`firebase/storage.rules`). The bucket check means production can never accept uploads:

```
match /recordings/{uid}/{file} {
  allow create, update: if bucket == 'alif-dev.firebasestorage.app'
    && request.auth != null && request.auth.uid == uid
    && request.resource.contentType == 'audio/wav'
    && request.resource.size < 400 * 1024;
  allow read, delete: if false;
}
```

- "Delete my ALIF data" / "Delete my account" must also delete `recordings/{uid}/` (Phase 10, Cloud
  Functions, not built yet).

**Developer task:** tell the beta testers that their lesson recordings are uploaded for training, in the
beta privacy policy and the Play Console Data safety form.

## 5. Getting the files for training

```bash
gsutil -m cp -r gs://alif-dev.firebasestorage.app/recordings ./alif_recordings
```

The letter and result are in each file name; `attemptId` links to Firestore for anything else.

## 6. In the code

| Piece | Where |
|---|---|
| Flag | `ServerConfig.uploadsRecordings` (`core/domain/model/ContentModels.kt`) |
| Save after scoring | `RecordAndScoreUseCase` → `SaveRecordingUseCase` (`feature/lesson/domain`, runs in `AppScope`) |
| WAV + local file | `WavEncoder`, `RecordingFiles` (`core/data/recording`), `RecordingRepositoryImpl.save` |
| Upload | `RecordingRepositoryImpl.uploadPending` (as `RecordingUpload`), called by `FirestoreSyncManager` |
| Storage call | `FirebaseRecordingRemoteDataSource` (`putData`, `audio/wav`) |
