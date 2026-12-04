// ALIF — Firebase Cloud Functions for teacher voice lines.
//
//   getVoiceLines({ teacherId, lang, keys: [...] })  -> batch, used for prefetch (one call for all lines)
//   getVoiceLine({ teacherId, lang, key })           -> single line, rare (a line missing during a lesson)
//
// The app sends WHICH lines it needs, never free text. For each line the function looks up the text,
// returns the MP3 already in Storage if it exists, otherwise asks ElevenLabs once, saves the MP3 and
// records it in Firestore. See "ALIF — Data schema & sync (Room + Firestore).md", section 6.
//
// Setup:
//   firebase functions:secrets:set ELEVENLABS_API_KEY
//   Named Firestore database "alif" (same name in alif-dev and production)
//   Firestore doc alif/responses/{lang} = { version, lang, lines: { pass_1: "...", ... } }
//   App Check: enforced unless ENFORCE_APP_CHECK=false in functions/.env.<projectId> (dev only)
//   Deploy: firebase deploy --only functions   (Node 20 runtime)

import { onCall, HttpsError } from "firebase-functions/v2/https";
import { defineSecret } from "firebase-functions/params";
import { initializeApp } from "firebase-admin/app";
import { getFirestore, FieldValue } from "firebase-admin/firestore";
import { getStorage } from "firebase-admin/storage";
import { createHash } from "crypto";

initializeApp();
const ELEVENLABS_API_KEY = defineSecret("ELEVENLABS_API_KEY");
const ENFORCE_APP_CHECK = process.env.ENFORCE_APP_CHECK !== "false";

// Only these voices can be used, so nobody can spend your credits on other voices.
const VOICES: Record<string, string> = {
  noor: "bfNUPYO1fFX2a75GvgPD",    // Ustadha Noor
  khurram: "4fOB5g3e4B6o9wtPDNIi", // Ustaad Khurram
};

// v4: most human-like, 90+ languages, supports audio tags like [warmly].
// Changing this regenerates every line (the model is part of the cache key).
const TTS_MODEL = "eleven_v4";
const VOICE_SETTINGS = { stability: 0.5, similarity_boost: 0.75 };

const MAX_KEYS_PER_BATCH = 300;
const ELEVENLABS_PARALLEL = 4; // stay well under ElevenLabs' concurrency limit

type LineResult = { key: string; text: string; hash: string; storagePath: string; generated: boolean };

const db = () => getFirestore("alif"); // ALIF's own named database

function checkCommon(req: { auth?: unknown; data?: unknown }) {
  if (!req.auth) throw new HttpsError("unauthenticated", "Sign in first.");
  const { teacherId, lang } = (req.data ?? {}) as Record<string, unknown>;
  const voiceId = typeof teacherId === "string" ? VOICES[teacherId] : undefined;
  if (!voiceId) throw new HttpsError("invalid-argument", "Unknown teacher.");
  if (typeof lang !== "string" || !/^[a-z]{2}$/.test(lang))
    throw new HttpsError("invalid-argument", "Bad language code.");
  return { teacherId: teacherId as string, lang, voiceId };
}

const validKey = (k: unknown): k is string => typeof k === "string" && /^[a-z0-9_]{1,64}$/.test(k);

async function loadLines(lang: string): Promise<Record<string, string>> {
  const doc = await db().doc(`responses/${lang}`).get();
  const lines = doc.get("lines");
  if (!lines || typeof lines !== "object") throw new HttpsError("not-found", `No responses for '${lang}'.`);
  return lines as Record<string, string>;
}

// Phone cache is checked by the app. This handles levels 2 (Storage) and 3 (ElevenLabs).
async function ensureLine(teacherId: string, lang: string, voiceId: string, key: string, text: string): Promise<LineResult> {
  const hash = createHash("sha256").update(`${voiceId}|${TTS_MODEL}|${text}`).digest("hex").slice(0, 32);
  const storagePath = `tts/${teacherId}/${lang}/${hash}.mp3`;
  const file = getStorage().bucket().file(storagePath);

  const [exists] = await file.exists();
  if (exists) return { key, text, hash, storagePath, generated: false };

  const res = await fetch(
    `https://api.elevenlabs.io/v1/text-to-speech/${voiceId}?output_format=mp3_44100_128`,
    {
      method: "POST",
      headers: { "xi-api-key": ELEVENLABS_API_KEY.value(), "Content-Type": "application/json", Accept: "audio/mpeg" },
      body: JSON.stringify({ text, model_id: TTS_MODEL, voice_settings: VOICE_SETTINGS }),
    }
  );
  if (!res.ok) {
    console.error("ElevenLabs error", key, res.status, await res.text());
    throw new HttpsError("unavailable", "Voice service is unavailable. Try again.");
  }
  const audio = Buffer.from(await res.arrayBuffer());
  await file.save(audio, { contentType: "audio/mpeg", metadata: { cacheControl: "public, max-age=31536000" } });
  await db().doc(`voiceLines/${teacherId}_${lang}_${key}`).set({
    teacherId, lang, key, text, voiceId, model: TTS_MODEL, hash, storagePath,
    bytes: audio.length, createdAt: FieldValue.serverTimestamp(),
  });
  return { key, text, hash, storagePath, generated: true };
}

const fnOptions = { secrets: [ELEVENLABS_API_KEY], enforceAppCheck: ENFORCE_APP_CHECK, timeoutSeconds: 540, memory: "512MiB" as const };

export const getVoiceLine = onCall(fnOptions, async (req) => {
  const { teacherId, lang, voiceId } = checkCommon(req);
  const key = (req.data as Record<string, unknown>)?.key;
  if (!validKey(key)) throw new HttpsError("invalid-argument", "Bad line key.");
  const text = (await loadLines(lang))[key];
  if (typeof text !== "string" || !text.trim()) throw new HttpsError("not-found", `No line '${key}' for '${lang}'.`);
  const { generated, ...line } = await ensureLine(teacherId, lang, voiceId, key, text);
  return line;
});

export const getVoiceLines = onCall(fnOptions, async (req) => {
  const { teacherId, lang, voiceId } = checkCommon(req);
  const keys = (req.data as Record<string, unknown>)?.keys;
  if (!Array.isArray(keys) || keys.length === 0 || keys.length > MAX_KEYS_PER_BATCH || !keys.every(validKey))
    throw new HttpsError("invalid-argument", `Send 1–${MAX_KEYS_PER_BATCH} valid keys.`);

  const lines = await loadLines(lang);
  const unique = [...new Set(keys as string[])];
  const results: Omit<LineResult, "generated">[] = [];
  const missing: string[] = [];
  const failed: string[] = [];
  let generatedCount = 0;

  // Small worker pool so ElevenLabs isn't hit with 100+ requests at once.
  let next = 0;
  const worker = async () => {
    while (next < unique.length) {
      const key = unique[next++];
      const text = lines[key];
      if (typeof text !== "string" || !text.trim()) { missing.push(key); continue; }
      try {
        const { generated, ...line } = await ensureLine(teacherId, lang, voiceId, key, text);
        if (generated) generatedCount++;
        results.push(line);
      } catch (e) {
        console.error("Line failed", key, e);
        failed.push(key);
      }
    }
  };
  await Promise.all(Array.from({ length: ELEVENLABS_PARALLEL }, worker));

  // The app downloads each storagePath and caches it; it retries `failed` later.
  return { teacherId, lang, lines: results, missing, failed, generatedCount };
});

/* Storage rules: see "ALIF — Data schema & sync (Room + Firestore).md", section 10.
   Firestore rules (database "alif"): same doc, section 10. */
