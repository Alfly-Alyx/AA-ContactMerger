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

The application analyses contacts on the device. It does not require an online account or a cloud service to do its job. The store edition does not even request the `INTERNET` permission; the GitHub edition uses it only to look for updates.

## Project status

This is the **stable AA-1.0 release**, validated for Android 6 through Android 16.

Compatibility with Android 17 has not yet been validated.

## Two editions

| Edition | Where | Updates |
| --- | --- | --- |
| Store (`-store.apk`) | Google Play, F-Droid, Orion Store | By the store. No Internet access. |
| GitHub (`-github.apk`) | [GitHub releases](https://github.com/Alfly-Alyx/ContactMerger/releases) | By the application itself, which looks for new releases and offers to install them. |

Both have the same identifier, the same version number and the same signing key, used by no other application. Each edition installs over the other **without uninstalling**, so settings, analysis and merge history are kept, as long as the version is not older than the installed one.

- The application identifier is `io.github.alfly_alyx.contactmerger` since 1.3. Android sees 1.2 and earlier (`aa.contactmerger`) as another application: 1.3 is installed next to it, without its settings and merge history. Uninstall the old one afterwards. Contacts already merged stay merged.

See the [privacy policy](PRIVACY.md).

## Build from source

The project uses Gradle and requires:

- JDK 17
- Android SDK Platform 36
- Android Build Tools 36

Create a local `local.properties` file that points to your Android SDK, then run:

```bash
./gradlew assembleStoreDebug assembleGithubDebug
```

The generated APK is available under `app/build/outputs/apk/debug/`.

Run the unit tests (JUnit and Robolectric, under `app/src/test/java/`) with:

```bash
./gradlew testStoreDebugUnitTest testGithubDebugUnitTest
```

Every push to `main` and every pull request is built and tested by GitHub Actions (`.github/workflows/android.yml`).

> `local.properties`, SDK folders, Gradle caches, backups, and generated APKs are intentionally excluded from Git.

## Publishing a release

1. Set `versionCode` and `versionName` in `app/build.gradle`, add the changelog in `fastlane/metadata/android/*/changelogs/<versionCode>.txt`, and merge into `main`.
2. Push the matching tag (`git tag v1.3` then `git push origin v1.3`), or use **Actions > Release > Run workflow**.

The `Release` workflow (`.github/workflows/release.yml`) runs the tests, builds the APK of each edition and the App Bundle, checks their certificate, and publishes both APKs as a GitHub release. The App Bundle is kept on the run page, to upload to Play Console.

- **GitHub**: the `-github.apk` file. The built-in update only looks for that suffix.
- **Orion Store** reads the GitHub release: enter `-store` as the release keyword when submitting, otherwise it offers both files. It can still list the other one among the additional files.
- **F-Droid** rebuilds the application from the tag and, if the result is identical, distributes the `-store.apk` file of the release with its original signature. Draft metadata: [`store/f-droid/`](store/f-droid/).
- **Google Play** must sign with the ContactMerger key, **not** with a key generated by Google, otherwise switching stores would erase the data: see [`declarations.md`](store/google-play/declarations.md).

The workflow needs four repository secrets (**Settings > Secrets and variables > Actions**):

| Secret | Value |
| --- | --- |
| `PLAY_UPLOAD_KEYSTORE_BASE64` | The keystore file encoded in Base64 |
| `PLAY_UPLOAD_KEYSTORE_PASSWORD` | The keystore password |
| `PLAY_UPLOAD_KEY_ALIAS` | The key alias |
| `PLAY_UPLOAD_KEY_PASSWORD` | The key password |

## Credits and licence

- Original project and original creator: [René Treffer](https://github.com/rtreffer/ContactMerger)
- Current modernised edition: [Alfly-Alyx](https://github.com/Alfly-Alyx/ContactMerger)

ContactMerger is available under the [Apache License, Version 2.0](LICENSE.txt).
