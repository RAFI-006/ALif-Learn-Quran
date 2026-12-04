// Uploads ALIF content to the "alif" Firestore database: responses/{lang}, config/app, config/manifest.
// Usage (from the functions/ folder, so firebase-admin is found):
//   GOOGLE_APPLICATION_CREDENTIALS=~/keys/alif-dev-admin.json \
//   node tools/seed_content.mjs alif-dev ../content/responses_en.json
// Safe to run again: it overwrites responses/{lang}; config docs are only created if missing.
import { readFileSync } from "node:fs";
import { initializeApp, applicationDefault } from "firebase-admin/app";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

const [projectId, responsesPath] = process.argv.slice(2);
if (!projectId || !responsesPath) {
  console.error("Usage: node tools/seed_content.mjs <projectId> <responses_xx.json>");
  process.exit(1);
}
initializeApp({ credential: applicationDefault(), projectId });
const db = getFirestore("alif");

const r = JSON.parse(readFileSync(responsesPath, "utf8"));
if (!r.lang || !r.version || !r.lines) throw new Error("responses file needs lang, version, lines");
await db.doc(`responses/${r.lang}`).set({ ...r, updatedAt: FieldValue.serverTimestamp() });
console.log(`responses/${r.lang}: ${Object.keys(r.lines).length} lines, version ${r.version}`);

const appRef = db.doc("config/app");
if (!(await appRef.get()).exists) {
  await appRef.set({
    unlockThreshold: 80, minSkillScore: 70, pronunciationWeight: 0.5, handwritingWeight: 0.5,
    maxTriesBeforeContinue: 3, nothingHeardCountsAsTry: false, passMark: 80, recordingMaxMs: 3000,
    minSupportedAppVersion: "1.0.0", maintenanceMode: false, maintenanceMessage: null,
    featureFlags: { misheardButton: false, voiceDonation: false, streaks: false },
    updatedAt: FieldValue.serverTimestamp(),
  });
  console.log("config/app created");
} else console.log("config/app exists, left unchanged");

const manRef = db.doc("config/manifest");
if (!(await manRef.get()).exists) {
  await manRef.set({
    manifestVersion: 1,
    model: { version: "alif-phoneme-1.1.0", url: "REPLACE_WITH_HUGGING_FACE_URL", sha256: "REPLACE", sizeBytes: 0, minAppVersion: "1.0.0" },
    modelMeta: { version: "1.1.0", url: "REPLACE", sha256: "REPLACE" },
    scorer: { version: "alif-letter-1.1-family", url: "REPLACE", sha256: "REPLACE" },
    avatars: {
      noor: { rigVersion: 1, rigUrl: null, behaviorsVersion: 1, behaviorsUrl: null },
      khurram: { rigVersion: 1, rigUrl: null, behaviorsVersion: 1, behaviorsUrl: null },
    },
    responses: { [r.lang]: r.version },
    updatedAt: FieldValue.serverTimestamp(),
  });
  console.log("config/manifest created (fill in the REPLACE values)");
} else {
  await manRef.update({ [`responses.${r.lang}`]: r.version, updatedAt: FieldValue.serverTimestamp() });
  console.log(`config/manifest: responses.${r.lang} = ${r.version}`);
}
