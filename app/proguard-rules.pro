# R8 keep rules for Cinema Glass (com.cinemaglass.launcher)
-keep class com.cinemaglass.launcher.MainActivity { *; }
-keep class com.cinemaglass.launcher.service.HomeOverrideAccessibilityService { *; }
-keep class com.cinemaglass.launcher.service.CinemaGlassDreamService { *; }
-keep class androidx.core.content.FileProvider { *; }
-keep class com.cinemaglass.launcher.model.** { *; }
-keep class androidx.tvprovider.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
