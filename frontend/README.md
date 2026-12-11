# Movara Android

## 1. Open the project in Android Studio

1. Install Android Studio **Panda 3 (2025.3.3 Patch 1) or newer**.
2. From the welcome screen, click **Open**. If another project is open, use **File > Open**.
3. In the folder where you cloned this repository, select **the root `settings.gradle.kts` file**.
4. Choose **Open as Project** if prompted, and trust the project.
5. Wait for the Gradle import and downloads to finish. The first import requires internet access.

Open the repository root to keep **backend**, **frontend**, and **docs** in the same window. There is one Gradle project, configured at the repository root. Its Android application module is `frontend/app`.

Build configuration is organized as follows:

- Root `settings.gradle.kts`: includes the Android module at `frontend/app`.
- Root `build.gradle.kts` and `gradle.properties`: shared build configuration.
- Root `gradle/libs.versions.toml`: dependency and plugin versions.
- Root `gradle/wrapper/` and `gradlew` / `gradlew.bat`: Gradle Wrapper, also used by Android Studio.
- `frontend/app/build.gradle.kts`: app module configuration (SDK levels, dependencies, and build types).
- `.run/Movara.run.xml`: the shared Android Studio run configuration.

`frontend/` is not a separate Gradle project. Keep the configuration files above; the app module build file is part of the root project. Folders named `.gradle/` (with a leading dot) are generated caches, not another copy of the build configuration.

If you previously opened the repository as a plain folder or linked frontend separately, first choose **File > Close Project**, then open the root settings file as described above.

In the left file pane, select **Project** from the dropdown above the file tree to see the whole repository. The **Android** view only shows Android-related content.

## 2. Install the Android SDK (first time)

1. Open **Tools > SDK Manager**.
2. Under **SDK Platforms**, install **Android SDK Platform 37.0**.
3. Under **SDK Tools**, install **Android SDK Build-Tools 36.0.0**, **Android SDK Platform-Tools**, and **Android Emulator**.
4. Click **Apply**, accept the licenses, and wait for installation to finish.
5. Under **Settings > Build, Execution, Deployment > Build Tools > Gradle**, use Android Studio's bundled JDK as the **Gradle JDK**.

Android Studio stores your SDK path in the ignored `local.properties` file. No user account or TMDB API key is required.

## 3. How the app reaches TMDB

Movara reads movie metadata from [TMDB](https://www.themoviedb.org/) through the
TMDB proxy in `backend/`, a Cloudflare Worker that adds the API key and forwards
requests. The key is stored only in Cloudflare, so no build of the app contains
it, and you do not need a key of your own. Image requests go directly to TMDB.

| Build type | Proxy |
| --- | --- |
| `debug`, `staging` | `movara-tmdb-proxy-staging` |
| `release` | `movara-tmdb-proxy-production` |

The build exposes the proxy address to the app as `BuildConfig.TMDB_BASE_URL`. Running, deploying and configuring the proxy is described in `backend/README.md`.

Movie images come from `image.tmdb.org`, which needs no key, so they do not go through the proxy.

You can check that the staging proxy and TMDB answer, without starting the app:

```
./gradlew :app:testDebugUnitTest -PrunLiveTmdbTests --tests "*TmdbApiServiceLiveTest"
```

These tests call the real API and need internet access. They only run when you ask for them
with `-PrunLiveTmdbTests` (a build server can use a `RUN_LIVE_TMDB_TESTS` environment
variable instead); otherwise they are skipped. A plain `./gradlew test` therefore never
depends on the network or on the proxy being up. The rest of the test suite never touches
the network either.

Rules for keys and secrets:

- `local.properties` is listed in the repository's `.gitignore`. **Do not remove that line and do not force-add the file.** The same applies to `*.jks` and `*.keystore` signing files.
- Never paste a key into a source file, a test, a commit message, a pull request, or a screenshot.

## 4. Create and start an emulator

Create a virtual phone once:

1. Open **Tools > Device Manager**.
2. Click **+ / Create Virtual Device**.
3. Choose a phone such as **Pixel 6** and click **Next**.
4. Select a stable **API 37** system image and download it if necessary. Use the architecture recommended for your computer.
5. Click **Next > Finish**.

Start the virtual phone:

1. In **Device Manager**, click **▶** beside your virtual phone.
2. Wait until the phone finishes booting and displays its home screen.
3. Leave the emulator running.

On later runs, reuse the existing virtual phone.

## 5. Build, install, and open Movara

1. In Android Studio's **main top toolbar**, find the **run configuration dropdown**. Select **Movara**, the shared Android App configuration included in this repository.
2. In the **device selector** in the same toolbar, select your running Pixel emulator. The emulator tab in the Running Devices panel is a display, not the run configuration selector.
3. Click the main toolbar's green **▶ Run** button, or choose **Run > Run 'Movara'**.
4. Wait for the build and installation. Movara opens on the emulator and displays **Welcome to Movara**.

For everyday use: **open the project → start the emulator → select Movara and the emulator → click Run**.

If the configuration is missing or its module list is empty, the Android project has not imported successfully. Check the Gradle import error in the Build output before creating another run configuration.

## 6. Build variants

The app module has three build types. Everyday development uses **debug**. **staging** is the build the team installs and tests; **release** is what a shipped build would be.

| Build type | Application id | App name | Debuggable | HTTP logging | Shrinking | Signed with |
|---|---|---|---|---|---|---|
| `debug` | `ee.movara.app` | Movara | yes | on | off | debug keystore |
| `staging` | `ee.movara.app.staging` | Movara (Staging) | yes | on | **on** | debug keystore |
| `release` | `ee.movara.app` | Movara | no | off | on | release keystore |

`staging` has its own application id, so it installs next to a release build on the same device instead of replacing it. Its version name ends in `-staging`.

**Staging has shrinking enabled, but does not fully validate release R8 behavior.** It sets `isMinifyEnabled = true` and `isShrinkResources = true` while retaining `isDebuggable = true` for logging and debugger access. This exercises shrinking, but obfuscation and code optimization are limited in a debuggable build. Test a non-debuggable **release** build to verify full optimization, obfuscation and keep-rule requirements. Do not assume staging stack traces are obfuscated; obfuscated release traces need the matching `frontend/app/build/outputs/mapping/release/mapping.txt`. Use a **debug** build for Compose tooling and debugging without shrinking.

Build them from the command line:

```
./gradlew :app:assembleDebug
./gradlew :app:assembleStaging
./gradlew :app:assembleRelease
```

The packages appear under `frontend/app/build/outputs/apk/<build type>/`. In Android Studio, switch between build types in **Build > Select Build Variant**.

Code can branch on the current variant through `BuildConfig.ENABLE_HTTP_LOGGING`, which is `true` for debug and staging and `false` for release. Use that flag instead of checking `BuildConfig.DEBUG` when deciding whether to attach the OkHttp logging interceptor, so staging logs too.

### Signing a release build

The release keystore is **never committed**. `*.jks` and `*.keystore` are listed in `.gitignore`. Keep the file outside the repository and point at it from `local.properties`:

```properties
RELEASE_KEYSTORE_PATH=C:/path/to/movara-release.jks
RELEASE_KEYSTORE_PASSWORD=...
RELEASE_KEY_ALIAS=movara
RELEASE_KEY_PASSWORD=...
```

Use forward slashes even on Windows. `local.properties` is read with `java.util.Properties`, which treats `\` as an escape character. A relative path is resolved against the repository root. A build server can supply the same four values as environment variables instead.

If **none** of the four values are set, the release variant still builds but comes out as `app-release-unsigned.apk` and cannot be installed on a device. The build prints a warning saying so. That is the normal case for everyone who is not preparing a shared build.

If **some** are set and some are not, or the path does not point at a file, the release build **fails** with a message naming the problem. A half-configured keystore means somebody wanted a signed build, so the build stops rather than handing back an unsigned package that looks finished.

Only the person preparing a shared build needs the keystore. Everyone else can ignore this section; debug and staging are signed with the local debug keystore that Android Studio manages for you.

## 7. Enable automatic Compose UI updates

1. Open **File > Settings > Editor > Live Edit**. On macOS, Settings is under the **Android Studio** menu.
2. Enable **Live Edit** and choose **Automatic**.
3. Click **Run 'Movara'** to deploy the app through Android Studio.
4. Edit an existing Compose function body in Android Studio. Supported UI changes appear automatically in the emulator.

Live Edit requires API 30 or newer; the API 37 emulator meets this requirement. Adding functions, changing function signatures, or changing build configuration requires clicking **Run** again.

## Security audit (#123)

See [the release security and permissions audit](../docs/security-audit.md) for the
reviewed configuration, findings, verification results and remaining operational
checks. All app variants explicitly deny cleartext HTTP through
`res/xml/network_security_config.xml`. Local JVM MockWebServer tests are unaffected;
using the local Worker from an installed app requires a deliberate debug-only
network configuration rather than weakening the shared policy.

## Crash reporting (#49)

The release recheck for issue #124, including build identity and Firebase evidence,
is recorded in [Crashlytics verification](../docs/crashlytics-verification-124.md).

Firebase project `movara-a9a67` contains two Android registrations:

| Build | Package | Firebase app ID | Reporting |
| --- | --- | --- | --- |
| `staging` | `ee.movara.app.staging` | `1:72438534184:android:ba9274df1f20f455f9e51d` | enabled |
| `release` | `ee.movara.app` | `1:72438534184:android:ca3f5e5d9acbca3df9e51d` | enabled |
| `debug` | `ee.movara.app` | shares the package name only | no Firebase SDK |

The SDK is a dependency of staging and release only. Its Firebase initializer starts
Crashlytics automatically; there is no initialization call in an Activity or ViewModel.
The manifest's `firebase_crashlytics_collection_enabled` value is true in those
variants and false in debug. Google Analytics is not included.

### Configuration and team access

`frontend/app/google-services.json` was generated by Firebase, and contains client
entries for both registrations. The Google services plugin selects the entry matching
the variant's application ID. The file is committed so a fresh checkout and CI build
without a Firebase login. Its Firebase API key and app/project IDs are public client
configuration, not a TMDB key, password or service-account credential.

To view reports or refresh configuration, ask a project administrator to add your
Google account in **Firebase Console > Project settings > Users and permissions**.
Then authenticate from an interactive terminal:

```sh
npx -y firebase-tools@latest login
npx -y firebase-tools@latest apps:list ANDROID --project movara-a9a67
npx -y firebase-tools@latest apps:sdkconfig ANDROID 1:72438534184:android:ba9274df1f20f455f9e51d --project movara-a9a67
```

The last command prints the generated configuration. Save the JSON content as
`frontend/app/google-services.json`, keeping the exact filename and both client
entries. Never replace it with a service-account JSON file or commit login tokens.
The existing Firebase apps can be reused; do not create duplicate registrations.

### Mapping uploads and CI

Normal staging/release builds upload their R8 mapping automatically. Keep uploads
enabled for every build distributed to testers or users:

```sh
./gradlew :app:assembleStaging
./gradlew :app:assembleRelease
```

Release signing still follows section 6. Decoding a report requires the mapping
from the exact build that crashed, not a later rebuild with the same version name.
Retain `frontend/app/build/outputs/mapping/<variant>/mapping.txt` with each shared
build. Staging remains debuggable, so its R8 behavior is not identical to release.

For verification-only builds, skip network uploads with
`-PuploadCrashlyticsMapping=false`. The GitHub build check sets this property and
needs no Firebase secrets or CLI login. The property controls build-time mapping
uploads only: it does not disable runtime reporting. Do not distribute these
verification APKs as the validated release/test build.

### Verify reporting before closing #49

1. Build staging with mapping uploads enabled and install it on a device/emulator.
2. Temporarily add an explicit test-crash action that throws a
   `RuntimeException("Movara Crashlytics staging test")` on the main thread.
   Run without an attached debugger and trigger it once.
3. Reopen the app from its launcher icon with internet access so the SDK can send
   the previous crash. In the Firebase Console, open **Crashlytics** and select
   **Movara Staging**. Confirm package/version, the test message, and readable
   source locations; attach a screenshot to the PR.
4. Repeat with a signed, non-debuggable release test build and **Movara Release**
   to verify release deobfuscation. Use the existing release-signing configuration.
5. Remove the temporary crash action and rebuild with mapping uploads enabled
   before sharing or merging. Verify debug has no Crashlytics dependency with
   `./gradlew :app:dependencies --configuration debugRuntimeClasspath`.

Reports may take a few minutes to appear. If a report is missing after five minutes,
follow [Firebase's test-crash troubleshooting](https://firebase.google.com/docs/crashlytics/android/test-implementation).
Record the console verification separately from automated build/test results; a
successful build does not prove that a crash reached Firebase. Backend error
monitoring is a separate task.

### Verification recorded on 2026-11-15

Manual checks ran on the Pixel 6 Android 14 emulator. Firebase Console screenshots
confirmed both `Movara Crashlytics staging test #49` (version `1.0-staging (1)`)
and `Movara release mapping check #49` (version `1.0 (1)`). The release report
restored `MainActivity.releaseMappingVerificationCrash` and source line numbers
from an obfuscated `ln1.onClick` device stack trace. Attach these screenshots to
the PR.

The release test APK was non-debuggable and signed with the local Android debug
key through process-scoped `RELEASE_*` variables; it was a local verification
package. The successful mapping-check build used `--no-configuration-cache` for
diagnosis. This does not establish the cause of the earlier obfuscated report,
and no persistent cache setting was changed. Normal staging/release mapping
upload tasks also completed successfully.

All temporary crash actions were removed. The temporary release app was removed
from the emulator, and the clean staging app remains installed. Local builds of
all three variants and the existing unit tests passed; check the GitHub Actions
result after pushing the PR branch.

## Troubleshooting

- **Backend is missing from the sidebar:** switch its dropdown from **Android** to **Project** and expand the repository root.
- **No Movara configuration / no modules / Cannot obtain the package:** close the project and reopen the repository root's `settings.gradle.kts` as an Android Gradle project. Wait for import to finish and inspect any import errors. Open the root project; `frontend/` only contains the app module and is not a separate project.
- **No target device:** start your virtual phone in Device Manager and wait for its home screen.
- **Emulator fails to boot:** use the virtual device's menu in Device Manager and choose **Cold Boot**.
- **Build fails:** inspect the first relevant error in the **Build** tool window.
- **No movies load:** run the live tests from section 3. A `500` with `The proxy is not configured.` means the proxy has no `TMDB_API_KEY` secret; a `401` means TMDB rejected the key. Both are fixed in Cloudflare, not in the app; see `backend/README.md`.
- **`The release build is not signed` / you only get `app-release-unsigned.apk`:** none of the four `RELEASE_*` values are set. See section 6. Debug and staging builds do not need them, so this is expected unless you are preparing a shared build.
- **`Release signing is incomplete` or `no keystore was found at …`:** some of the four values are set and some are not, or the path does not point at a file. The message names the resolved path and which values are blank. Note that a Windows path must use forward slashes — `local.properties` is read with `java.util.Properties`, which treats `\` as an escape character, so `C:\keys\movara.jks` silently becomes `C:keysmovara.jks`.
- **Release build crashes where debug or staging works:** staging enables shrinking but remains debuggable, so it does not exercise full release optimization and obfuscation. Reproduce the crash in a non-debuggable release build and inspect its stack trace using the matching mapping file. If a missing R8 keep rule is the cause, add a targeted rule to `frontend/app/proguard-rules.pro` and document which library needs it.

## Image loading

Movie images use the shared TmdbImage component and an application-wide
Coil ImageLoader with crossfade enabled.

Cards and rows use w342, Spotlight uses w500, and Movie Details
uses w780 for its hero image, falling back between backdrop and poster paths.
Genre tiles share the same loading and error rendering with bundled artwork.

Missing or failed images show a dark placeholder with a movie icon.
The disk cache stores up to 100 MiB of images. Previously loaded images
can appear offline while they remain cached. Movie metadata is not
stored by this image cache. Font copyright and license notices are bundled in
`res/raw/ofl_barlow_condensed.txt` and `res/raw/ofl_inter.txt`; `res/raw/keep.xml`
keeps both notices in staging and release packages when resources are shrunk.

### Automated image tests

Run the URL model tests and the existing unit suite with
`./gradlew :app:testDebugUnitTest :app:lintDebug`.
`TmdbImageModelTest` covers null/blank paths, trimming, relative paths,
absolute URLs, and the w342/w500/w780 sizes.

With an Android device or emulator connected, run:

```sh
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=ee.movara.app.ui.components.MovieImageTest,ee.movara.app.ui.components.MovieImageCacheTest
```

The five UI tests cover missing paths without starting requests, malformed
URLs, loading failures, model changes between error/loading/success, and an
old request completing after the model changes. Controlled Coil interceptors
hold requests in loading until each test releases them.

The cache test uses the application's 100 MiB disk cache, real PNG decoding,
and a controlled OkHttp transport. Memory caching is disabled. It verifies
that the second request succeeds from disk without invoking the transport,
which fails any subsequent network call. These tests need no TMDB key or
external image server.


## Error and offline states (#43)

Movara monitors connectivity using AndroidNetworkMonitor.

When the device has no validated internet connection, an
offline banner appears at the top of the app. The banner
disappears when connectivity is restored.

Search, Selected Genre, Movie Details and Home display
appropriate error messages and retry actions when requests
fail. Retry actions repeat the relevant failed operation.

Home preserves successful recommendation results when
individual recommendation sources fail. Its retry mechanism
re-fetches only failed sources if the recommendation inputs
have not changed.

Previously cached TMDB data may remain available offline.
My Movies uses the local Room database and continues
working without an internet connection.

### Manual testing

1. Launch Movara with internet access.
2. Save movies to Liked, Watch Later and Watched.
3. Enable airplane mode and disable Wi-Fi.
4. Verify that the offline banner appears without covering
   the system status bar or application content.
5. Verify that My Movies remains usable.
6. Open Search, Selected Genre and Movie Details using
   uncached requests. Verify error messages and retry actions.
7. Restore connectivity and verify that retries succeed.
8. Verify that the offline banner disappears.

### Automated tests

Run:

    ./gradlew :app:testDebugUnitTest
    ./gradlew :app:connectedDebugAndroidTest

Repository tests cover network errors, unavailable or
corrupt caches, invalid responses and database failures.
ViewModel tests cover error recovery and retry behaviour.
Home tests additionally verify targeted recommendation retries.
## My Movies (#37)

My Movies observes the shared Room list snapshot, with the newest additions first.
Each tab shows its count and keeps its own scroll position. Tapping a row opens
Movie Details; the info button opens About. Watch Later rows offer Mark Watched
and Remove. Mark Watched atomically moves the film out of Watch Later, and removing
a film offers Undo in the shared snackbar. Pending writes disable both row actions.
Empty lists, loading and local storage failures have separate views; storage
failures offer Try again. Lists and their actions work without internet. Posters
use the image cache when available and a placeholder otherwise.

On an emulator or connected device, run the screen and Room checks with:

```sh
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=ee.movara.app.ui.movies.SavedMoviesScreenTest,ee.movara.app.data.repository.MovieRepositoryRoomTest
```

The screen tests cover counts and tab switching, two columns at medium width,
marking watched, removing without opening details, disabled pending actions,
empty/loading/error views, About and selected-tab restoration. For a manual check,
save films from Movie Details, then reopen My Movies in airplane mode. Verify the
list order, Watch Later actions and Undo, and that opening a film and returning
preserves the tab and scroll position. Repeat at 700 dp width and with larger text.

## Local storage and database migration (#115)

The storage checks use the existing JUnit4 and coroutines test setup. DataStore
tests run on the JVM with real temporary files and Okio storage, including on
Windows. Room tests run against Android SQLite on a device or emulator. Network
responses in the Room repository tests come from a fake API; no TMDB access is
needed.

| Requirement | Automated coverage |
| --- | --- |
| Saved movies persist | `MovaraDatabaseTest` closes and reopens a file-backed database twice, checking all three lists, shared memberships, updated metadata, nullable fields and deleted entries. |
| Preferences and onboarding persist | `DataStoreMovieTasteRepositoryTest` recreates the store from the same file for completed and skipped onboarding, and for edited preferences with a removed rating limit. |
| Migration 1 → 2 preserves data | `MovieRepositoryRoomTest.migrationFromExportedVersionOnePreservesAllSavedLists` creates v1 from the committed schema, inserts six rows, runs the production migration and lets Room validate v2. It checks every saved field and list order, writes to the new cache, then reopens v2 and checks both saved movies and cache. |
| Storage failures preserve consistency | Room tests inject SQLite trigger failures to verify transaction rollback, failed deletion without data loss, and successful retry. DataStore tests check invalid stored values and a truncated protobuf file without silently resetting or overwriting the data. |

Run the focused DataStore checks from the repository root:

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "ee.movara.app.data.repository.DataStoreMovieTasteRepositoryTest"
```

With a booted Android device or emulator, run the focused Room checks:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=ee.movara.app.data.local.MovaraDatabaseTest,ee.movara.app.data.repository.MovieRepositoryRoomTest"
```

Run the complete local unit suite and compile the Android test APK with:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

### Process restart check

Closing and reopening storage verifies disk persistence, but does not itself kill
the application process. Check the actual app restart separately:

1. On a test installation, complete onboarding with recognisable genre, favourite
   movie and rating selections.
2. Save films in Liked, Watch Later and Watched. Put one film in both Liked and
   Watched, then remove a different film and note the resulting lists and counts.
3. Force-stop the app using Android Settings or
   `adb shell am force-stop ee.movara.app`, then open it from the launcher.
4. Verify onboarding is not shown, saved films and counts match, removed films
   remain absent, and editing preferences shows the saved selections.
5. Remove the rating limit, save the edited preferences, and repeat the restart.
   Verify the old rating does not return.
6. For the skipped-onboarding path, use a separate fresh test installation, skip
   onboarding, restart and verify onboarding is not shown again.

Use `ee.movara.app.staging` instead for the staging variant. Do not clear app
data or uninstall between persistence checks: both operations intentionally
remove local data. Record automated results and process restart results
separately.

### Verification recorded on 2026-11-30

Automated checks passed:

- The focused DataStore suite, including edited preferences after reopening,
  unknown onboarding status and a truncated file that remains unchanged.
- The complete local debug unit suite and Android test APK compilation:
  `:app:testDebugUnitTest :app:assembleDebugAndroidTest`.
- All 11 focused Room tests on the Pixel 6 emulator running Android 14, including
  the production migration from the exported v1 schema and SQLite failure tests.

The manual process restart check used the debug app and
`adb shell am force-stop ee.movara.app` followed by launching MainActivity.
Application data was not cleared between checks:

- Skipping onboarding survived a process restart without showing onboarding again.
- After opening Your taste, Action, Inception and a 7+ minimum rating were saved.
  Following subsequent process restarts, the editor still showed all three values
  and onboarding did not reappear.
- Minority Report persisted in Liked and The Darkest Minds persisted in Watch
  Later, with counts of 1, 1 and 0 for Liked, Watch Later and Watched.
- Marking The Darkest Minds as watched survived another restart: it appeared in
  Watched, Minority Report remained in Liked and Watch Later stayed empty. Counts
  were 1, 0 and 1.
- Changing the rating to No minimum survived another restart. Action and Inception
  remained selected, and the old 7+ limit was not restored.

Shared memberships and explicit saved-row deletion across reopening are covered
by the automated Room checks. The manual run used the skip-then-edit path;
first-launch completion is covered by the DataStore tests. No production code,
database schema, dependencies or Gradle configuration changes were needed.
