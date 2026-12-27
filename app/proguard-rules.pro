# Keep Kotlinx Serialization models & generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.syd.qcpocket.data.model.**$$serializer { *; }
-keepclassmembers class com.syd.qcpocket.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.syd.qcpocket.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.syd.qcpocket.data.model.** { *; }
