-addopens java.base/java.lang=ALL-UNNAMED
-addopens java.base/java.util=ALL-UNNAMED
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-dontnote org.apache.commons.compress.**

-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

-keepclassmembers class * {
    @com.google.gson.annotations.Expose <fields>;
}

-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

-keep class com.vaultic.data.model.** { *; }
-keep class com.vaultic.data.datasource.ocr.** { *; }
