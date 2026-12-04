# iosApp

The Xcode project file can't be hand-written reliably. Create it once:

1. Generate a fresh Compose Multiplatform project (Android + iOS, shared UI) with the
   KMP wizard (kmp.jetbrains.com) or Android Studio's "Kotlin Multiplatform" template,
   using **project name `Alif`** and **package `com.alif.app`**.
2. Copy its `iosApp/` folder (with `iosApp.xcodeproj`) here. Keep `iOSApp.swift` and
   `ContentView.swift` from this folder (they call `MainViewControllerKt.MainViewController()`).
3. Add to `iosApp/Info.plist`: `NSMicrophoneUsageDescription` = "Noor listens to your pronunciation. Audio never leaves your phone."
4. Add ONNX Runtime for iOS (see `docs/IOS_ONNX.md`).
