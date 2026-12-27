# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.mashforge.**$$serializer { *; }
-keepclassmembers class com.northfield.mashforge.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.mashforge.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room
-keep class * extends androidx.room.RoomDatabase {
    void <init>();
}
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Firestore & Auth
-keepattributes Signature
-keepclassmembers class com.northfield.mashforge.data.cloud.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Jetpack Glance
-keep class * extends androidx.glance.appwidget.GlanceAppWidget {
    <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    <init>();
}
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    <init>();
}
