# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep BLE classes
-keep class com.example.blescan.** { *; }

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
