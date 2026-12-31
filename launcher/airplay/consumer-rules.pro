# JNI: methods are called from C by name
-keep class de.jellydroid.launcher.airplay.NativeBridge { *; }
-keep interface de.jellydroid.launcher.airplay.RaopCallbackHandler { *; }
-keep class * implements de.jellydroid.launcher.airplay.RaopCallbackHandler { *; }
