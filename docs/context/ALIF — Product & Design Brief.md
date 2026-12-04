# ALIF — Product & Design Brief

Learn Arabic, one letter at a time. A premium mobile app for **iOS and Android** that teaches Arabic through a personal teacher, Ustadha Noor.

## Product overview

- **Platforms:** iOS and Android, from one cross-platform codebase. Screens are designed at iPhone 15 size (393×852) and adapted to Android conventions (system back, Material bottom navigation, Google sign-in first on Android).
- **Audience:** all ages, roughly 10 to 70. Never childish, never corporate.
- **Teacher:** Ustadha Noor, a warm human teacher. The learner can later choose a teacher personality and voice.
- **Chapter 1, Master the Alphabet:** all 28 letters. Each letter is introduced, pronounced, said back by the learner and written by hand.
- **Chapter 2, Zabar, Zer & Pesh:** short vowels. Locked until Chapter 1 is complete.
- **Mastery rule:** pronunciation 50% + handwriting 50%. A letter unlocks the next at 80% overall, with a recommended minimum of 70% in each skill.
- **Lesson screen:** strict 50/50 split. Teacher on top, learner workspace below. The writing canvas opens as a bottom sheet over the lower half, so the teacher stays visible.
- **Onboarding:** sign in (Apple or Google), welcome (three intro pages), language, gender, age.
- **Languages:** Arabic, English, Hindi, Indonesian, Bengali, Malayalam.

## Decisions — technology (25 Nov 2026, updated 26 Nov 2026)

- **Platforms:** iOS and Android. One codebase. React Native was recommended originally; for the MVP, **Flutter** is suggested because the developer builds Flutter apps daily (final choice open).
- **Fully offline learning:** recording, pronunciation scoring, handwriting scoring, teacher audio and avatar motion all run on the phone. No audio ever leaves the device (the `alif-dev` beta alone uploads Say-step recordings for training; see ALIF — Beta voice collection.md).
- **Server stores only progress:** user, letter, step (Listen / Say / Write / Result), pronunciation score, handwriting score, wrong sounds (as text), attempts, time spent, model version. Offline attempts queue on the phone and sync later. Backend: Supabase or Firebase.
- **Pronunciation engine:** IqraEval `Iqra_wav2vec2_base` (Apache-2.0), loaded the way the Qari pipeline does. Exported to **ONNX** and run with **ONNX Runtime Mobile** on both iOS and Android. MVP model: int8, about **299 MB**, downloaded once on first use, then fully offline (a smaller version comes after launch).
- **Pronunciation scoring (MVP, 26 Nov 2026):** scorer `alif-letter-1.1-family`. Exact letter heard → 90–100; a letter from the same sound family → 80–89 (pass, modest accent); other family → below 80 (fail, Noor says which letter it sounded like). After **3 tries** Noor lets the learner continue. "Nothing heard" doesn't count as a try. Details in **ALIF — App build guide (for the coding agent).md**.
- **Expected sounds:** precomputed per lesson item and shipped as data (`alif_letter_scorer.json`: 28 letters × name and sound modes).
- **Unlock threshold:** 80%, stored in config so it can be tuned after beta testing.
- **Avatars:** two teachers, female and male. Short motion clips per state (idle, talking, listening, happy) bundled in the app. Different voices per teacher.
- **Audio:** Arabic letter sounds recorded by human teachers (once per avatar). Other teacher lines pre-generated with licensed TTS per language, delivered as downloadable language packs. edge-tts (used in the POC) is not for production.
- **POC:** alif-pronunciation-poc.html validated the engine on 25 Nov 2026; the model pipeline was completed in Colab (`ALIF_v2.ipynb`) on 26 Nov 2026.

## Screen list

1. Sign in
2. Welcome — three intro pages
3. Choose language (step 1 of 3)
4. Gender (step 2 of 3)
5. Age (step 3 of 3)
6. Home — new user
7. Home — chapter started
8. Chapter 1 — alphabet grid
9. Lesson — say it
10. Lesson — writing canvas sheet
11. Profile

## Style guide — Midnight lapis

Paste this into Stitch first, before any screen prompt.

```
You are designing ALIF, a premium iOS app (iPhone 15, 393×852) that teaches Arabic, starting with the 28 letters, through a personal human teacher called Ustadha Noor. For all ages (10–70), never childish. Mood: a calm, warm Islamic learning studio inspired by illuminated Qur'an manuscripts — deep lapis blue, gold leaf and ivory paper. Editorial and refined, like a premium reading app. It must NOT look like an AI app: no chat bubbles, no glowing orbs, no robots, no neon, no purple or violet, no glassmorphism everywhere, no confetti, no Duolingo look.

COLOURS — "Midnight lapis"
- Ivory background #F5F3EE, white surfaces #FFFFFF, sunken/locked #ECE9E2, hairline borders #E4E0D6
- Midnight lapis #1E2A4A (primary), lapis #3B4F82 (secondary/active), mist blue #A9B6D3 (soft labels on dark), pale blue #E6EAF3 (selected surfaces)
- Text ink #252A36, muted #767B86
- Gold #D9B875 as the accent: progress, goal markers, crescent, Bismillah, checks, fine arch outlines. Sparingly, never large fills.
- Keep blues a TRUE NAVY. Never let them shift toward purple.
- Soft gradients only: midnight #1E2A4A → lapis #3B4F82 for hero cards and buttons; pale blue #E3E8F2 → ivory as top-of-screen atmosphere; night #121A30 → #24345C for immersive screens.

TYPE
- Headings: Newsreader (serif), regular, slightly tight tracking
- UI text: Inter
- Arabic: Amiri (Naskh), large with generous space for dots; Arabic grids read right-to-left

ISLAMIC DESIGN LANGUAGE (subtle, never kitsch)
- Arch shape (mihrab-like rounded top) as the signature frame, often with a thin gold outline
- Faint eight-point star (khatam) pattern at 5–8% opacity on dark lapis areas
- Fine line-art mosque skyline and a small gold crescent with a few tiny stars
- No heavy gold, no ornate borders, no busy patterns behind text

LAYOUT
- 8pt spacing, 20px side margins, lots of whitespace, one focal point per screen
- Cards 20–28px radius, buttons 14–16px radius, very soft shadows, thin hairlines
- Primary button: full width, 56px, midnight→lapis gradient, ivory label + arrow
- iOS tab bar on main screens: Home, Learn, Progress, Profile (active = midnight lapis)
```

## How to use these prompts

Start a fresh Stitch project. Paste the style guide first, then one screen prompt at a time. If a screen drifts, reply in Stitch: "Match the ALIF style guide: ivory, midnight lapis, gold accents, Newsreader headings, arch motif." The prompts describe iOS screens; the Android build adapts the same designs (Material bottom navigation, system back, Google sign-in first).

## Onboarding prompts

### 1. Sign in

```
Screen: Sign in. Full-bleed night gradient (#121A30 → #24345C) with a faint eight-point star pattern in the top half fading out, like a starry sky. Centered logo: a gold-outlined arch (with a thinner inner gold arch) holding a large ivory Arabic letter ا in Amiri; below it the wordmark "ALIF" in Newsreader with wide letter-spacing, and the tagline "Learn Arabic, one letter at a time." in Newsreader italic, ivory 70%. Lower middle: a soft ivory mosque skyline silhouette at 10% opacity with a small gold crescent and two tiny stars above it. Bottom: "Continue with Apple" (solid ivory button, black Apple logo) and "Continue with Google" (outlined ivory button, colour Google G), then small text "By continuing, you agree to our Terms and Privacy Policy." Spacious and quiet.
```

### 2. Welcome — three intro pages

```
Screen: Welcome, three swipeable pages on parchment with a pale blue → pale gold atmosphere at the top. Each page has a 264×180 midnight→lapis plaque with a thin gold rim, a faint eight-point star and a warm glow; gold page dots (active = gold pill) and a full-width gradient button pinned at the bottom.
1/3 Iqra: plaque with "ٱقْرَأْ" in gold Amiri, a small diamond ornament and "Iqra' · Read". Eyebrow "THE FIRST WORD", heading "The first word revealed was "Read"". White card: Al-ʿAlaq 96:1 in Arabic with a gold ayah number, transliteration, gold hairline, meaning "Read, in the name of your Lord who created." and the reference. Button "Next".
2/3 Seeking knowledge: plaque with a gold line-art hanging lamp (qandil). Eyebrow "THE PROPHET ﷺ SAID", heading "Learning is part of your faith". Card: "طَلَبُ ٱلْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ", transliteration, meaning, "Sunan Ibn Majah 224 · graded sahih by al-Albani". Subtext: "Not a hobby — a duty, for every man and woman. And for the Qur'an, it begins with the letters." Button "Next".
3/3 Meet ALIF: plaque with "ا ب ت" rising from an open book. Eyebrow "MEET ALIF", heading "Everything you need to learn Arabic", subtext. Three white rows with gold-tinted icon tiles: Guided lessons, Listen say write, Quizzes and tests. Button "Begin my journey →".
```

### 3. Choose language — step 1 of 3

```
Screen: Choose language. Ivory background; top bar with a round back button and a 3-step progress indicator (step 1 active in midnight lapis). A very faint large eight-point star outline in lapis peeks from the top-right corner. Eyebrow "STEP 1 OF 3", heading "Which language should Noor teach in?" (Newsreader 30px), subtext "You can change this anytime in Profile." A vertical list of 6 spacious rows (white, 18px radius, hairline border), each showing the native name large and the English name small, with a radio circle on the right: العربية / Arabic, English, हिन्दी / Hindi, Bahasa Indonesia / Indonesian, বাংলা / Bengali, മലയാളം / Malayalam. "English" is selected: pale blue background, midnight border, filled midnight radio with an ivory check. Full-width "Continue" button at the bottom.
```

### 4. Gender — step 2 of 3

```
Screen: Gender. Same style as the language and age screens: ivory background, top bar with a round back button and a 3-step progress indicator (step 2 active in midnight lapis), and a faint large eight-point star outline in lapis in the top-right corner. Eyebrow "STEP 2 OF 3", heading "How should Noor address you?" (Newsreader 30px, ink), subtext "In Arabic, words change for men and women — so Noor can praise you correctly." Two large side-by-side tiles (white, 24px radius, hairline border, about 160px tall), each centred: Tile 1: large Arabic "أَنْتِ" in Amiri (midnight lapis), "Female" (Newsreader 22px), small muted "Noor says: أَحْسَنْتِ — well done". Tile 2: "أَنْتَ", "Male", "Noor says: أَحْسَنْتَ — well done". "Female" is selected: pale blue #E6EAF3 background, midnight border, small gold check top-right. Below: a full-width outlined row "Prefer not to say" with a radio circle, and a small muted note "Noor will use a neutral greeting instead." Full-width "Continue" button. No pink/blue gender colours, no gender icons or people illustrations — the Arabic words are the visual.
```

### 5. Age — step 3 of 3

```
Screen: Your age. Same top bar (step 3 of 3 active) and faint star corner motif. Eyebrow "STEP 3 OF 3", heading "How old are you?", subtext "Noor adjusts her pace and voice — the app looks the same for everyone." A 2-column grid of 6 large tiles (white, 20px radius): "Under 13", "13–17", "18–24", "25–39", "40–59", "60+", each with the range in Newsreader 26px and "years" in small muted text. "25–39" is selected (midnight→lapis gradient fill, ivory text, tiny gold check). Below: a text link "Prefer not to say". A small soft card with Noor's round avatar: "We only use this to suggest a teaching pace. You can change it later." Full-width "Continue" button. No age-stereotype illustrations.
```

## Home and chapter prompts

### 6. Home — new user

```
Screen: Home for a brand-new user. Ivory with a pale blue atmosphere at top. Header: eyebrow "WELCOME TO ALIF", title "Hello, Sara" (Newsreader 30px), round pale blue profile initial "S" on the right. Welcome card (soft pale blue→ivory gradient, 24px radius): Noor's round avatar with "Ustadha Noor · Your teacher", a quote in Newsreader italic "We'll learn Arabic together — one letter at a time, at your own pace.", then three small steps in a row with lapis icons in white circles: Listen (to Noor), Say it (out loud), Write it (by hand), and a small strip with a gold dot: "Score 80% on a letter to unlock the next one." Section "Your path" with "2 chapters" on the right. Chapter 1 card (white, soft shadow): midnight gradient square badge with ivory "ا ب ت", eyebrow "CHAPTER 1" in lapis, title "Master the Alphabet", "28 letters · recognise, say & write", and a full-width gradient button "Start with Alif ا →". Chapter 2 card (locked: dashed border, faded): badge with "بَ", "CHAPTER 2", "Zabar, Zer & Pesh", lock icon + "Unlocks after Chapter 1". iOS tab bar.
```

### 7. Home — chapter started

```
Screen: Home for a returning user. Header: "SATURDAY · 21 NOVEMBER", "Good evening, Sara". Hero chapter card (midnight→lapis gradient, 28px radius, faint star pattern, soft glow): eyebrow "CHAPTER 1 · IN PROGRESS" in mist blue, title "Master the Alphabet" (Newsreader 30px, ivory), "1 of 28 letters mastered"; on the right a progress ring with a thin gold arc and "6% complete" in the centre. A hairline divider, then a wide ivory button: "Continue" on the left, "Next: Baa ب →" on the right. Below: a white stats strip with three columns separated by hairlines: "1/28 Mastered", "4 days Streak", "1h 20m Time learned" (small lapis and gold icons). Section "Your path": Chapter 1 row (midnight badge, title, thin lapis progress bar at 6%, chevron) and Chapter 2 row (locked, dashed, faded, "Unlocks after Chapter 1"). iOS tab bar.
```

### 8. Chapter 1 — alphabet

```
Screen: Chapter 1 detail. Header: round back button, eyebrow "CHAPTER 1" in lapis, title "Master the Alphabet". Hero letter card (midnight→lapis gradient): eyebrow "LETTER 2 OF 28", "Baa" (Newsreader 38px), "Like the 'b' in book", a mastery bar at 62% with a gold tick at 80%, an ivory "Continue lesson →" button; on the right a translucent arch with a thin gold outline holding a huge ivory ب in Amiri. Stats strip as on Home. Section "Your alphabet" with "View progress >", hint "Read right to left — just like Arabic." A 7-column grid of all 28 letters reading RIGHT-TO-LEFT (ا top-right): ا ب ت ث ج ح خ / د ذ ر ز س ش ص / ض ط ظ ع غ ف ق / ك ل م ن ه و ي. States: ا mastered (pale blue tile, lapis letter, small gold check badge), ب current (midnight tile, ivory letter, gold dot), the rest locked (sunken ivory tiles, faded letters). iOS tab bar.
```

## Lesson and profile prompts

### 9. Lesson — say it

```
Screen: Lesson, strict 50/50 split, no tab bar. TOP HALF (teacher): night gradient (#121A30 → #24345C) with a soft warm light behind the teacher and a faint star pattern; ivory status bar; round translucent close (X) button left, captions (CC) button right, centre "Letter 1 of 28" with 4 small segments (first gold). A warm, realistic-illustrated female teacher (soft dusty-blue headscarf, ivory blouse, gentle smile) framed in an arch with a thin gold outer arch outline. Overlapping the arch's bottom: a dark translucent navy caption card with a small gold voice waveform, "USTADHA NOOR" in mist blue, and "This is Alif — the very first letter. Listen once more, then say it with me." BOTTOM HALF (ivory sheet, 32px top corners): step tabs Listen ✓ / Say (active, midnight) / Write / Result; a row with a pale blue tile holding a large midnight ا and next to it "Alif" (Newsreader 36px), "Like the 'a' in father", "An approximate guide", and a pale blue "Hear again" pill; then three controls: "0.5× Slower" circle, a big midnight→lapis gradient mic button inside a pale blue halo labelled "Tap and say 'Alif'", and a faded "Write" circle; finally a white Mastery card: "Mastery 0%", lock icon + "80% unlocks Baa", a track with a gold 80% tick, and two chips "Pronunciation —" and "Handwriting —".
```

### 10. Lesson — writing canvas sheet

```
Screen: Same lesson screen, Write step. The teacher top half stays fully visible; her caption now says "Start at the top dot and draw straight down. Take your time." An iOS bottom sheet slides up covering only the bottom half (ivory, 32px top corners, grabber handle, soft upward shadow). Sheet header: "Write Alif ا" (Newsreader 24px) and "One stroke, top to bottom" in muted text, with a small close button. Main area: a large white writing canvas (24px radius, hairline border) with faint dotted guide lines, a pale ghost outline of ا to trace, a gold start dot numbered "1" at the top and a small dashed down arrow showing direction, and the learner's own pen stroke partially drawn in midnight lapis ink. Under the canvas, a row of quiet tools: Undo, Clear, "Show me" (replay demo). Full-width primary button "Check my writing". Steps above: Listen ✓, Say ✓ (score 86%), Write active.
```

### 11. Profile

```
Screen: Profile (tab bar "Profile" active). Ivory background with a soft pale blue atmosphere at the top; show the full scrolling content as one tall frame. HEADER (centred): a round avatar (88px), pale blue fill, initial "S" in Newsreader, inside a thin gold arch-shaped outline; name "Sara Ahmed" (Newsreader 26px); small muted line "Signed in with Apple · sara@icloud.com"; a small pill "Chapter 1 · 6% complete" in pale blue with lapis text. A slim white stats strip: "1/28 Mastered", "4 days Streak", "1h 20m Learned". Grouped iOS-style lists (white cards, 20px radius, hairline dividers, 56px rows, small lapis icon in a pale blue rounded square on the left, value in muted text and a chevron on the right), each with a small muted uppercase label. "YOUR LEARNING": Teacher — Ustadha Noor (small teacher avatar as icon); Teaching language — English; How Noor addresses you — Female (أَنْتِ); Age — 25–39; Daily reminder — 8:00 PM with an iOS toggle on in midnight lapis. "APP SETTINGS": Appearance — inline segmented control Light / Dark / System (Light selected); Text size — Default; Voice speed — Normal; Sound effects — toggle on. A share card (midnight→lapis gradient, 24px radius, faint star pattern, small gold crescent): "Share the reward" (Newsreader 22px, ivory), "Teach a friend Arabic — every letter they learn is sadaqah jariyah." (ivory 75%), ivory pill button "Invite a friend" with a share icon. "SUPPORT": Rate ALIF (gold star icon) — "Love it? Leave a review"; Help and feedback; About ALIF; Privacy policy; Terms of use. A quiet centred text button "Sign out" in muted red-brown #9A4A3A, and at the bottom in small muted text "ALIF · Version 1.0.0" with a tiny ivory-on-lapis ا mark. Calm and spacious, no promotional banners other than the share card. iOS tab bar (Profile active).
```

## Open decisions

- Per-skill minimum: confirm 70% in each skill on top of the 80% overall rule.
- Chapter progress: count partial letter progress (6%) or only fully mastered letters (4%).
- Teacher avatar style: illustrated or realistic. Two teachers (female, male) at launch.
- Dark mode: needs its own palette pass once light mode is final.
- Cross-platform framework: Flutter (suggested for the MVP) or React Native.
- Lowest supported Android device (RAM and chip) for on-device scoring.
- Pronunciation after launch: stricter pairs (ح/ه, ق/ك, ز/ج), a smaller/more accurate model.
