# ProGuard/R8 Rules for FootKick App
# For more details, see: http://developer.android.com/guide/developing/tools/proguard.html

# 1. Debugging & Attribute Retention
-keepattributes SourceFile,LineNumberTable,Signature,*Annotation*

# 2. Type-Safe Compose Navigation Routes & Deep Linking
# Keeps the class names and fields of route classes so that Compose Navigation
# can successfully map query parameters from deep link URIs to properties.
# Allows utility extension functions in com.football.common.extensions to be optimized.
-keep class com.football.common.extensions.*Route {
    <fields>;
}

# 3. Parcelable CREATORs
-keepnames class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# 4. Firestore Properties Mapping
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <methods>;
}

# 5. (removed) Unity Ads keep rules used to live here, duplicating what
# unity-ads-4.20.0.aar's own bundled proguard.txt already declares (identical
# blanket keeps for com.unity3d.ads.** / com.unity3d.services.**). AGP merges
# the AAR's consumer rules regardless of what this file says, so the app's copy
# was dead weight — removing it doesn't change what ships, only what's declared here.

# 6. Performance Optimization: Strip Logs in Release Build
# Completely removes verbose and debug logging calls.
-assumenosideeffects class timber.log.Timber {
    public static *** v(...);
    public static *** d(...);
}

# 7. Firebase & Google Play Services Keep Rules
# Prevents R8 from stripping/obfuscating Firebase and GMS classes used for IPC and reflection.
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

-keep public class com.google.android.gms.common.internal.safeparcel.SafeParcelable {
    public static final *** NULL;
}

# 8. WorkManager Workers
# Keeps class names of background workers so WorkManager can instantiate them by name.
-keep class * extends androidx.work.ListenableWorker { *; }

# 9. Install Referrer Keep Rules
# Required for campaign download and source attribution tracking.
-keep public class com.android.installreferrer.** { *; }

# 10. AndroidX Credentials (Google Sign-In via Credential Manager)
# Prevents R8 from stripping Play Services Auth components dynamically loaded by Credential Manager.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }

# 11. Google Mobile Ads & GMA Next-Gen SDK Keep Rules
# Keeps legacy AdMob, Next-Gen GMA SDK, and mediation classes required for dynamic client-side loading.
-keep class com.google.android.libraries.ads.mobile.sdk.** { *; }
-dontwarn com.google.android.libraries.ads.mobile.sdk.**

-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

-keep class com.google.ads.** { *; }
-dontwarn com.google.ads.**

# 12. Core Models & Database Entity Keeps
# Prevents R8 from obfuscating properties that are mapped to Room columns and Firestore fields.
-keep class com.football.model.** { *; }
-keep class com.football.score.database.model.** { *; }

# 13. Navigation & Screen Parameters Keeps
# Keeps the navigation configurations and serializable classes passed between screens.
-keep class com.football.score.**.navigation.** { *; }
