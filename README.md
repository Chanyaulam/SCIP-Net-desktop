# SCIP-Net-desktop
A desktop SCP browser meant to make users feel like an actual Foundation researcher.

## Android

The `android` project provides a SCIPNet OS-style home screen for Android phones
and tablets, with SCP Database, Research Terminal, Research Notes, Case Archive,
and Settings apps. The home screen also links to Google Play, Google, ChatGPT,
and Meta AI/Muse when installed; Other App lists the device's other launchable
apps. App names are read locally and are not sent to a server. Android package
visibility is enabled for this launcher feature. It runs inside Android; it does
not replace the device's OS. Open the project in Android Studio by selecting
the `android` folder.
To build a debug APK from a machine with Android SDK and Gradle installed, run:

```powershell
cd android
.\gradlew.bat assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.
The existing Electron app remains the desktop version.
