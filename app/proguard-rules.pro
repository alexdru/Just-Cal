# JNI resolves these Java types and constructors by fixed names.
# ORT 1.23.2 and OpenCV 4.12.0 AARs do not supply consumer keep rules.
# Required ORT rule: https://onnxruntime.ai/docs/build/android.html#note-proguard-rules-for-r8-minimization-android-app-builds-to-work
-keep class ai.onnxruntime.** { *; }
-keep class org.opencv.core.CvException { public <init>(java.lang.String); }

# LiteRT-LM 0.20.0 does not ship consumer rules. JNI resolves configuration getters,
# constructors and streaming callbacks by name. Match the upstream packaging fix:
# https://github.com/google-ai-edge/LiteRT-LM/commit/66941630eff35db579aaee19acefa433341c6886
-keep class com.google.ai.edge.litertlm.* { *; }

# Guava uses this optional annotation for Objective-C translation.
-dontwarn com.google.j2objc.annotations.RetainedWith
