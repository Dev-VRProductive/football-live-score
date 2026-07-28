# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.football.model.** { *; }
-keep class com.football.score.database.model.** { *; }
-keep class androidx.room.** { *; }
-keep class androidx.sqlite.** { *; }
-keep class * implements androidx.room.RoomDatabase
-keep interface * extends androidx.room.Dao
-keep class * implements androidx.room.TypeConverter
-keep public class * extends androidx.room.Entity
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <methods>;
}

# Keep Firebase classes
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Keep Crashlytics internal models
-keepattributes *Annotation*
-keep class com.google.firebase.crashlytics.** { *; }
-dontwarn com.google.firebase.crashlytics.**
-keep class com.football.common.extensions.**

-keep class com.football.score.**.navigation.** { *; }


-keep class com.google.android.gms.ads.**{*;}
-keep class com.google.android.libraries.ads.mobile.sdk.**{*;}
-keep public class com.google.ads.* {
    public *;
}
-keep class com.google.android.gms.ads.identifier.AdvertisingIdClient
-keep class com.google.android.gms.ads.identifier.AdvertisingIdClient{
     public *;
}
-keep class com.google.android.gms.ads.identifier.AdvertisingIdClient$Info{
     public *;
}
-keep public class com.google.android.gms.**
-dontwarn com.google.android.gms.**

-keep public class com.google.android.gms.common.internal.safeparcel.SafeParcelable {
    public static final *** NULL;
}
-keepnames class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

-keep class androidx.work.Worker { *; }
-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.CoroutineWorker
-keepclassmembers class * extends androidx.work.Worker {
    public <init>(...);
}
-keep class dagger.hilt.** { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class **_HiltModules_* { *; }

-keep class com.facebook.ads.**{ *; }
-keep interface com.facebook.ads.**{ *; }

-keep class com.facebook.infer.annotation.**{ *; }
-keep interface com.facebook.infer.annotation.**{ *; }

-dontwarn com.facebook.infer.annotation.**

# Unity Ads
-keep class com.unity3d.ads.** { *; }
-keep interface com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-keep interface com.unity3d.services.** { *; }
-dontwarn com.unity3d.services.**
-dontwarn com.unity3d.ads.**

