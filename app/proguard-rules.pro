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

# 3. (removed) Parcelable CREATOR keep: proguard-android-optimize.txt already declares it.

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
# Both blanket `-keep .** { *; }` wildcards were removed here (r8-analyzer flagged them as the
# #1 and #2 largest keep rules in the whole app — 11.2% and 7.2% of the codebase respectively).
# Every Firebase/GMS artifact this app depends on (analytics, crashlytics, firestore, config,
# messaging, installations, appcheck-playintegrity) has shipped its own bundled consumer
# proguard rules for years — that's Firebase's own official guidance for why manual blanket
# keeps like these are unnecessary. `-dontwarn` is kept as a harmless warning suppressor (it
# retains nothing, it just quiets missing-reference build warnings from optional code paths
# these libraries reference but don't require at runtime).
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Narrow, specific keep — NOT a package wildcard — for a known R8 corner case: GMS's
# SafeParcelable serialization reflectively reads this static NULL sentinel field.
-keep public class com.google.android.gms.common.internal.safeparcel.SafeParcelable {
    public static final *** NULL;
}

# 8-11. Blanket keeps for WorkManager workers, Install Referrer, Credential Manager and the legacy
# gms.ads / com.google.ads packages were removed: each library ships its own narrower consumer
# rules, and play-services-ads isn't a dependency. The next-gen ads SDK keep below must stay —
# without it, release builds never request rewarded ads (verified on device; its bundled rules
# aren't enough).
-keep class com.google.android.libraries.ads.mobile.sdk.** { *; }
-dontwarn com.google.android.libraries.ads.mobile.sdk.**
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.ads.**

# 12. Core Models & Database Entity Keeps
# `-keep class com.football.model.** { *; }` was removed here (r8-analyzer: 4.1-4.4% of the
# codebase, 14961 items — the largest first-party rule in the app). Audited every class in that
# package: the network-response models are all @Serializable and already protected by
# kotlinx-serialization-json's own bundled consumer rules (the `-if @kotlinx.serialization...`
# rules elsewhere in the merged config); the handful that aren't (AppConfiguration, AppSetting,
# AdUnit/AdMediator, DateHeader, the *Nav UI convenience classes, etc.) are either constructed
# in-memory, mapped from an already-protected Room entity, or never round-tripped through
# reflection at all. No Gson, no Parcelable, no manual reflection touches this package.
# com.football.score.database.model.** members stay — Firestore's toObject() (favorites restore)
# maps document keys to these fields/getters/setters by name. Class names aren't needed, so
# -keepclassmembers lets R8 rename the classes and drop unused ones.
-keepclassmembers class com.football.score.database.model.** { *; }

# 13. Navigation & Screen Parameters Keeps
# `-keep class com.football.score.**.navigation.** { *; }` was removed here (r8-analyzer: 0.1%,
# 442 items) for the same reason: every actual Route class in every feature module's .navigation
# package (MatchRoute, LeagueRoute, NewsRoute, SettingRoute, VideoHubRoute, FavoriteRoute, etc.)
# is @Serializable and already covered by kotlinx-serialization's bundled rules — required for
# Compose Navigation's type-safe routes to work at all. This rule's only other effect was keeping
# the NavGraphBuilder extension functions living in the same packages, which are called directly
# by compiled bytecode, not reflection, and never needed protection.
