# ALIF avatars — code-drawn, no animator

Three teacher avatars (girl = Ustadha Noor, boy = Ustadh Yusuf, child = Amal) are drawn and animated by Compose code in `commonMain`. The look lives in JSON rig files and the behaviour in per-chapter JSON files, so the art and reactions can change without changing code.

- No Rive, no Lottie, and no third-party animation library. It runs the same on Android and iOS.
- Built in: breathing, natural blinking (sometimes a double blink), idle head sway, eyes that wander, six moods, six reaction motions, gold sparkles, a reaction when the avatar is tapped, and a mouth synced to the real teacher audio.
- The browser preview (`preview/alif-avatar-preview.html`) runs the same maths on the same JSON, so what you see there is what the app draws.

## Folder contents

| Path | What it is |
|---|---|
| `rigs/girl.json`, `rigs/boy.json`, `rigs/child.json` | The avatars: palette, SVG path layers, face settings. |
| `behaviors/chapter1.json` | Moods, plus which lesson event does what. |
| `kotlin/AvatarModels.kt` | JSON models and loader (kotlinx.serialization). |
| `kotlin/AvatarController.kt` | The state machine. One per avatar on screen. |
| `kotlin/AlifAvatar.kt` | The `@Composable` that draws it (Canvas). |
| `tools/make_envelope.py` | Makes a mouth-sync file for every teacher audio clip. |
| `preview/` | `avatar.js` (reference renderer), `template.html`, `build.py` to rebuild the preview. |

## Install in the KMP project

1. Copy the three `.kt` files to `shared/src/commonMain/kotlin/com/alif/avatar/`. Change the package line if your app uses another one.
2. Copy the JSON files to `shared/src/commonMain/composeResources/files/avatars/`:
   ```
   files/avatars/girl.json
   files/avatars/boy.json
   files/avatars/child.json
   files/avatars/behaviors/chapter1.json
   ```
3. The shared module needs these. Skip any it already has:
   ```kotlin
   plugins { kotlin("plugin.serialization") version "<your kotlin version>" }
   commonMain.dependencies {
       implementation(compose.foundation)
       implementation(compose.ui)
       implementation(compose.components.resources)
       implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
   }
   ```

## Use it

```kotlin
@Composable
fun TeacherAvatar(teacherId: String /* "girl" | "boy" | "child" */, modifier: Modifier = Modifier,
                  onReady: (AvatarController) -> Unit) {
    val data by produceState<Pair<AvatarRig, AvatarBehaviors>?>(null, teacherId) {
        val rig = AvatarJson.rig(Res.readBytes("files/avatars/$teacherId.json").decodeToString())
        val beh = AvatarJson.behaviors(Res.readBytes("files/avatars/behaviors/chapter1.json").decodeToString())
        value = rig to beh
    }
    val (rig, beh) = data ?: return
    val controller = rememberAvatarController(rig, beh)
    LaunchedEffect(controller) { onReady(controller); controller.onEvent("lessonStart") }
    AlifAvatar(controller, modifier)   // e.g. Modifier.fillMaxWidth().aspectRatio(400f / 480f)
}
```

Keep the controller in the lesson ViewModel or screen state, and call `controller.onEvent(...)` from the lesson flow:

| Lesson moment | Call |
|---|---|
| Lesson screen opens | `onEvent("lessonStart")` |
| Noor's audio starts / ends | `onEvent("teacherSpeaking")` / `onEvent("teacherDone")` |
| Mic recording starts | `onEvent("learnerRecording")` |
| Model is scoring ("listening…") | `onEvent("scoring")` |
| Score 90–100 (exact letter) | `onEvent("letterPassed")` |
| Score 80–89 (same sound family) | `onEvent("letterAccent")` |
| Score below 80 | `onEvent("letterFailed")` |
| "Nothing heard" | `onEvent("nothingHeard")` |
| Avatar tapped | handled automatically (`avatarTapped`) |

Unknown event names are ignored, so a new event can go into a behaviors file before the code uses it.

## Mouth in sync with the teacher's voice

1. Run the tool once over the teacher audio folders. It needs ffmpeg and no pip packages:
   ```
   python3 tools/make_envelope.py path/to/audio/noor
   ```
   Each `alif_a.mp3` gets an `alif_a.env.json` next to it. Ship these alongside the audio.
2. While a clip plays, feed the player position to the avatar:
   ```kotlin
   val env = AvatarJson.envelope(Res.readBytes("files/audio/noor/alif_a.env.json").decodeToString())
   controller.onEvent("teacherSpeaking")
   LaunchedEffect(isPlaying) {
       while (isPlaying) { controller.setMouthLevel(env.levelAt(player.currentPositionMs())); delay(16) }
       controller.setMouthLevel(null); controller.onEvent("teacherDone")
   }
   ```
   If a clip has no envelope, `onEvent("teacherSpeaking")` alone still moves the mouth with a natural-looking talking pattern.

## Changing things later

| Want | Do |
|---|---|
| Chapter 2 reacts differently | Add `behaviors/chapter2.json` and call `controller.loadBehaviors(AvatarJson.behaviors(...))`. No code change. |
| A new expression | Add a mood to the behaviors file (smile, browRaise, browWorry, squint, blush, tilt, lean, lookX, lookY). No code change. |
| A new event | Add it to `events` in the behaviors file and call `onEvent("name")`. |
| A new kind of motion (e.g. "bow") | Code: add it to `TRIGGER_SECONDS` and the `when` in `AvatarController.update()`, and the same in `preview/avatar.js`. |
| Change colours (scarf, shirt, skin) | Edit `palette` in the rig. |
| Change a shape | Edit that layer's `d` path. Any SVG editor (Figma, Inkscape) on a 400×480 frame works: copy the path data across. Rebuild the preview with `python3 preview/build.py` and check it. |
| A fourth avatar | Copy a rig, change id, palette and shapes. Keep the face points near the same places. |

Rules that keep it working:
- Layers draw in order. `"group": "head"` moves with the head, and `"body"` breathes. `{ "type": "face" }` marks where the eyes, brows, mouth and blush are drawn.
- `version` in each file: the app refuses files newer than it understands, so you can later download rigs and behaviors remotely without breaking old app versions.
- The JS (`preview/avatar.js`) and the Kotlin share the same numbers. If you tune one, tune the other.

## Verification status

- `AvatarController` was compiled with Kotlin 2.0 and run through a test: celebrate bounce, 7 sparkles, the happy mood easing back to neutral, talking mouth. The results match the preview.
- `AlifAvatar.kt` (the Compose drawing) uses standard Compose Multiplatform APIs (`Canvas`, `withTransform`, `PathParser`, `drawOval`, `drawPath`), but it was **not** compiled here, because the Compose libraries weren't available offline. The first build in the project is that check. If your Compose version flags `quadraticBezierTo`, it was renamed `quadraticTo`.
- `make_envelope.py` was tested with a generated clip.

## Integrated in the app (28 Nov 2026)

The avatar now runs in `alif-kmp`. **The app copy is the one to edit**; `../alif-avatar/kotlin` is the original drop and is no longer kept in sync.

| What | Where in the app |
|---|---|
| Models, controller, Canvas renderer | `../composeApp/src/commonMain/kotlin/com/alif/app/core/ui/avatar` (`AvatarModels.kt`, `AvatarController.kt`, `AvatarCanvas.kt`) |
| Loader + event queue | `core/ui/avatar/AvatarArt.kt`, `core/ui/avatar/TeacherCues.kt` |
| Composable screens use | `core/ui/components/AlifAnimatedTeacher.kt` |
| Rigs and behaviours | `composeResources/files/avatars/` (copy here after editing `../alif-avatar/rigs` or `behaviors`) |
| Teacher + lesson events | `core/domain/model/Teacher.kt` (`Teacher`, `TeacherEvent`) |

How the lesson drives it: `LessonViewModel` sends `LessonEffect.CueTeacher(TeacherEvent.X)`; `LessonRoute` forwards it to `TeacherCues`; the avatar plays it. The ViewModel never touches the avatar.

**No voice yet.** Mouth sync (`setMouthLevel`, envelopes, `make_envelope.py`) is not wired in; the teacher's lines are shown as captions. Add it when the teacher audio arrives.

What changed compared with the original drop:
- **Listening attention:** `controller.setAttention(micLevel)`. While the learner speaks, the teacher leans in and lifts her brows with their voice. Added to `preview/avatar.js` too (slider in the preview).
- **Softer art:** face side-shading, a chin/neck shadow and a highlight on the scarf/shirt/hoodie in all three rigs (`faceShade`, `chinShadow`/`neckShadow`, `*Shine` layers).
- **New moods and events** in `behaviors/chapter1.json`: moods `watching` and `proud`; events `learnerWriting`, `writingPassed`, `writingRetry`, `letterMastered`, `lessonResult`.
- Kotlin follows the project rules: named constants for the timings, no logic in multi-line lambdas, `quadraticTo` instead of the deprecated `quadraticBezierTo`. The maths is unchanged, so the preview still matches.
