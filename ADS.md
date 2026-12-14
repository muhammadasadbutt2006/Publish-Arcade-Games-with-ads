# Ads in Pocket Arcade (Google AdMob)

AdMob app ID: `ca-app-pub-5402259589427112~9799784491` (set in `android/app/src/main/AndroidManifest.xml`)

| Ad | Ad unit ID | Where it is |
| --- | --- | --- |
| App Open | `ca-app-pub-5402259589427112/4727100414` | `PocketArcadeApp.java` (native) |
| Banner | `ca-app-pub-5402259589427112/6846318091` | `www/ads.js` |
| Interstitial | `ca-app-pub-5402259589427112/4016653975` | `www/ads.js` |

## When ads appear

- **App Open:** when the player comes back to the app from the background, and once right after launch if the ad is ready within 8 seconds. Never twice within 30 seconds, never over another ad.
- **Banner:** a small adaptive banner at the bottom of every screen. The page keeps extra space under the buttons so taps do not land on it by mistake.
- **Interstitial:** this app has no downloads, so it comes between games. It is offered only when the player taps **Play again** or **New round**, after 3 finished Snake or Block puzzle games (5 Tic-tac-toe rounds) and at least 90 seconds after the last full-screen ad. It never pops up while someone is playing. To change this, edit `EVERY` and `MIN_GAP_MS` at the top of `www/ads.js`.
- **Consent:** on first launch the Google consent message (UMP) is shown where the law requires it (EEA, UK). Until consent is settled no ad is requested. Set up the message in AdMob under Privacy and messaging.

## Test ads and live ads

- **Debug build** (`app-debug.apk`, or Run in Android Studio): Google's test ads only. Safe to tap.
- **Release build** (`app-release.apk` / `.aab`): your real ads. **Do not tap your own live ads**, that can get the AdMob account limited. To test on your own phone use the debug build, or add your phone as a test device in AdMob (Settings > Test devices).

The switch is automatic: the app checks whether it was built as debug or release.

## Building the release APK

The GitHub workflow already builds it. Without any setup it signs with a throw-away key, which is fine for installing on your own phone but not for the Play Store, and the key changes every run (an update then needs an uninstall first).

For the Play Store, make one keystore and keep it forever:

```
keytool -genkey -v -keystore pocket-arcade.keystore -alias pocketarcade -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 pocket-arcade.keystore    # copy this output
```

In the GitHub repository go to Settings > Secrets and variables > Actions and add four secrets: `KEYSTORE_BASE64` (the output above), `KEYSTORE_PASSWORD`, `KEY_ALIAS` (`pocketarcade`), `KEY_PASSWORD`. The next run signs with your key.

Locally the same works with environment variables: set `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`, then `cd android && ./gradlew assembleRelease`.

## Before you publish

- AdMob needs the app linked to its Play Store listing once it is published. New or unpublished apps can get little or no ad fill at first. That is normal.
- Add a privacy policy URL to the Play listing and mention AdMob in it. Answer the Play "Data safety" form for advertising.
- Policies: https://support.google.com/admob/answer/6128543
