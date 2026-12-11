# Firebase Crashlytics verification (#124)

**Date:** 2026-12-09

**Issue:** [Verify Firebase Crashlytics #124](https://github.com/gregoruu/MAD-2026-group/issues/124)

**Source baseline:** `9ce5e0b32c80f6b124b2d6174d6562c868d07ef5`, plus the [temporary test-button patch](evidence/crashlytics-124/test-code.patch).

**Review follow-up:** 2026-12-11

**Status:** Configuration and test-build deobfuscation verified. The 2026-12-09 candidate without the test button was built, installed, and tested with an ADB-induced crash; its exact mapping was uploaded and the Crashlytics reports backend returned HTTP 200. This is a verification candidate, not the confirmed submission artifact for #130. Console visibility, final-artifact verification and team backup/access confirmation remain pending; see [Handoff](#handoff).

## Results

| Check | Result | Evidence |
| --- | --- | --- |
| Debug excludes the Crashlytics SDK and disables collection | PASS | Resolved dependency report and generated merged manifest |
| Staging and release include Crashlytics and enable collection | PASS | Both resolve SDK `21.1.0`; merged manifests enable collection and include `FirebaseInitProvider` |
| Signed, non-debuggable release APK installed | PASS (2026-12-09 builds) | Pixel 6 emulator, Android 14 / API 34; installed APK hashes matched their respective artifacts |
| Controlled fatal crash delivered to Firebase | PASS (test build) | `RuntimeException: Movara Crashlytics release verification #124`, version `1.0 (1)` |
| 2026-12-09 candidate records and sends a controlled fatal crash | PASS (transport only) | `CrashedByAdbException: shell-induced crash`; Crashlytics recorded and queued the report; reports backend returned HTTP 200 |
| Exact R8 mapping retained and uploaded | PASS (2026-12-09 builds) | Separate mapping-upload logs and hashes for each build; final submission build must have its own matching mapping |
| Readable method and source location displayed after upload | PASS (test build) | Firebase shows `MainActivity.onCreate$lambda$1$0` and `MainActivity.java:49`; candidate app-frame deobfuscation not visually verified |
| Diagnostic data and verification evidence documented | PASS | This report and its linked evidence |
| 2026-12-09 candidate without the temporary crash button | PASS | Built, signed and installed; normal startup, button removal, exact mapping upload and runtime crash transport verified |
| 2026-12-09 candidate event visibility in Firebase Console | PENDING | Console screenshots below show the earlier test-build event; candidate evidence is the device and transport log |
| Verification matches the final submission artifact (#130) | PENDING | #130 and application-changing PR #152 were open at the 2026-12-11 review follow-up |
| Secure team backup and retrieval of APK and exact mapping | PENDING | Local retention is not a team backup; shared location and retrieval confirmation have not been supplied |

Staging runtime crash delivery was not tested in this session. Its dependency and
manifest configuration were verified. The runtime evidence below is for release.

## Temporary test-build identity and retention

| Field | Verified value |
| --- | --- |
| Variant / package | `release` / `ee.movara.app` |
| Version name / code | `1.0` / `1` |
| Firebase project | `movara-a9a67` |
| Firebase registration | Movara Release, `1:72438534184:android:ca3f5e5d9acbca3df9e51d` |
| Device | Pixel 6 AVD, `emulator-5554`; Firebase reports `Sdk_gphone64_x86_64` |
| Android | 14 / API 34 |
| Build configuration | `isDebuggable=false`, `isMinifyEnabled=true`, `isShrinkResources=true` |
| Retained local directory, relative to repository root | `.artifacts/crashlytics-124/release-2026-12-09_18-49-35/` |
| APK SHA-256 | `1213D57C8849EDB25DBEC063BB94B519B64078A4FD0115AE2BD6042CC5E9D5BE` |
| Mapping file SHA-256 | `768AE2F26A14B5EBC54468AE6F76AF582B700A6859C8F2815F7914E2438BEBEF` |
| R8 mapping ID (`pg_map_id`) | `0d26bd52bd5bfe827f4e290a66f1ba92b0322d5ab1c5e34a6fd0787d5a203dac` |
| R8 version | `9.1.31` |

The 2026-12-09 retention record lists `app-release.apk`, `mapping.txt`,
`output-metadata.json`, `git-commit.txt`, `test-code.patch`, artifact hashes,
the build log and mapping-upload log. It is outside Gradle's generated `build/`
directories so `gradlew clean` does not remove it. This directory is deliberately
ignored by Git; APKs and full mappings are not included in this documentation
commit. The commit alone does not carry these binary artifacts. At the
2026-12-11 follow-up, this test-build directory was empty; its APK and full mapping
have not been recovered. The older Desktop archive described below is a different
build and cannot replace them. Team backup/access remains unconfirmed.

The [metadata](evidence/crashlytics-124/output-metadata.json),
[hash record](evidence/crashlytics-124/artifact-hashes.txt),
[mapping header](evidence/crashlytics-124/mapping-header.txt) and
[device check](evidence/crashlytics-124/device-verification.txt) are retained as
reviewable evidence. The R8 mapping ID, the mapping header's internal `pg_map_hash`
and the SHA-256 of the entire mapping file are different identifiers; use each
for its stated purpose.

The baseline Git commit does not include the temporary crash button. The linked
patch records the source change present in this APK. The earlier APK archived at
`Desktop/Movara-Crashlytics-124/2026-12-09_18-36-40/` was superseded when the button
was moved away from the system status bar. Its APK and mapping must not be used
as the identity of this later test build.

## Configuration checks

The source configuration is in
[`frontend/app/build.gradle.kts`](../frontend/app/build.gradle.kts),
[`AndroidManifest.xml`](../frontend/app/src/main/AndroidManifest.xml) and
[`proguard-rules.pro`](../frontend/app/proguard-rules.pro).

| Variant | Package | Crashlytics SDK | Collection flag | Firebase initializer |
| --- | --- | --- | --- | --- |
| debug | `ee.movara.app` | Absent | `false` | Absent |
| staging | `ee.movara.app.staging` | `21.1.0` | `true` | Present |
| release | `ee.movara.app` | `21.1.0` | `true` | Present |

The following checks completed successfully on 2026-12-09:

```powershell
.\gradlew.bat :app:dependencyInsight --dependency firebase-crashlytics --configuration debugRuntimeClasspath
.\gradlew.bat :app:dependencyInsight --dependency firebase-crashlytics --configuration stagingRuntimeClasspath
.\gradlew.bat :app:dependencyInsight --dependency firebase-crashlytics --configuration releaseRuntimeClasspath
.\gradlew.bat :app:processDebugMainManifest :app:processStagingMainManifest :app:processReleaseMainManifest --console=plain
```

Debug returned no matching Crashlytics dependency. The generated manifests were
checked for both the collection value and initializer presence. A source scan
found no runtime override of Crashlytics collection.

Evidence: [debug dependencies](evidence/crashlytics-124/debug-dependencies.txt),
[staging dependencies](evidence/crashlytics-124/staging-dependencies.txt),
[release dependencies](evidence/crashlytics-124/release-dependencies.txt),
[debug manifest](evidence/crashlytics-124/debug-AndroidManifest.xml),
[staging manifest](evidence/crashlytics-124/staging-AndroidManifest.xml),
[release manifest](evidence/crashlytics-124/release-AndroidManifest.xml),
[manifest build](evidence/crashlytics-124/manifest-build.txt) and
[check summary](evidence/crashlytics-124/verification.txt).

## Runtime crash and mapping verification

1. Added an explicit, temporary `TEST CRASH #124` button in `MainActivity.onCreate`.
   Its click listener throws
   `RuntimeException("Movara Crashlytics release verification #124")`.
   The button was moved to the screen center to avoid the status bar.
2. Built the signed release APK with
   `:app:assembleRelease -PuploadCrashlyticsMapping=false --console=plain`.
   This local UI verification build initially skipped mapping upload; runtime
   reporting remained enabled. The [build log](evidence/crashlytics-124/build-log.txt)
   records `BUILD SUCCESSFUL` and release R8 processing.
3. Installed this APK on the Pixel 6 emulator. The existing app had a different
   signing certificate and was removed with the user's approval before the first
   release installation. The centered-button update was installed with `adb install -r`.
4. The user triggered the button without a debugger and reopened the app with
   connectivity. Firebase received the fatal test event. The pre-upload detail
   screenshot shows version `1.0 (1)`, Android 14 and console timestamp
   `Dec 9, 2026, 6:53:39 PM` (the screenshot does not display its timezone).
5. Before mapping upload, the event showed an obfuscated `ln1.onClick` frame.
   Its `r8-map-id-...` value matched the retained mapping's `pg_map_id` exactly.
6. With explicit user approval, uploaded the mapping to the release registration
   in `movara-a9a67` at `2026-12-09T18:59:21+02:00`. The task completed successfully.
   The full-file SHA-256 was checked before and after upload and was unchanged.
7. After upload, the user supplied a new Firebase issue screenshot for the same
   test message and package. Its summary displays the readable method
   `MainActivity.onCreate$lambda$1$0` and source label `MainActivity.java:49`.
   This is the label Firebase displays; the repository source is `MainActivity.kt`.
   The post-upload screenshot captures the issue summary, not an expanded stack
   trace of every thread.
8. A subsequent read-only device check confirmed that the installed APK's SHA-256
   matches the retained APK and the installed package has no `DEBUGGABLE` flag.

For this existing build, the upload command deliberately avoided regenerating
the mapping and build ID:

```powershell
.\gradlew.bat :app:uploadCrashlyticsMappingFileRelease -x :app:minifyReleaseWithR8 -x :app:mergeReleaseComposeMapping -x :app:injectCrashlyticsMappingFileIdRelease -PuploadCrashlyticsMapping=true --console=plain
```

This command was used only after verifying that the current output mapping
matched the retained build. It is not the normal command for creating a new
candidate. New release builds should use `:app:assembleRelease
-PuploadCrashlyticsMapping=true` so their own mapping is uploaded as part of the build.

The [upload log](evidence/crashlytics-124/mapping-upload.txt) shows the upload task
executed and `BUILD SUCCESSFUL`. The
[release dashboard](https://console.firebase.google.com/project/movara-a9a67/crashlytics/app/android:ee.movara.app/issues)
requires project access. An issue-specific Console URL was not supplied at the
time of writing; locate the event by the package, version, test message and
mapping ID recorded above.

### Screenshots

Test button in the installed APK:

![Temporary crash button in the center of the emulator screen](evidence/crashlytics-124/test-button-position.png)

Received test event before mapping upload, including its matching mapping ID:

![Fatal test event before mapping upload](evidence/crashlytics-124/firebase-event-before-mapping.png)

Readable method and source location after mapping upload:

![Firebase issue summary after mapping upload](evidence/crashlytics-124/firebase-issue-after-mapping.png)

## Collected diagnostic information

Firebase documents automatic collection of crash stack traces, relevant app state,
device metadata and a Crashlytics installation UUID. Its transitive Installations
and Sessions SDKs also handle installation/session identifiers and associated
metadata. See [Firebase's Android SDK data disclosures](https://firebase.google.com/docs/android/play-data-disclosure#crashlytics).

In this test, Firebase visibly received the exception message and stack,
application version, Android version, device model and event timestamp. Source
review found no app calls setting a custom user ID, custom Crashlytics logs/keys,
or handled exceptions as non-fatal reports. Google Analytics is not included.
The app does not explicitly upload Room movie lists or the DataStore taste profile
to Crashlytics. Exception text is itself diagnostic data, so it must not contain
secrets or user content. These reports must not be described as anonymous or as
containing no personal data.

Staging/release collection is automatic with no in-app opt-out currently; debug
contains no Crashlytics SDK. Reports go directly to Firebase, not through the
Cloudflare TMDB proxy. See the existing
[architecture description](architecture.md#android-crash-reporting).
No keystore, signing password, `local.properties`, login token or service-account
credential is included in this evidence.

## Candidate after test-button removal

On 2026-12-09 the user removed the temporary block from `MainActivity.kt`, restoring
that file to the source baseline. A new signed verification candidate was built
and retained separately from the earlier test APK. The historical directory and
evidence names use `final`, meaning after test-button removal. They do not confirm
that this APK is the final submission artifact.

At the 2026-12-11 follow-up, [#130](https://github.com/gregoruu/MAD-2026-group/issues/130)
and [PR #152](https://github.com/gregoruu/MAD-2026-group/pull/152) were still open;
the latter changes application code. After the final application changes are
merged, #130 must identify the actual submission artifact. Any newly built APK
requires its own retained mapping, upload and runtime verification; evidence from
this candidate must not be transferred to it based only on version `1.0 (1)`.

| Field | Candidate value |
| --- | --- |
| Retained local directory, relative to repository root | `.artifacts/crashlytics-124/release-final-2026-12-09_19-13-13/` |
| Version / package | `1.0 (1)` / `ee.movara.app` |
| Source baseline | `9ce5e0b32c80f6b124b2d6174d6562c868d07ef5`; no app-source diff at build time |
| APK SHA-256 | `39AE71AD859AA6A4C9E3738EEEA64137C17E6C04A468DF2AE6283CC682FB7CB5` |
| Mapping file SHA-256 | `FC358AA85E15EC402A023C7EDAFB9688753A5932EC5A34A8BCA0ED5F8341EC1C` |
| R8 mapping ID (`pg_map_id`) | `2ef12d31a98b24603a58276932e1d6f67fa072eb26138764240a626c653dc26a` |
| Build command | `:app:assembleRelease -PuploadCrashlyticsMapping=false --console=plain` |
| Build result | `BUILD SUCCESSFUL`; release R8 processing and signing completed |
| APK verification | APK Signature Scheme v2 verified; temporary button label and crash message absent from every DEX file |
| Device check | Installed with `adb install -r`; cold launch returned `Status: ok`; installed APK hash matches retained candidate |
| Mapping upload | Completed at `2026-12-09T19:21:38+02:00`; exact retained mapping unchanged |
| Runtime crash-report verification for this candidate | Crashlytics recorded an ADB-induced fatal exception and queued its report; backend returned HTTP 200 after app restart |

Mapping upload was initially disabled while approval for this distinct mapping
was pending. After approval, the exact candidate mapping was uploaded with the
same upload-only command described above, without regenerating the mapping,
build ID or APK. The old test-build mapping was not substituted. The version
number remains unchanged, so distinguish this candidate from the test APK using
the hashes and mapping ID rather than the version alone.

Candidate evidence: [build log](evidence/crashlytics-124/final-candidate/build-log.txt),
[hashes](evidence/crashlytics-124/final-candidate/artifact-hashes.txt),
[mapping header](evidence/crashlytics-124/final-candidate/mapping-header.txt),
[signature verification](evidence/crashlytics-124/final-candidate/signature-verification.txt),
[installation](evidence/crashlytics-124/final-candidate/installation.txt),
[startup result](evidence/crashlytics-124/final-candidate/startup.txt),
[test-code absence](evidence/crashlytics-124/final-candidate/test-code-removal.txt),
[metadata](evidence/crashlytics-124/final-candidate/output-metadata.json) and
[verification summary](evidence/crashlytics-124/final-candidate/verification-status.txt).

2026-12-09 candidate mapping evidence: [upload log](evidence/crashlytics-124/final-candidate/mapping-upload.txt)
and [upload timestamp](evidence/crashlytics-124/final-candidate/mapping-upload-status.txt).

![Candidate starts normally without the temporary test button](evidence/crashlytics-124/final-candidate/startup.png)

### Controlled crash on the 2026-12-09 verification APK

The verification APK was tested without restoring the button or rebuilding it. Android's
Activity Manager supports a shell-induced VM crash; see the
[AOSP command implementation](https://android.googlesource.com/platform/frameworks/base/+/e020de1a6297890920da39245956db6be645f6c0/services/core/java/com/android/server/am/ActivityManagerShellCommand.java).

```powershell
adb -s emulator-5554 shell am start -W -n ee.movara.app/.MainActivity
adb -s emulator-5554 shell am crash --user 0 ee.movara.app
# After the process has crashed, reopen the installed app:
adb -s emulator-5554 shell am start -W -n ee.movara.app/.MainActivity
```

The crash command is asynchronous. The first immediate reopen attempt reached
the still-running process; the app was opened again after the fatal exception
and process restart. The recorded sequence is retained in the
[command output](evidence/crashlytics-124/final-candidate/final-crash-test.txt).

The [filtered runtime evidence](evidence/crashlytics-124/final-candidate/final-crash-evidence.txt)
shows:

| Device log time (UTC, 2026-12-09) | Observation |
| --- | --- |
| `17:22:39.743` | Fatal main-thread exception in `ee.movara.app`: `android.app.RemoteServiceException$CrashedByAdbException: shell-induced crash` |
| `17:22:39.746` | Crashlytics handles that uncaught exception |
| `17:22:39.847` | Automatic collection enabled by the manifest flag |
| `17:22:39.854` | Report `6B198CCB00B100014879D1E623527A49` sent to Google DataTransport |
| `17:22:39.975` | Same report successfully enqueued to DataTransport |
| `17:22:41.619` | Crashlytics `21.1.0` initialized in the new application process |
| `17:22:41.796` | Request to `https://crashlyticsreports-pa.googleapis.com/v1/firelog/legacy/batchlog` |
| `17:22:44.696` | Reports backend response: `Status Code: 200` |

The device UTC offset was checked as `+0000`; the crash occurred at approximately
`19:22:39+02:00` in Europe/Tallinn. Installed APK and retained APK hashes matched
both before and after the test. The complete raw SDK log was recorded in the
ignored local artifact directory during the test, but was not found during the
2026-12-11 recovery; the filtered diagnostic evidence remains linked above.
Temporary SDK/transport log levels were returned to INFO afterwards.

The HTTP response confirms backend transport acceptance, rather than only local
queueing. The agent did not independently open the final candidate's event in
Firebase Console. The existing Console screenshots establish deobfuscation for
the earlier test build; the final ADB crash is raised in Android framework code
and does not by itself exercise deobfuscation of an app-defined crash frame.

## Handoff

### Console confirmation (pending)

HTTP 200 confirms transport acceptance, not Console visibility or readable stack
frames. [Firebase's Android test guide](https://firebase.google.com/docs/crashlytics/android/test-implementation)
also requires checking the test report in the Crashlytics dashboard. No candidate
Console screenshot or event URL has been supplied, and this session has no
authenticated Firebase Console tool.

For the 2026-12-09 candidate, locate `CrashedByAdbException` / `shell-induced crash`
in the [release dashboard](https://console.firebase.google.com/project/movara-a9a67/crashlytics/app/android:ee.movara.app/issues),
package `ee.movara.app`, version `1.0 (1)`, at `2026-12-09T17:22:39Z`
(`19:22:39+02:00`). Correlate the event's mapping ID with
`2ef12d31a98b24603a58276932e1d6f67fa072eb26138764240a626c653dc26a`.
Record the issue/event URL, reviewer and inspection time, and attach screenshots
of the event details and stack. Do not substitute the older `#124` test-button
event. A framework-only ADB stack does not prove app-frame deobfuscation.

### Local recovery and team backup (pending)

At the 2026-12-11 follow-up, both documented local retention directories were
empty. The 2026-12-09 candidate APK and mapping were found in Gradle's release
outputs with SHA-256 values matching the table above and copied back to its
ignored retention directory. This recovers the exact candidate pair locally;
it does not establish a remote backup or team access. The earlier test-build
pair remains unavailable in its documented directory.

Before final release sign-off, the #130 release owner must store the submission
APK/AAB and exact `mapping.txt` together in a team-managed, access-restricted
backup outside Gradle outputs and this workstation. Include source commit and
any source diff, version/package, both SHA-256 hashes, mapping ID, build/signature
verification, mapping-upload log and crash evidence. Keep signing keys and
credentials separate. Record the following once verified:

| Backup confirmation | Status |
| --- | --- |
| Team-managed location / artifact link | PENDING |
| Release owner and backup date | PENDING |
| Team members with retrieval access | PENDING |
| Independent download and matching APK/AAB + mapping SHA-256 hashes | PENDING |
| Retention covering submission and subsequent crash investigation | PENDING |

### Final submission checklist (#130 and #124)

- [ ] Select the submission artifact after the final application changes; record
  source commit, version/package, APK/AAB SHA-256, mapping SHA-256 and mapping ID.
- [ ] Preserve and upload that build's exact R8 mapping. For a new release build,
  use `:app:assembleRelease -PuploadCrashlyticsMapping=true`; do not reuse the
  earlier build's mapping or regenerate it separately for an existing APK.
- [ ] Install the exact submission APK (or record the installed APKs derived from
  the submission AAB), verify its identity, signature and non-debuggable state,
  trigger a controlled crash and restart with connectivity without rebuilding.
- [ ] Confirm the corresponding event in Console and attach event/stack evidence
  with URL, timestamp and build correlation. Record app-frame deobfuscation only
  when it has actually been observed for that build.
- [ ] Complete the team backup and independent retrieval confirmation above.

Any replacement artifact requires this checklist again with its own identifiers.
The historical logs and screenshots remain evidence only for their recorded
builds. Issue #124 remains incomplete until the final submission artifact's
verification is recorded.
