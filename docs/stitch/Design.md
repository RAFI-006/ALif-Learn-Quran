# ALIF — Design System

> **Learn Arabic, one letter at a time.**  
> A warm, premium, age-inclusive learning experience for mastering the 28 Arabic letters.

This document defines the visual language, interface principles, reusable components, interaction patterns, and accessibility standards for ALIF. Use it as the design source of truth when generating or refining screens in Google Stitch.

---

## 1. Product and design principles

ALIF helps complete beginners learn to recognise, pronounce, and write Arabic letters through a personal AI teacher.

The MVP has one focused outcome: **master all 28 Arabic alphabet letters**.

### Experience principles

- **Warm, not childish:** welcoming for children, teenagers, adults, and older learners.
- **Personal, not chatbot-like:** the teacher is a lesson partner, not a generic AI assistant.
- **Focused, not cluttered:** one clear learning task at a time.
- **Premium, not flashy:** thoughtful typography, restrained gradients, purposeful motion, and generous spacing.
- **Encouraging, never judgmental:** mistakes are a normal part of learning.
- **Accessible by default:** clear text, comfortable controls, captions, and strong contrast.

### Avoid

- ChatGPT-like chat layouts, message bubbles, or conversation histories.
- Robot mascots, glowing AI orbs, cyberpunk effects, neon gradients, or excessive glassmorphism.
- A children's-game aesthetic, excessive confetti, leaderboards, or distracting rewards.
- Dense dashboards, excessive cards, decorative clutter, or ornamental Arabic motifs that compete with the lesson.
- Full-screen avatar layouts or separate pronunciation and handwriting pages.

---

## 2. Brand personality

**Brand attributes:** calm, intelligent, human, encouraging, refined, culturally respectful, and quietly confident.

ALIF should feel like entering a welcoming learning studio with a patient teacher.

The interface should communicate confidence through clarity and craft rather than visual effects. The Arabic letter is the hero of each lesson; the avatar supports the learning rather than overpowering it.

---

## 3. Colour system

Green is ALIF's signature brand colour. Use forest green, emerald, and sage with warm neutrals. Gradients should be soft and atmospheric, never loud.

### Core palette

| Token | Hex | Intended use |
|---|---|---|
| `brand.forest` | `#174D3D` | Primary brand, key actions, strong emphasis |
| `brand.emerald` | `#27836A` | Secondary brand, active states |
| `brand.sage` | `#A7C5B3` | Soft accents and supporting surfaces |
| `brand.mint` | `#E4EFE8` | Gentle highlights and selected surfaces |
| `accent.gold` | `#D9B875` | Small achievement and milestone accents |
| `neutral.ivory` | `#F7F5EF` | Main light background |
| `neutral.sand` | `#EAE5D9` | Secondary light surface |
| `neutral.charcoal` | `#28332F` | Main text |
| `neutral.muted` | `#7A817B` | Secondary text |
| `neutral.white` | `#FFFFFF` | Elevated light surfaces |

### Light theme

| Role | Hex |
|---|---|
| Background | `#F7F5EF` |
| Surface | `#FFFFFF` |
| Secondary surface | `#EAEFE8` |
| Primary text | `#28332F` |
| Secondary text | `#737B74` |
| Primary action | `#174D3D` |
| Secondary action | `#27836A` |
| Border/divider | `#E4E2D9` |
| Soft highlight | `#E4EFE8` |
| Achievement accent | `#D9B875` |

### Dark theme

| Role | Hex |
|---|---|
| Background | `#101B18` |
| Surface | `#172521` |
| Elevated surface | `#20312B` |
| Primary text | `#F2F3EC` |
| Secondary text | `#B3C0B8` |
| Primary action | `#65B99A` |
| Secondary action | `#398B70` |
| Border/divider | `#34473F` |
| Soft highlight | `#293D35` |
| Achievement accent | `#E8C27C` |

Dark mode must be designed intentionally, not produced by simply inverting light mode. Avoid pure black. Preserve the same visual hierarchy and brand character in both themes.

### Gradient guidance

Use gradients sparingly for atmosphere and depth:

- Forest green → emerald for selected primary surfaces.
- Pale sage → warm ivory for quiet background transitions.
- Deep forest → muted emerald for teacher-area backdrops.
- Soft mint → ivory for supportive learning surfaces.

Keep text and controls on sufficiently solid surfaces for readability. Never place important text over a busy gradient.

---

## 4. Typography

Typography must support English and Arabic gracefully.

### Recommended typefaces

- **English UI:** Inter or Manrope.
- **Arabic UI:** Noto Sans Arabic.
- **Large Arabic letter display:** Noto Naskh Arabic where its calligraphic character improves the teaching presentation.

### Hierarchy

| Style | Guidance |
|---|---|
| Display | Large, restrained; use for the current Arabic letter or key welcome message |
| Screen title | Clear and medium-bold |
| Section title | Compact and semibold |
| Body | Comfortable, highly readable |
| Supporting text | Smaller but never faint or cramped |
| Caption | Clear, especially for teacher speech and accessibility |
| Arabic letter | Prominent, optically centred, with generous space for dots and marks |

### Arabic typography rules

- Ensure correct Arabic shaping and glyph rendering.
- Respect right-to-left direction wherever Arabic text is displayed.
- Do not apply English-style letter spacing to Arabic.
- Allow sufficient vertical space for dots, diacritics, and letter extensions.
- Keep Arabic letters visually distinct from their transliterations.
- Do not stretch, distort, or decorate a letter in ways that affect recognition.
- Use correct script direction and alignment; do not assume every mixed-language line is entirely RTL.

---

## 5. Layout and spacing

Use an 8-point spacing system as the default rhythm.

| Token | Value |
|---|---:|
| `space.1` | 4 |
| `space.2` | 8 |
| `space.3` | 12 |
| `space.4` | 16 |
| `space.5` | 24 |
| `space.6` | 32 |
| `space.7` | 40 |
| `space.8` | 48 |

Values are in logical pixels/dp where applicable. Adapt to the platform while preserving the rhythm.

### Layout principles

- Use generous whitespace and clear alignment.
- Establish one dominant focal point per screen.
- Avoid stacking multiple nested cards.
- Keep primary actions in predictable positions.
- Respect device safe areas and system navigation.
- Use responsive layouts without shrinking controls or text excessively.
- Maintain the learning screen's two-part relationship on small devices.

### Shape and elevation

| Element | Guidance |
|---|---|
| Standard cards | 16–22 dp radius |
| Primary buttons | 14–16 dp radius |
| Inputs | 12–16 dp radius |
| Chips | Fully rounded only when appropriate |
| Borders | Thin, low-contrast, purposeful |
| Shadows | Soft and minimal; use elevation sparingly |

Do not use rounded corners on every individual element. Create hierarchy through spacing, alignment, typography, and surface contrast first.

---

## 6. The signature learning screen

The learning screen is the defining ALIF experience and must receive the highest design priority.

### Non-negotiable composition

Maintain a persistent **50/50 vertical split** across the usable screen area:

- **Top half — Teacher:** AI avatar, expression, speech/listening state, and synchronized captions.
- **Bottom half — Learner workspace:** Arabic letter, learning reference, audio, pronunciation recording, handwriting canvas, scores, and relevant actions.

Both participants remain visible simultaneously throughout the lesson.

Do not create:
- A full-screen avatar state.
- A separate recording screen.
- A separate handwriting screen.
- A chat interface.
- A modal that hides either half during normal lesson flow.

Adapt the contents within each half to the available space. On smaller devices, reduce secondary decoration and rearrange internal controls, but preserve the teacher-and-learner relationship.

### Teacher area

The avatar should feel like a patient human teacher. Keep its identity consistent throughout the product.

Show meaningful states:
- Introducing.
- Demonstrating.
- Listening.
- Thinking/evaluating.
- Encouraging.
- Celebrating a mastered letter.

Use natural facial movement, subtle idle motion, and restrained transitions. Captions should be easy to read and synchronised with speech.

### Learner workspace

Prioritise the following order:

1. Current Arabic letter.
2. Letter name and beginner-friendly English reference.
3. Audio replay and pronunciation recording.
4. Handwriting canvas and writing guidance.
5. Pronunciation, handwriting, and overall mastery scores.
6. Retry or continue action.

Do not show every possible control at equal visual weight. Highlight the next required learner action.

---

## 7. Teacher avatar and personalisation

The teacher is a central product character, not a decorative mascot.

### Art direction

- Warm, approachable, polished, and believable.
- Human-like, with natural proportions and expressions.
- Consistent lighting and rendering quality.
- No robot styling, glowing circuitry, or generic assistant orb.
- Avoid exaggerated cartoon proportions or childish costumes.

### Personalisation

Allow learners to choose a preferred teacher personality and voice. Possible directions include:

- Friendly and youthful.
- Calm and mature.
- Warm and encouraging.

Do not assign an avatar or interface based on assumptions about a learner's age. Keep the core visual system consistent for everyone.

Personalisation may affect avatar, voice, teaching pace, and encouragement style. It must not fragment the brand into unrelated visual themes.

---

## 8. Interaction and component patterns

### Buttons

- **Primary:** solid brand green, clear verb-led label, strong contrast.
- **Secondary:** subtle tinted surface or outlined treatment.
- **Tertiary:** text or icon action for low-priority controls.
- Use clear disabled, pressed, loading, and focus states.
- Minimum touch target: 48 × 48 dp where practical.

Use one primary action per state wherever possible.

### Audio controls

- Make playback and recording visually distinct.
- Show recording clearly with a waveform or level indicator.
- Include an unmistakable stop action.
- Communicate processing without implying that evaluation is instantaneous.
- Provide captions or text alternatives for spoken instructions.

### Handwriting canvas

- Use a calm, uncluttered surface with a clear writing boundary.
- Provide a subtle tracing guide or letter outline.
- Make writing direction and demonstration clear.
- Include undo and clear actions.
- Ensure the writing area is large enough for comfortable finger or stylus input.
- Do not let surrounding controls intrude into the canvas.

### Progress indicators

- Use a restrained progress bar, ring, or score treatment.
- Keep individual skill scores distinct from overall mastery.
- Make the 80% threshold understandable.
- Use colour plus text or iconography; never communicate status by colour alone.

### Feedback

Feedback should be specific, kind, and actionable.

Good: “Your pronunciation is clear. Let's practise the shape once more.”

Avoid: “Wrong!”, “Failed!”, or shaming language.

---

## 9. Mastery and progression visual language

Each letter has two assessed skills:

- Pronunciation.
- Handwriting.

Initial scoring model:

`Overall mastery = (Pronunciation score + Handwriting score) / 2`

The next letter unlocks when overall mastery reaches at least 80%. The learner may repeat either skill as often as needed.

Show:
- Pronunciation score.
- Handwriting score.
- Overall mastery.
- The skill that needs more practice.
- A clear mastered or not-yet-mastered state.

A recommended product safeguard is a minimum score in each skill (for example, 70%) in addition to the 80% overall threshold. Treat this as a product rule to confirm, not a visual assumption.

### Status treatments

- **Mastered:** calm success treatment, subtle green emphasis, clear completion label.
- **In progress:** primary green emphasis and current-letter marker.
- **Locked:** muted treatment with clear locked state; remain legible.
- **Needs practice:** supportive neutral/amber accent, never alarming red by default.

Use restrained celebration. Avoid excessive confetti, streak pressure, or arcade-style rewards.

---

## 10. Navigation and screen structure

Keep the product small and purposeful.

Suggested primary destinations:

- Home.
- Learn.
- Progress.
- Profile.

The learning screen should minimise navigation distractions.

### Core screens

1. **Welcome:** ALIF identity, concise value proposition, one clear start action.
2. **Teacher personalisation:** preview and select avatar personality and voice.
3. **Home:** current letter, progress, and a prominent continue-learning action.
4. **Interactive lesson:** persistent 50/50 teacher and learner layout.
5. **Letter result:** separate skill scores, overall mastery, teacher feedback, retry/continue.
6. **Alphabet progress:** all 28 letters with mastered, current, and locked states.
7. **Profile/preferences:** teacher, voice, appearance, and accessibility options.

Do not overload Home with analytics. The lesson is the product's centre of gravity.

---

## 11. Light, dark, and system themes

Support:
- Light.
- Dark.
- System default.

All screens, components, avatar states, score states, and learning states must work in both themes.

Persist the learner's theme preference.

Use smooth, subtle transitions when changing themes. Do not change the avatar's identity; only adapt its lighting and surrounding environment.

Check contrast for:
- Arabic letters.
- English labels.
- Captions.
- Scores.
- Disabled controls.
- Progress indicators.
- Handwriting guides.

---

## 12. Motion and feedback

Motion should explain state changes and reinforce the teacher's presence.

Use:
- Gentle avatar idle movement.
- Natural speaking and listening transitions.
- A subtle recording waveform.
- Clear processing feedback.
- A restrained handwriting demonstration.
- Smooth score updates.
- A calm mastery transition.
- A simple transition to the next letter.

Avoid:
- Constant movement.
- Bouncing controls.
- Excessive glow.
- Long decorative transitions.
- Animation that delays a learner's next action.

Respect reduced-motion preferences.

---

## 13. Accessibility and age inclusivity

Design for a broad age range without stereotyping.

- Comfortable default text sizes and clear hierarchy.
- Support larger text where practical.
- High-contrast text and controls.
- Large touch targets.
- Clear audio playback and recording states.
- Captions for teacher speech.
- Simple, consistent interaction patterns.
- Adequate handwriting space.
- No reliance on colour alone.
- Avoid time pressure for ordinary practice.
- Keep instructions concise and understandable.

The experience should feel dignified and comfortable for a first-time learner at any age.

---

## 14. Arabic alphabet content

Use the following standard letter order:

`ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي`

Use accurate Arabic letter names and carefully reviewed pronunciation and writing demonstrations.

English references are learning aids, not exact linguistic equivalents. Where there is no direct English equivalent, explain the closest useful comparison without suggesting that the sounds are identical.

The MVP teaches isolated-letter recognition, pronunciation, and handwriting. Do not add word reading, grammar, Quran, or Tajweed flows to the MVP.

---

## 15. Quality checklist for every Stitch output

Before accepting a generated screen, verify:

- [ ] It looks unmistakably like ALIF, not a generic AI app.
- [ ] The visual tone is warm, premium, calm, and uncluttered.
- [ ] Green remains the recognisable brand colour.
- [ ] Gradients are soft and restrained.
- [ ] Arabic typography is accurate, legible, and given enough space.
- [ ] The interface is suitable for different age groups.
- [ ] The teacher looks human, approachable, and consistent.
- [ ] The learning screen preserves the 50/50 teacher/learner layout.
- [ ] Pronunciation and handwriting are both first-class activities.
- [ ] Scores and the 80% mastery rule are easy to understand.
- [ ] The next action is always obvious.
- [ ] Light and dark themes are both intentional.
- [ ] There is no unnecessary decoration, clutter, or generic chatbot UI.
- [ ] Touch targets, contrast, and captions are accessible.

**Final design test:** A learner should understand within seconds that ALIF is a personal Arabic teacher that helps them listen, speak, write, and master one letter at a time.
