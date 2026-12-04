# ALIF — Firebase backend setup (for the coding agent)

Set up the ALIF Firebase backend inside the app repo. Read **ALIF — Data schema & sync (Room + Firestore).md** first: it defines every collection, field, rule and sync behaviour.

## Current state (29 Nov 2026)

- Firebase project **`alif-dev`** exists (testing only). Blaze plan is on, with a budget alert.
- Firestore: a named database **`alif`** exists (an empty `(default)` also exists; never use it).
- Storage bucket exists.
- ElevenLabs: voices and model are decided (see the schema doc, section 6). The API key is **not** in the repo.
- Production later = the developer's existing Firebase project (shared Auth with his other app), also with a database named `alif`.

## Files provided by the developer

| File | Put it at |
|---|---|
| `index.ts` | `firebase/functions/src/index.ts` |
| `seed_content.mjs` | `firebase/functions/tools/seed_content.mjs` |
| `warm_voice_lines.mjs` | `firebase/functions/tools/warm_voice_lines.mjs` |
| `responses_en.json` | `firebase/content/responses_en.json` |
| Data schema doc | `docs/context/` |

## Target layout (inside the KMP repo)

```
alif-kmp/
  firebase/
    firebase.json
    .firebaserc                  # { "projects": { "default": "alif-dev" } }
    firestore.rules              # schema doc, section 10
    firestore.indexes.json       # { "indexes": [], "fieldOverrides": [] }
    storage.rules                # schema doc, section 10
    content/responses_en.json
    functions/
      package.json               # Node 20; deps: firebase-admin (latest), firebase-functions (latest); dev: typescript, @types/node
      tsconfig.json              # outDir lib, target es2022, module commonjs or nodenext, strict
      .env.alif-dev              # ENFORCE_APP_CHECK=false   (dev only)
      src/index.ts
      tools/seed_content.mjs
      tools/warm_voice_lines.mjs
```

`firebase.json`:
```json
{
  "functions": [{ "source": "functions", "codebase": "default", "runtime": "nodejs20",
                  "predeploy": ["npm --prefix \"$RESOURCE_DIR\" run build"] }],
  "firestore": [{ "database": "alif", "rules": "firestore.rules", "indexes": "firestore.indexes.json" }],
  "storage": { "rules": "storage.rules" }
}
```

`.gitignore` must include: `firebase/functions/node_modules/`, `firebase/functions/lib/`, `*.json` key files under any `keys/` folder, `.env.*` files that hold anything secret (the dev `.env.alif-dev` with only `ENFORCE_APP_CHECK=false` may be committed).

## What the agent does

1. Create the layout and config files above; place the provided files.
2. `cd firebase/functions && npm install && npm run build` — fix any TypeScript errors without changing behaviour.
3. Do **not** run deploy or the scripts until the developer confirms the manual steps below are done.

## What only the developer does (never the agent)

- `firebase login` (browser sign-in).
- `firebase functions:secrets:set ELEVENLABS_API_KEY` — paste the key in his own terminal. **Never put the key in chat, code or files.**
- Download the service-account key to `~/keys/alif-dev-admin.json` (outside the repo).
- Copy the Web API key from Project settings → General.

## Then (agent runs, developer approves)

```bash
cd firebase
firebase deploy --only functions,firestore,storage

cd functions
GOOGLE_APPLICATION_CREDENTIALS=~/keys/alif-dev-admin.json \
  node tools/seed_content.mjs alif-dev ../content/responses_en.json

GOOGLE_APPLICATION_CREDENTIALS=~/keys/alif-dev-admin.json \
  node tools/warm_voice_lines.mjs alif-dev <WEB_API_KEY> ../content/responses_en.json noor,khurram
```
Expected: `noor/en: 127 ready, 127 newly generated` (same for khurram). A second run shows `0 newly generated`. Both teachers need ~12,600 ElevenLabs characters; on the free plan run `noor` only if credits run out.

Check: Storage `tts/noor/en/` and `tts/khurram/en/` have MP3s; Firestore `alif` has `responses/en`, `config/app`, `config/manifest`, `voiceLines`.

## Production (later)

Repeat in the production project with a `production` alias in `.firebaserc`, **without** `.env.<prod>` (App Check stays enforced), and **don't** run the warm-up script there (it creates a script user in the shared Auth). Copy the MP3s from dev instead: `gsutil -m cp -r gs://<dev-bucket>/tts gs://<prod-bucket>/`.
