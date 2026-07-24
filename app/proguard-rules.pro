# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Programme\Android\sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

-dontwarn androidx.window.extensions.**
-dontwarn androidx.window.sidecar.**

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}
-keepattributes LineNumberTable,SourceFile
-renamesourcefileattribute SourceFile

# Fix for VerifyError: Verifier rejected class ... copy-cat1 type=Undefined
-keep class de.hambuch.voronoiapp.algo.** { *; }
-keep class de.hambuch.voronoiapp.geometry.** { *; }
-keepclassmembers class de.hambuch.voronoiapp.algo.** { *; }
-keepclassmembers class de.hambuch.voronoiapp.geometry.** { *; }

# Disable optimizations for the core algorithms to avoid invalid bytecode generation
-optimizations !code/allocation/variable
