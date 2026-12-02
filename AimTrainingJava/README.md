# Aim Training Java (Android)

A self-contained offline aim-practice simulator. It does not read or modify other apps, inspect game memory, inject code, or control third-party games.

## Open and build
1. Install Android Studio (current stable) and Android SDK Platform 35.
2. Open the `AimTrainingJava` folder in Android Studio.
3. Allow Gradle sync. Use JDK 17 if prompted.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Controls
- Aim Assist: visual reticle-follow simulation only.
- Headshot Only: scores only taps on the target's head marker.
- Smoothness: changes visual reticle interpolation.
- Practice FOV: changes the on-screen practice radius.
- Tap the moving target to score a hit.
