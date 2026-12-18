# ProGuard rules for DonGian
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.dongian.app.domain.model.**$$serializer { *; }
-keepclassmembers class com.dongian.app.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.dongian.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
