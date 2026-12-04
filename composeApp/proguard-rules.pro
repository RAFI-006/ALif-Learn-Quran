# R8 rules for the ALIF release build.
# Most libraries (Room, Koin, Ktor, kotlinx.serialization, WorkManager, Firebase, Coil)
# ship their own consumer rules; only what they miss is listed here.

# ONNX Runtime: native code calls back into these Java classes through JNI.
-keep class ai.onnxruntime.** { *; }

# Keep line numbers for readable crash stack traces (deobfuscate with mapping.txt).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Ktor/OkHttp optional platform classes that are not on Android.
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**
