# Pocket Arcade (Android)

Tic-tac-toe, Block puzzle and Snake in an old Nokia-style LCD look. The games are plain HTML, CSS and JavaScript in `www/`, packaged as an Android app with [Capacitor](https://capacitorjs.com). It works fully offline; fonts are bundled.

- App name: Pocket Arcade
- Package id: `com.pocketarcade.minigames` (change it in `capacitor.config.json` before your first release, see below)
- Portrait only, Android 5.1 (API 22) and newer
- Android back button: goes back to the menu, then exits
- Ads (Google AdMob): App Open, bottom banner, interstitial between games. Details in `ADS.md`

## Option A: get the APK without installing anything (GitHub)

1. Create a new GitHub repository and upload everything in this folder (keep the `.github` folder).
2. Open the repository's **Actions** tab, choose **Build APK**, press **Run workflow**. It also runs on every push.
3. When it finishes (a few minutes), open the run. Under **Artifacts** you get:
   - **pocket-arcade-release-apk**: the real app with your live ads (this is the one to share or publish)
   - **pocket-arcade-debug-apk**: shows Google test ads only, for testing
   - **pocket-arcade-release-aab**: the bundle format the Play Store asks for
   Unzip the download to get the `.apk`.
4. Copy the APK to your phone and open it. Allow "install unknown apps" if Android asks.

## Option B: Android Studio

1. Install [Android Studio](https://developer.android.com/studio) and [Node.js](https://nodejs.org) 18 or newer.
2. In this folder run:
   ```
   npm install
   npx cap sync android
   npx cap open android
   ```
3. Wait for Gradle to finish syncing, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The file is at `android/app/build/outputs/apk/debug/app-debug.apk`.

## Option C: command line only

You need JDK 17 and the Android SDK (set `ANDROID_HOME`).

```
npm install
npm run apk
```

The debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. For the release build see `ADS.md` (it needs a keystore).

## Changing the games

Edit `www/index.html`, then run `npx cap sync android` and build again. To test in a desktop browser first, open `www/index.html` directly or run `npx serve www`.

## Release build (Play Store or sharing a signed APK)

The debug APK is fine for your own phone. For a signed release:

1. Optional: use your own package id (for example `com.yourname.pocketarcade`). Change it in `capacitor.config.json` and in `android/app/build.gradle` (`namespace` and `applicationId`), move `MainActivity.java` to the matching folder under `android/app/src/main/java/`, update its `package` line and the two id lines in `android/app/src/main/res/values/strings.xml`. Skip this if you only install the app on your own devices.
2. Create a keystore once and keep it safe:
   ```
   keytool -genkey -v -keystore pocket-arcade.keystore -alias pocketarcade -keyalg RSA -keysize 2048 -validity 10000
   ```
3. In Android Studio use **Build > Generate Signed Bundle / APK**, or sign the release build with your keystore in `android/app/build.gradle`.

## What is where

| Path | Purpose |
| --- | --- |
| `www/index.html` | The whole app: menu, three games, styles, scripts |
| `www/fonts/` | Bundled pixel fonts (Press Start 2P, VT323) |
| `capacitor.config.json` | App name, id, colours |
| `android/` | Native Android project (open this folder in Android Studio) |
| `.github/workflows/build-apk.yml` | Cloud build that produces the APK |

Scores and settings are stored on the phone with `localStorage`, so they stay between sessions.
