# Embedded LSPosed hook rules (zero root calls in app)
-dontwarn de.robv.android.xposed.**
-keep class com.ctsnext.app.xposed.** { *; }
-keep class com.ctsnext.app.NativeContextualSearchActivity { *; }
