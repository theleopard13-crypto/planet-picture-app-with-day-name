# Planet Day

An Android app and home-screen widget that shows the planet of the day in a grey
ring, with the day's name at the bottom.

![All seven days, a short widget and the app screen](preview.png)

| Sunday | Monday | Tuesday | Wednesday | Thursday | Friday | Saturday |
|---|---|---|---|---|---|---|
| Sun | Moon | Mars | Mercury | Jupiter | Venus | Saturn |

The widget changes at local midnight, with an hourly check as a backup. It works
offline and needs no permissions. Android 8 (API 26) or newer.

## Install

**[Download PlanetDay.apk](https://github.com/theleopard13-crypto/planet-picture-app-with-day-name/releases/latest/download/PlanetDay.apk)**
(latest release)

Open the file on your phone and allow installing from unknown sources if asked.
Then open the app and tap **Add to Home screen** to place the widget.

## Build

Needs JDK 17 or newer and the Android SDK (platform 35).

    ./gradlew assembleDebug            # installable APK for testing
    ./gradlew testReleaseUnitTest      # tests; previews go to app/build/previews

## Signed release

Put your key in `app/` and create `keystore.properties` in the project root. Both
are ignored by git; never commit them.

    storeFile=your-key.jks
    storePassword=...
    keyAlias=...
    keyPassword=...

Then run `./gradlew assembleRelease`. Without that file the release APK is unsigned.
Android only installs an update over an existing app if both use the same key.
