# Embedded LSPosed hook rules (zero root calls in app)
-dontwarn de.robv.android.xposed.**
-keep class com.akslabs.circletosearch.xposed.** { *; }
-keep class com.akslabs.circletosearch.NativeContextualSearchActivity { *; }
