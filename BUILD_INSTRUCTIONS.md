# Build, Signing & Installation Instructions — WHAT IF

All build paths, Gradle caches, Android SDK paths, and temporary directories are configured to stay strictly on **Disk `D:`**.

---

## 1. Prerequisites (Disk `D:` Environment)

- **JDK:** Java 17+ (verified with JDK 24.0.1 compiling to `JVM_17` bytecode)
- **Android SDK:** Installed at `D:\AndroidSDK` (Platforms `android-35` / `android-36`, Build-Tools `35.0.0+`)
- **Gradle Wrapper:** Bundled `8.14.3` (`.\gradlew.bat`)
- **Environment Variables (Windows PowerShell):**
  ```powershell
  $env:GRADLE_USER_HOME  = "D:\.gradle"
  $env:ANDROID_HOME      = "D:\AndroidSDK"
  $env:ANDROID_USER_HOME = "D:\.android"
  $env:ANDROID_AVD_HOME  = "D:\.android\avd"
  $env:TEMP              = "D:\Temp"
  $env:TMP               = "D:\Temp"
  ```
- Verify `local.properties` in the project root contains:
  ```properties
  sdk.dir=D\:\\AndroidSDK
  ```
- `gradle.properties` already sets `-Djava.io.tmpdir=D:/Temp` so Gradle daemon temp files never spill onto Disk `C:`.

---

## 2. Running Unit Tests & Lint

```powershell
Set-Location "D:\AntigravityProjects\WHAT IF"
.\gradlew.bat test testDebugUnitTest :app:lintDebug --no-daemon
```

---

## 3. Building APKs

### Debug APK
```powershell
.\gradlew.bat :app:assembleDebug --no-daemon
```
Output:
- `D:\AntigravityProjects\WHAT IF\app\build\outputs\apk\debug\app-debug.apk`

### Release APK (R8 Minified + Resource Shrunk)
```powershell
.\gradlew.bat :app:assembleRelease --no-daemon
```
Output (without `keystore.properties`):
- `D:\AntigravityProjects\WHAT IF\app\build\outputs\apk\release\app-release-unsigned.apk`

Output (with `keystore.properties` configured below):
- `D:\AntigravityProjects\WHAT IF\app\build\outputs\apk\release\app-release.apk`

---

## 4. Signed Release Configuration Guidance

Never commit keystores or signing passwords to version control (`.gitignore` already excludes `keystore.properties`, `*.jks`, and `*.keystore`).

### Step 1 — Generate a Release Keystore on Disk `D:`
```powershell
New-Item -ItemType Directory -Force -Path "D:\Keys\whatif"
keytool -genkeypair -v `
  -keystore "D:\Keys\whatif\whatif-release.jks" `
  -keyalg RSA -keysize 4096 -validity 10000 `
  -alias whatif_release
```

### Step 2 — Create `D:\AntigravityProjects\WHAT IF\keystore.properties`
```properties
storeFile=D:/Keys/whatif/whatif-release.jks
storePassword=YOUR_KEYSTORE_PASSWORD
keyAlias=whatif_release
keyPassword=YOUR_KEY_PASSWORD
```

### Step 3 — Build & Verify Signature
```powershell
.\gradlew.bat :app:assembleRelease --no-daemon
& "D:\AndroidSDK\build-tools\35.0.1\apksigner.bat" verify --verbose "D:\AntigravityProjects\WHAT IF\app\build\outputs\apk\release\app-release.apk"
```

---

## 5. Installing on an Android Device or Emulator

1. Connect a physical Android 8.0+ (`API 26+`) device with USB Debugging enabled, **or** launch an AVD from `D:\.android\avd` (e.g., `xivix_pixel`):
   ```powershell
   & "D:\AndroidSDK\emulator\emulator.exe" -avd xivix_pixel
   ```
2. Verify device visibility:
   ```powershell
   & "D:\AndroidSDK\platform-tools\adb.exe" devices
   ```
3. Install the Debug APK (or signed Release APK):
   ```powershell
   & "D:\AndroidSDK\platform-tools\adb.exe" install -r "D:\AntigravityProjects\WHAT IF\app\build\outputs\apk\debug\app-debug.apk"
   ```
4. Launch the app:
   ```powershell
   & "D:\AndroidSDK\platform-tools\adb.exe" shell am start -n com.whatif.app/.MainActivity
   ```

