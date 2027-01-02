# Keep Room entities, DAOs, database implementations, and enum converters intact
-keep class com.example.babytracker.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep backup model & preference enums intact for safe JSON encoding/decoding
-keep class com.example.babytracker.data.backup.** { *; }
-keep class com.example.babytracker.data.prefs.BabyProfile { *; }
-keep enum com.example.babytracker.data.prefs.ThemeMode { *; }
-keep enum com.example.babytracker.data.local.FeedType { *; }
-keep enum com.example.babytracker.data.local.BreastSide { *; }
-keep enum com.example.babytracker.data.local.DiaperType { *; }

# Keep enum values()/valueOf() for reflection safety
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Hilt / Dagger generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-dontwarn dagger.hilt.**
