-keepattributes *Annotation*
-keepclassmembers class ** {
    @org.greenrobot.eventbus.Subscribe <methods>;
}
-keep class com.google.gson.** { *; }
-keep class retrofit2.** { *; }
