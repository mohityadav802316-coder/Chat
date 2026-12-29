# Mohit Music

**Mohit Music** is a modular Android music-player project by **Mohityadav**, built with Kotlin, Jetpack Compose and AndroidX Media3.

## Included functionality

- Dark Compose app shell with Home, Search, Library and Settings navigation.
- Local audio file selection through Android Storage Access Framework.
- Media3 ExoPlayer playback service with MediaSession, system media notification and lock-screen transport controls.
- YouTube Data API v3 public search for videos, channels and playlists.
- In-app YouTube embedded playback for video and playlist results through YouTube's IFrame player.
- Remote thumbnails in search results.
- Provider-neutral `Track` model and separate `core`, `data`, `music-engine` and `youtube-connector` modules.
- Room saved-track DAO foundation.
- GitHub Actions workflows for debug build, tests/lint and release artifacts; release signing is optional through GitHub Secrets.

## YouTube behavior and limits

YouTube search uses the official YouTube Data API v3. Videos and playlists can be opened in the official embedded player inside the app. Channel results open the channel page using the installed YouTube app or browser.

The separately uploaded NewPipe Extractor package was reviewed but is **not integrated**. It requires a compatible host Downloader implementation and carries GPL-3.0-or-later licensing obligations. More importantly, this project does not harvest YouTube media stream URLs or detach YouTube audio for background playback. YouTube playback remains inside YouTube's embedded player. The independent Media3 engine is for local audio and direct audio URLs the user is authorized to play. No DRM, paywall, login, age, region or other access control is bypassed.

YouTube may show ads or restrict playback. API quota, regional availability and YouTube's current policies apply.

## Project modules

- `app/`: Android application and Compose UI.
- `core/`: provider-neutral track model.
- `data/`: Room persistence foundation.
- `music-engine/`: Media3 playback service and session.
- `youtube-connector/`: official YouTube Data API metadata client.

## Requirements

- Android Studio with Android SDK Platform 35.
- JDK 17.
- Gradle 8.13.
- Android 8.0 / API 26 or newer.
- Internet access for dependency resolution and YouTube search.

## Configure YouTube API

1. In Google Cloud Console, create/select a project and enable **YouTube Data API v3**.
2. Create an API key and restrict it to the YouTube Data API.
3. Add `YOUTUBE_API_KEY=your_key` to the project's untracked `local.properties`, or set the `YOUTUBE_API_KEY` environment variable.
4. For GitHub Actions, add a repository secret named `YOUTUBE_API_KEY`.

An API key packaged in a client application can be extracted. Restrict it in Google Cloud, monitor quota, and use a backend proxy if stronger key protection is required. Never commit API keys.

## Build

Open the `Mohit-Music` repository root in Android Studio and sync Gradle. Then run:

```bash
gradle --no-daemon testDebugUnitTest lintDebug assembleDebug
```

The debug APK is normally produced at `app/build/outputs/apk/debug/app-debug.apk`.

**Build verification status:** this delivered archive has not been compiled in this environment. The environment has JDK 21 but no Android SDK, no installed Gradle distribution and no network DNS. The genuine Gradle wrapper JAR could not be fetched, so `gradlew` is present but cannot run until the official Gradle 8.13 wrapper JAR is restored. See `BUILD_ENVIRONMENT_NOTE.md`. Do not treat the project as build-verified until Android Studio or CI completes the build and tests successfully.

## GitHub Actions

- `.github/workflows/android-build.yml`: builds the debug APK on push, pull request or manual dispatch and uploads it.
- `.github/workflows/android-test.yml`: runs unit tests and Android lint, then uploads reports.
- `.github/workflows/android-release.yml`: builds release APK and AAB on manual dispatch or `v*` tag and uploads artifacts. Without signing secrets, outputs are unsigned.

For signed releases, add these repository secrets:

- `ANDROID_KEYSTORE_BASE64`: base64-encoded release keystore.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: signing key alias.
- `ANDROID_KEY_PASSWORD`: key password.

The Gradle release build reads signing values from environment variables. Never commit keystores or passwords. A signed release is produced only when all signing secrets are correctly configured.

## Upload to GitHub

1. Extract the ZIP.
2. Create an empty GitHub repository named `Mohit-Music`.
3. Open a terminal in the folder containing `settings.gradle.kts` and run:

```bash
git init
git add .
git commit -m "Initial Mohit Music project"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/Mohit-Music.git
git push -u origin main
```

4. Open the repository's **Actions** tab to view build and test runs and download artifacts.

## Known incomplete areas

This is a working project foundation, not a fully finished commercial music service. Playlist CRUD UI, persistent queue and repeat/shuffle controls, download manager, channel-update notifications, complete history/favorites screens, robust artwork caching, comprehensive tests and device QA are not implemented yet. These are not represented as completed features.

## Add another audio provider

Create a provider adapter in its own module and map permitted media to the shared `Track` model. Pass only authorized playable URIs to the Music Engine. The engine should not depend on provider-specific APIs.

## License

Project code is licensed under Apache-2.0; see `LICENSE`. Third-party dependencies retain their own licenses; see `NOTICE` and the relevant upstream license texts.
