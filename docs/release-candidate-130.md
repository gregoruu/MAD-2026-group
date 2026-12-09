# Signed release candidate (#130)

**Issue:** [Build Signed Release Candidate APK/AAB](https://github.com/gregoruu/MAD-2026-group/issues/130)

**Date:** 2026-12-09

**Branch:** `chore/130-build-signed-release-candidate`

**Source baseline:** `9ce5e0b32c80f6b124b2d6174d6562c868d07ef5`

**Status:** A signed, production-configured APK is available for course testing and submission. The final build, mapping upload, APK signature, packaged metadata and archive integrity checks passed. Installation and device smoke testing remain separate checks; no device was connected during this verification.

## Release configuration and evidence

| Setting | Release value | Verification |
| --- | --- | --- |
| Application ID | `ee.movara.app` | Final APK analyzed with Android CLI and AAPT2 |
| Version name / code | `1.0` / `1` | Final APK analyzed with Android CLI and AAPT2 |
| Minimum / target SDK | `26` / `37` | Final APK manifest inspected with AAPT2 |
| TMDB base URL | `https://movara-tmdb-proxy-production.movara.workers.dev/` | Release Gradle configuration and existing release security unit tests |
| Debuggable | `false` | Release security unit tests; final manifest has no `android:debuggable` attribute, so Android's default is false |
| HTTP logging | `false` | Existing release security unit test checks constants and an actual mocked HTTP request emits no HTTP logs |
| R8 / resource shrinking | Both enabled | Final `minifyReleaseWithR8` and resource optimization tasks succeeded; nonempty mapping archived |
| Crashlytics collection | Enabled | Final APK manifest contains `firebase_crashlytics_collection_enabled=true` |
| Crashlytics mapping upload | Enabled | Final `uploadCrashlyticsMappingFileRelease` task succeeded |

`proguard-rules.pro` preserves `SourceFile` and `LineNumberTable` for decoded crash reports. Tracked application code and the version were unchanged for this task. The pre-existing untracked `gradle/gradle-daemon-jvm.properties` was retained and was present during both builds.

## Signing identity

The contributor created and locally configured a new key for the course release. The project's existing Gradle signing configuration loaded it successfully. `git check-ignore -- local.properties` confirmed that the local signing configuration is ignored. No password value was displayed or copied into this report.

The final APK passed Android SDK Build-Tools 36.0.0 `apksigner verify --verbose --print-certs`, exit code 0:

| Property | Result |
| --- | --- |
| Verification | `Verifies` |
| Signature scheme | APK Signature Scheme v2 verified |
| Signers | 1 |
| Key | RSA, 2048 bits |
| Certificate SHA-256 | `6dbdbf06451128173b1de525b1675385eb6b6dd7958ca0a8eee5eab910d0e920` |

Retain this keystore and its passwords securely, with a backup, for later course releases. An existing `ee.movara.app` installation signed with another key generally must be uninstalled before this APK can be installed, losing that installation's local data. The separate `ee.movara.app.staging` installation can remain. See [Android's signing documentation](https://developer.android.com/studio/publish/app-signing).

The existing [signing guide](../frontend/README.md#signing-a-release-build) documents the four `RELEASE_KEYSTORE_*` / `RELEASE_KEY_*` settings. They belong in the ignored root `local.properties` or environment variables. Use Java properties escaping and forward slashes in property-file paths.

## Build and verification results

Preparation command, from the repository root:

```powershell
.\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease -PuploadCrashlyticsMapping=false --console=plain
```

Passed on 2026-12-09, exit code 0: `BUILD SUCCESSFUL in 1m 59s` (67 actionable tasks: 25 executed, 42 up-to-date). Release unit tests, release lint, R8 and resource optimization completed successfully. Live TMDB tests were not enabled. This earlier verification package was unsigned and mapping upload was disabled; it is not the final candidate.

After the contributor configured the new key, the final command was:

```powershell
.\gradlew.bat :app:assembleRelease --console=plain
```

Passed, exit code 0: `BUILD SUCCESSFUL in 57s` (58 actionable tasks: 20 executed, 38 up-to-date). `checkReleaseSigning`, `validateSigningRelease`, `minifyReleaseWithR8`, resource optimization, package creation and `uploadCrashlyticsMappingFileRelease` succeeded. The final command kept mapping upload enabled, as required for distributed builds. The application source was the same as in the preparation checks; signing and upload configuration changed locally.

Post-build commands:

```powershell
android analyze --analysis=basic --format=json frontend/app/build/outputs/apk/release/app-release.apk
& 'D:/Android/Sdk/build-tools/36.0.0/apksigner.bat' verify --verbose --print-certs frontend/app/build/outputs/apk/release/app-release.apk
& 'D:/Android/Sdk/build-tools/36.0.0/aapt2.exe' dump xmltree frontend/app/build/outputs/apk/release/app-release.apk --file AndroidManifest.xml
adb devices -l
```

Android CLI, signature verification and manifest analysis succeeded. `adb devices -l` returned no connected devices. The IDE file tools exclude the generated build directory; APK metadata was therefore inspected using the Android binary analysis tools above. Generated text reports and mapping contents were not read through the excluded file tools.

## Final artifacts and retention

Build outputs:

- APK: `frontend/app/build/outputs/apk/release/app-release.apk`
- Matching R8 mapping: `frontend/app/build/outputs/mapping/release/mapping.txt`

The exact pair was archived outside the repository at:

```text
D:/Android/Movara-releases/Movara-1.0-1-20261209T152620Z.zip
```

Archive creation time in the filename is **2026-12-09 15:26:20 UTC** (17:26:20 Europe/Tallinn). It contains exactly `app-release.apk` and `mapping.txt`. Both ZIP entries were independently hashed from their decompressed streams; each hash matched its original build output. Later builds or `clean` cannot overwrite this archive. Keep a separate backup of this archive and the signing key.

| File | Bytes | SHA-256 |
| --- | --- | --- |
| `app-release.apk` | 3,351,573 | `EF7A74B7961973A388A067766112D07A546451788004F5373314881C6CAA23CC` |
| `mapping.txt` | 47,292,970 | `943AB8ACC0C35A8BCD6EB825D792ED59BF859E3BBD055A47494CFC59425EF24A` |
| Release ZIP | — | `EC1203D6EC0A79262624FDB807D7EDBCD47DB86102437FEC49920500D90AF327` |

Use the archived APK for handoff. Do not rebuild and substitute a new APK while retaining the old mapping; a crash report requires the mapping from the exact distributed build. The course artifact is an APK; #130 allows APK or AAB, and no AAB was needed for direct installation.

## Device handoff and limitations

1. Install the archived APK on a phone or emulator. If a signing conflict requires removing an old installation, preserve any needed data first.
2. Verify startup, onboarding if applicable, Home, search, movie details, saved films and settings. Record the device/OS and actual results in the release testing ticket.
3. Where Crashlytics runtime verification is required, record Firebase Console evidence separately. A successful mapping upload does not prove that a crash report reached Firebase. Do not add a deliberate crash action to the final distributed candidate.
4. Review the report and PR through the normal contribution process; another contributor must approve before merge.

No device installation, runtime crash-report delivery check, commit, push or GitHub issue update was performed during this verification.

The backend verification report separately records a discovery sorting discrepancy (33/34 checks on 2026-12-07); see [#122 verification](production-backend-verification-122.md). This APK build does not resolve or retest that finding.
