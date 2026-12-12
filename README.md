# FindBack

A native offline Android object journal. Save a local photo, name and place, then ask
“Where did I last put my calculator?” Fast Find ranks words in names, aliases, tags,
descriptions, notes and places. It shows the latest saved evidence for each candidate.
Matching an old note still opens the most recent sighting with earlier records below.
Search does not inspect image contents or interpret date filters.

## Build

Use JDK 17, Android SDK Platform 37.0, Build Tools 36.0.0 and Platform Tools.
Set ANDROID_HOME or put sdk.dir in local.properties. Open this directory in Android
Studio or run each command from here. The first build and Robolectric test need
network access for development dependencies. The installed app requires none.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew connectedDebugAndroidTest
```

The last command needs an authorized Android 8.0+ phone or emulator. Use an English
test device with local photos. Install app/build/outputs/apk/debug/app-debug.apk
with Android Studio or adb install -r. This is a debug build for evaluation.

## Milestone 1

- AndroidX ViewModel drives a single Compose activity. Room v1 stores objects and
  immutable sightings. Keep exported schemas and add tested migrations for upgrades.
  Never fall back to destructive migration.
- CameraX requests access only on Camera. Import uses the system Photo Picker or
  Android's document fallback. Select local images for airplane mode. Photos are
  downsampled to at most 2048 pixels on the long edge and re-encoded as JPEG.
  Rotation and center crop edit a private draft. Unfinished drafts may be lost
  when Android kills the process.
- A unique private file belongs to each sighting. A failed insert removes its file.
  Foreign keys cascade on deletion and startup reconciles orphan files. Deleting
  an object removes its entire history, leaving the source image alone.
- No account, network, GPS, background service, AI inference or alerts. Priority
  is metadata only. Standard app-private files and Room are not separately encrypted.
  Android backup is disabled. Device transfer behavior can vary by manufacturer.
  Clearing app storage removes all local records.
- Future integrations are contracts in domain/Capabilities.kt only.

## Device acceptance

1. In airplane mode deny Camera, import a local image, save Black Calculator at
   Bedroom / Bookshelf, force-stop the app, reopen and ask the question above.
2. Grant Camera, add a sighting at School / Desk and check that the old label and
   photo remain in history. Edit aliases and priority, then relaunch.
3. Save Black Bag with note “SOG sticker beside it”. Search for “bag with SOG sticker”,
   “black” and an unknown item. Verify candidates and the empty result.
4. Confirm deletion and check that the gallery, history and owned photos are gone.
   Repeat with the camera unavailable, a corrupt image and limited storage.

See FindBack_Codex_Handoff.md for the full acceptance criteria. The copied BTX
guides are reference material under the FindBack scope in AGENTS.md.

## GitHub Actions

[Build APK](https://github.com/deathuseless/FindBack/actions/workflows/build.yml)
runs on pushes to main and can be started manually for a selected branch.
Download **FindBack-debug** from a successful run and extract the APK.
Test and lint reports are under **FindBack-reports**. Artifacts expire after 14 days.
CI uses a temporary debug signing key. Updating an existing installation may fail
if its signature differs. Uninstalling erases the local journal.

## Material 3 Expressive

Material 3 1.5.0 provides the app theme, expressive motion, emphasized type,
segmented gallery items, connected priority buttons and wavy progress indicators.
The theme uses expressive light colors or the dark scheme based on system settings.
Only the onboarding brand mark opts into the experimental MaterialShapes API.
Compile SDK 37 is required by Material 3. The app retains min SDK 26 and target
SDK 35 while Android 16 and 17 behavior changes await device testing.
