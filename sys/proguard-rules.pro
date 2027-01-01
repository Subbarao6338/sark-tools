# ProGuard / R8 rules for Sark System Tools (:sys)
# Tailored to Compose + Activity + Quick Settings Tiles + App Widgets.

-allowaccessmodification
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service
-keep public class * extends android.service.quicksettings.TileService
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.appwidget.AppWidgetProvider
-keep class sark.tools.sys.** { *; }

-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

