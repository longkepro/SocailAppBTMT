# ==============================================================================
# R8 / ProGuard Production Rules - SocialApp Android
# ==============================================================================

# --- General Java / Annotations / Generics ---
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# --- Domain Models, Network DTOs, Realtime DTOs, Room Entities ---
-keep class com.socialapp.android.core.model.** { *; }
-keep class com.socialapp.android.core.network.dto.** { *; }
-keep class com.socialapp.android.core.realtime.dto.** { *; }
-keep class com.socialapp.android.core.database.entity.** { *; }

# --- Retrofit 2 ---
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep interface com.socialapp.android.core.network.api.** { *; }
-dontwarn retrofit2.**

# --- Gson ---
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-dontwarn com.google.gson.**

# --- OkHttp / Okio ---
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# --- Pusher Java Client ---
-keep class com.pusher.client.** { *; }
-dontwarn com.pusher.client.**
-dontwarn org.java_websocket.**
-dontwarn org.slf4j.**

# --- Jsoup (HTML Sanitizer for Rich Post Content) ---
-keep public class org.jsoup.** { public *; }
-dontwarn org.jsoup.**

# --- Glide ---
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
    <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
    *** rewind();
}
-dontwarn com.bumptech.glide.**

# --- AndroidX Room & ViewBinding ---
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * implements androidx.viewbinding.ViewBinding { *; }
