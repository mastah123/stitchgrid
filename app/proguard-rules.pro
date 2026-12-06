# kotlinx.serialization: keep generated serializers for our models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class com.example.stitchgrid.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.stitchgrid.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.stitchgrid.**$$serializer { *; }
