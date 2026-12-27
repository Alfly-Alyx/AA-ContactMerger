# ContactMerger

<p align="center">
  <img src="app/src/main/res/drawable/icon.png" alt="ContactMerger icon" width="128" />
</p>

<p align="center">
  <strong>Find duplicate contacts, review them with confidence, and merge them on your terms.</strong>
</p>

ContactMerger is a lightweight Android application that analyses the device contact list to identify likely duplicates. It gives you a clear list to review before merging anything, so your address book stays tidy without losing control over your data.

## A project with a story

The original ContactMerger application was created by [René Treffer](https://github.com/rtreffer) and published as [ContactMerger](https://github.com/rtreffer/ContactMerger).

This repository continues that work. It modernises the original application for current Android devices while preserving its straightforward purpose: helping people clean up duplicate contacts locally, simply, and respectfully.

The current refreshed edition is maintained by [Alfly-Alyx](https://github.com/Alfly-Alyx).

## AA-1.0

AA-1.0 is the first stable release of the modernised edition. It brings a clearer welcome screen, French progress messages, and a refined analysis experience.

- **Android 6 to Android 16 support** — minimum API level 23, target API level 36.
- **System language support** — key messages follow the language selected on the device.
- **Light and dark themes** — the interface automatically follows the Android system theme.
- **Clearer analysis flow** — an always-available analysis button and more reliable progress handling.
- **Merge history** — review past merge actions and return easily to the main screen.
- **A renewed About page** — credits the original author, explains the project’s evolution, and shows the installed version.
- **A friendlier clean result** — when no duplicates are found, the app confirms it with its icon and name.

## How it works

1. Open the application and grant contact permission.
2. Tap **Analyze now** to index the contact list locally.
3. Review the suggested duplicate groups.
4. Choose the contacts to merge, or keep them separate.
5. Consult the merge history if you need to review previous actions.

The application analyses contacts on the device. It does not require an online account or a cloud service to do its job. Its only network access is the update check described below.

## Project status

This is the **stable AA-1.0 release**, validated for Android 6 through Android 16.

Compatibility with Android 17 has not yet been validated.

## Two editions

Both editions share the same code and the same application ID (`aa.contactmerger`). They differ only in how they are updated:

| | `github` | `play` |
| --- | --- | --- |
| Distribution | APK in the GitHub releases | Google Play |
| Updates | By the application itself, see [Updates](#updates) | By Google Play |
| Network access | Update check only | None (no `INTERNET` permission) |
| Android backup of the application data | Default | Disabled |

### Switching between editions

On Android 9 and later, both editions are signed with the same key, so each one installs over the other **without uninstalling**: settings, analysis and merge history are kept.

- From GitHub to Google Play: update to version 1.2 or later first (1.1 only has the former key), then tap **Update** in Google Play.
- From Google Play to GitHub: install the APK of a release **newer** than the installed version. Android refuses to go back to an older or equal one.
- On Android 6 to 8, Android cannot change signing keys: switching still requires uninstalling, which erases the data.

See the [privacy policy](PRIVACY.md).

## Build from source

The project uses Gradle and requires:

- JDK 17
- Android SDK Platform 36
- Android Build Tools 36

Create a local `local.properties` file that points to your Android SDK, then run:

```bash
./gradlew assembleGithubDebug
```

The generated APK is available under `app/build/outputs/apk/github/debug/`.

Run the unit tests (JUnit and Robolectric, under `app/src/test*/java/`) with:

```bash
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest
```

Every push to `main` and every pull request is built and tested by GitHub Actions (`.github/workflows/android.yml`).

> `local.properties`, SDK folders, Gradle caches, backups, and generated APKs are intentionally excluded from Git.

## Updates

This section applies to the GitHub edition. The application checks the latest [GitHub release](https://github.com/Alfly-Alyx/AA-ContactMerger/releases/latest) each time it is opened, at most once an hour, and on demand from the menu (**Check for updates**). When a newer version is available, it shows the release notes and, if you accept, downloads the APK and asks Android to install it.

- This is the only network access of the application: contacts never leave the device.
- Android only installs the update if its key is the one of the installed version, or its declared successor.
- The first time, Android asks you to allow ContactMerger to install unknown apps, then to confirm the installation. On Android 12 and later, the next updates may be installed without that confirmation.

### Publishing a release

The `Release` workflow (`.github/workflows/release.yml`) runs the tests, builds and signs the APK, checks its certificates, then publishes it as a GitHub release. Start it either by pushing a tag (`git tag v1.1` then `git push origin v1.1`), or from **Actions > Release > Run workflow** with the version number (`1.1`). The version name becomes `AA-1.1` and the version code is computed from the number.

The APK is signed by `signing/sign-github-apk.sh` with two keys: the one of version 1.1 for Android 6 to 8, and the key shared with the Google Play edition for Android 9 and later. `signing/lineage` is the proof that the second key succeeds the first; it holds public certificates only.

The workflow needs the four `PLAY_UPLOAD_*` secrets described below, and four secrets for the key of version 1.1 (**Settings > Secrets and variables > Actions**):

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | The keystore file encoded in Base64 |
| `ANDROID_KEYSTORE_PASSWORD` | The keystore password |
| `ANDROID_KEY_ALIAS` | The key alias |
| `ANDROID_KEY_PASSWORD` | The key password |

### Building the Google Play bundle

The `Google Play bundle` workflow (`.github/workflows/play.yml`) runs the tests and builds the signed App Bundle (`.aab`). Start it from **Actions > Google Play bundle > Run workflow** with the version number. It publishes nothing: download the bundle from the run page, then upload it to Play Console. Store texts and declarations are in [`store/google-play/`](store/google-play/).

The bundle is signed with the key shared by both editions. Google Play must sign the application with that same key, **not** with a key generated by Google, otherwise switching editions would erase the data: see the steps in [`declarations.md`](store/google-play/declarations.md). The workflow needs four repository secrets: `PLAY_UPLOAD_KEYSTORE_BASE64`, `PLAY_UPLOAD_KEYSTORE_PASSWORD`, `PLAY_UPLOAD_KEY_ALIAS` and `PLAY_UPLOAD_KEY_PASSWORD`.

## Credits and licence

- Original project and original creator: [René Treffer](https://github.com/rtreffer/ContactMerger)
- Current modernised edition: [Alfly-Alyx](https://github.com/Alfly-Alyx/AA-ContactMerger)

ContactMerger is available under the [Apache License, Version 2.0](LICENSE.txt).
