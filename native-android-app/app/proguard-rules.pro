# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Gson serialization classes
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.casinotracker.native_app.model.** { *; }
