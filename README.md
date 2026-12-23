# SCIP-Net-desktop
A desktop SCP browser meant to make users feel like an actual Foundation researcher.

## Android

The `android` project provides a touch-friendly SCIPNet terminal for Android phones
and tablets. It can be opened in Android Studio by selecting the `android` folder.
To build a debug APK from a machine with Android SDK and Gradle installed, run:

```powershell
cd android
.\gradlew.bat assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.
The existing Electron app remains the desktop version.
