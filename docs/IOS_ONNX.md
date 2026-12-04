# iOS: ONNX Runtime + microphone (TODO)

Android already runs the model (`androidMain/.../OnnxPhonemeModel.kt`). iOS needs two pieces:

## 1. ONNX Runtime
Recommended route (simplest): **Swift implementation injected into Kotlin**.
1. Add `onnxruntime-objc` to `iosApp` (CocoaPods `pod 'onnxruntime-objc'` or the SPM package).
2. In Kotlin, keep `PhonemeModel` as the interface. In Swift, write `class SwiftOnnxPhonemeModel: PhonemeModel`
   (Kotlin interfaces are visible to Swift) using `ORTSession` with input `"wav"` float32 `[samples]`,
   output `"probs"` `[1, frames, vocab]`.
3. Pass it to Kotlin at startup (e.g. `MainViewController(model: ...)` → `initKoin { modules(module { single<PhonemeModel> { model } }) }`)
   and drop `IosOnnxPhonemeModel` from `platformModule`.

Alternative: Kotlin/Native cinterop via the CocoaPods Gradle plugin (more Gradle setup, no Swift class).

## 2. Microphone
`IosAudioRecorder`: `AVAudioSession` (category `.record`), `AVAudioEngine` input tap, resample to
16 kHz mono float, same voice-activity rules as `AndroidAudioRecorder`. Add
`NSMicrophoneUsageDescription` to `Info.plist`.

## Check
Score the same clips on iOS and Android; results must match `ml/testdata/letter_scorer.csv`.
