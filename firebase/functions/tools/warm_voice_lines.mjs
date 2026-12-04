// Generates every voice line once, through the deployed getVoiceLines function (the real path).
// Needs: the function deployed with ENFORCE_APP_CHECK=false on this project (dev), a service-account key,
// and the project's Web API key (Firebase console → Project settings → General).
// Usage (from functions/):
//   GOOGLE_APPLICATION_CREDENTIALS=~/keys/alif-dev-admin.json \
//   node tools/warm_voice_lines.mjs alif-dev <WEB_API_KEY> ../content/responses_en.json noor,khurram [us-central1]
import { readFileSync } from "node:fs";
import { initializeApp, applicationDefault } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";

const [projectId, webApiKey, responsesPath, teachersArg = "noor,khurram", region = "us-central1"] = process.argv.slice(2);
if (!projectId || !webApiKey || !responsesPath) {
  console.error("Usage: node tools/warm_voice_lines.mjs <projectId> <webApiKey> <responses_xx.json> [teachers] [region]");
  process.exit(1);
}
initializeApp({ credential: applicationDefault(), projectId });

// Sign in as a script user to get an ID token (callable functions require a signed-in user).
const custom = await getAuth().createCustomToken("voice-warmup-script");
const signIn = await fetch(`https://identitytoolkit.googleapis.com/v1/accounts:signInWithCustomToken?key=${webApiKey}`, {
  method: "POST", headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ token: custom, returnSecureToken: true }),
});
const { idToken, error } = await signIn.json();
if (!idToken) throw new Error("Sign-in failed: " + JSON.stringify(error));

const { lang, lines } = JSON.parse(readFileSync(responsesPath, "utf8"));
const keys = Object.keys(lines);
for (const teacherId of teachersArg.split(",")) {
  const t0 = Date.now();
  const res = await fetch(`https://${region}-${projectId}.cloudfunctions.net/getVoiceLines`, {
    method: "POST",
    headers: { "Content-Type": "application/json", Authorization: `Bearer ${idToken}` },
    body: JSON.stringify({ data: { teacherId, lang, keys } }),
  });
  const body = await res.json();
  if (!res.ok || body.error) { console.error(teacherId, "failed:", JSON.stringify(body.error ?? body)); continue; }
  const r = body.result;
  console.log(`${teacherId}/${lang}: ${r.lines.length} ready, ${r.generatedCount} newly generated, ` +
              `missing ${r.missing.length}, failed ${r.failed.length} (${Math.round((Date.now() - t0) / 1000)} s)`);
  if (r.failed.length) console.log("  run again to retry:", r.failed.join(", "));
}
