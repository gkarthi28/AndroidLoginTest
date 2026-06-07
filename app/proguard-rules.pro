# Project-specific ProGuard rules

# Keep BuildConfig fields
-keep class com.example.myapplication.BuildConfig { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.coroutines.android.HandlerContext$HandlerPost {
    *** run();
}

# AndroidX Security (EncryptedSharedPreferences)
-keep class androidx.security.crypto.** { *; }

# DataStore
-keep class androidx.datastore.** { *; }

# Compose rules (General)
-keep class androidx.compose.ui.platform.** { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
