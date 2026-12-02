# Keep line numbers for useful Crashlytics stack traces.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Gson reads/writes these encrypted JSON field names across app versions.
-keepclassmembers,allowoptimization class com.anuragkanojiya.myhealthpassport.feature.health.domain.model.UserHealthData {
    <fields>;
}

# WorkManager persists worker class names and loads workers by name after process
# recreation. Keep this worker's name; its constructor is referenced by Hilt.
-keepnames class com.anuragkanojiya.myhealthpassport.feature.ai.data.worker.GeminiWorker

# Strip routine debug logging, but retain warnings and errors.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}