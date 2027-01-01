# ProGuard / R8 rules for Sark System Tools (:sys)
# Minimal rules tailored to Compose + Activity without unused app-module libraries.

# Aggressive R8 optimizations
-repackageclasses
-allowaccessmodification
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
