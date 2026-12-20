# ============================================================================
# Noor Quran — R8 / ProGuard Rules for Optimized Release Builds
# ============================================================================

# Preserve source file & line numbers for clean crash diagnostics
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations

# ============================================================================
# 1. App Data Models, Quran.com / Quran Foundation API DTOs, Audio & Reader
# ============================================================================
-keep class com.example.model.** { *; }
-keep class com.example.audio.** { *; }
-keep class com.example.data.local.** { *; }
-keep class com.example.data.repository.** { *; }
-keep class com.example.ui.reader.TafsirBook { *; }
-keep class com.example.ui.reader.TranslationBook { *; }
-keep class com.example.ui.reader.QariDropdownEntry { *; }
-keep class com.example.ui.reader.ReaderTextLanguage { *; }
-keep class com.example.ui.reader.ReaderUiState { *; }

# Keep Kotlin enums used for API mapping, Room converters, and theme/script preferences
-keepclassmembers enum com.example.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ============================================================================
# 2. Room Database Entities, DAOs, and Generated Implementations
# ============================================================================
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep @androidx.room.Database class * { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase_Impl { *; }
-keep class * implements androidx.room.RoomOpenHelper$Delegate { *; }
-keep class **_Impl { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
    @androidx.room.* <fields>;
}

# ============================================================================
# 3. Retrofit 2, OkHttp 3 & Okio
# ============================================================================
-keepattributes Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-if interface * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1>
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# ============================================================================
# 4. Moshi & Kotlin Reflection / Codegen Adapters
# ============================================================================
-keepclasseswithmembers class * {
    @com.squareup.moshi.* <methods>;
    @com.squareup.moshi.* <fields>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class * extends com.squareup.moshi.JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
    public <init>(com.squareup.moshi.Moshi, java.lang.reflect.Type[]);
}
-keep class com.squareup.moshi.** { *; }
-keep class kotlin.Metadata { *; }
-dontwarn com.squareup.moshi.**

# ============================================================================
# 5. Gson (Safe Compatibility Rules)
# ============================================================================
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-dontwarn com.google.gson.**

# ============================================================================
# 6. Kotlinx Serialization (Safe Compatibility Rules)
# ============================================================================
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-dontwarn kotlinx.serialization.**

# ============================================================================
# 7. Jetpack Compose, Navigation, Lifecycle & Coroutines
# ============================================================================
-keep class androidx.compose.runtime.** { *; }
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ============================================================================
# 8. Firebase / Android Media & Audio Runtime Safety
# ============================================================================
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.recaptcha.**
