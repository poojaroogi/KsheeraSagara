# Ksheera-Sagara Android Project Notes

This folder is now a Kotlin Android project for the Ksheera-Sagara dairy farm management app.

## Build

Use the PowerShell launcher on this Windows machine:

```powershell
.\gradlew.ps1 testDebugUnitTest assembleDebug
```

The debug APK is generated at:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Install

Connect an Android phone with USB debugging enabled or start an emulator, then run:

```powershell
C:\Android\adb.exe install -r app\build\outputs\apk\debug\app-debug.apk
```

## Note

The official Gradle wrapper generated `gradle/wrapper/gradle-wrapper.jar` and `gradle/wrapper/gradle-wrapper.properties`, but writing `gradlew.bat` is blocked by the current OneDrive folder permissions. The included `gradlew.ps1` works on this machine and uses the clean local Gradle 8.11.1 extraction.
