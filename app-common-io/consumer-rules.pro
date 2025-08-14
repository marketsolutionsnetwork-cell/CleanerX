-keep class android.content.pm.IPackageDataObserver { *; }

-keepclassmembers class com.cleanerx.app.common.root.service.RootServiceConnection$Stub$Proxy {
  *;
}
-keepclassmembers class com.cleanerx.app.common.adb.AdbServiceConnection** {
  *;
}