# kotlinx.serialization: keep the generated serializers for the Wrapped data model.
-keepclassmembers class com.mobilawy.wrapped.** {
    *** Companion;
}
-keepclasseswithmembers class com.mobilawy.wrapped.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mobilawy.wrapped.**$$serializer { *; }
