# ─── JARVIS / PersonalAIBot R8 / ProGuard Rules ──────────────────────────────

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.skyliner2008.jarvis.**$$serializer { *; }
-keepclassmembers class com.skyliner2008.jarvis.** { *** Companion; }
-keepclasseswithmembers class com.skyliner2008.jarvis.** { kotlinx.serialization.KSerializer serializer(...); }

# Godot 4.7 Remote Engine & App Plugin (instantiated by reflection from manifest meta-data)
-keep class org.godotengine.** { *; }
-keep class com.skyliner2008.jarvis.avatar.AvatarGodotPlugin { *; }
-keep class com.skyliner2008.jarvis.avatar.AvatarLinkService { *; }

# ONNX Runtime & MediaPipe & ML Kit JNI callbacks
-keep class ai.onnxruntime.** { *; }
-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.mediapipe.proto.CalculatorProfileProto$CalculatorProfile
-dontwarn com.google.mediapipe.proto.GraphTemplateProto$CalculatorGraphTemplate
-keep class com.google.mlkit.** { *; }

# SQLDelight
-keep class app.cash.sqldelight.** { *; }
-keep class com.skyliner2008.jarvis.db.** { *; }

# Ktor / OkHttp / Coroutines
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
-dontwarn kotlinx.atomicfu.**
-dontwarn okhttp3.**
-dontwarn okio.**
-keepclassmembers class * extends kotlinx.coroutines.CoroutineDispatcher { *; }

# WebView JS bridge annotations if any
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
