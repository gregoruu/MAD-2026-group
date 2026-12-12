# Firebase Crashlytics verification (#124)

**Date:** 2026-12-09

**Issue:** [Verify Firebase Crashlytics #124](https://github.com/gregoruu/MAD-2026-group/issues/124)

**Historical source baseline (2026-12-09):** `9ce5e0b32c80f6b124b2d6174d6562c868d07ef5`, plus the [temporary test-button patch](evidence/crashlytics-124/test-code.patch) for the temporary test APK.

**Review follow-ups:** 2026-12-11 and 2026-12-12

**Current selected candidate:** `ee.movara.app` **1.0 (2)** from `092ee1607d97c9455b693eb42dee3b20cccd836d`; APK SHA-256 `3049E56DD838826847E2B15E47AA2ED47223C47E97AC27C87A2C9D0152AF13ED`, mapping SHA-256 `7FBC1B45A6976BF1DC467634348F3D278EAE346AD4985D55CEC5D428B6217D0A`. The [#130 selection and verification report](release-candidate-130.md) is the authoritative current artifact record.

**Status:** The newer candidate includes current main application changes and replaces both older `1.0 (1)` candidates for submission selection. Its own signed build, exact mapping upload, installation, installed-hash checks, normal startup, browserless About-link checks, controlled crash and HTTP 200 transport evidence passed on 2026-12-12. Its Firebase Console event was confirmed from the contributor-supplied screenshot and specific event URL. The contributor also supplied a Google Drive artifact backup and confirmed team-account sharing; independent remote retrieval/hash checks were explicitly omitted for the course handoff. See [Handoff](#handoff). Earlier Console screenshots prove deobfuscation only for the historical temporary test APK, not for the selected candidate.

## Historical results (2026-12-09 / 2026-12-11)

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

### Current selected candidate (2026-12-12)

The single selected submission candidate is now **1.0 (2)**, APK SHA-256
`3049E56DD838826847E2B15E47AA2ED47223C47E97AC27C87A2C9D0152AF13ED`.
The [#130 report](release-candidate-130.md) records its source commit, exact
mapping and identifiers, retained location, local archive and sign-off status.
It supersedes the older `EF7A74...` and `39AE71...` candidates. Neither old APK's
test evidence is counted as a pass for this new APK.

Current exact-artifact evidence:

- [Signed build and mapping upload](evidence/release-130/build-log.txt).
- [Installed APK hash, version, non-debuggable flags and startup](evidence/release-130/installation-and-startup.txt).
- [Updated About links without a browser](evidence/release-130/browserless-links.txt).
- [Controlled crash, runtime mapping ID, restart and HTTP 200 transport](evidence/release-130/controlled-crash.txt).
- [Unchanged installed APK identity after the crash](evidence/release-130/post-crash-identity.txt).

The crash occurred at **2026-12-12T10:00:09.416Z** (12:00:09.416
Europe/Tallinn); device logcat uses `+0200`. It was
`android.app.RemoteServiceException$CrashedByAdbException: shell-induced crash`,
report `6B1D1B1F002E00011A8EA13F9A63383B`. Runtime mapping resource ID
`e950ba9fa63f4d10a27e059c5099e5cd` matched the selected APK. The reports
backend returned HTTP 200 at 10:00:12.833 UTC. All checks used the retained APK,
without adding a button or rebuilding it.

### Console confirmation (verified for the current candidate)

The contributor supplied the [specific Console event](https://console.firebase.google.com/project/movara-a9a67/crashlytics/app/android:ee.movara.app/issues/60b276352ba43b1763298aa997723cd1?time=7d&types=crash&versions=1.0%20(2);1.0%20(1)&sessionEventKey=6B1D1B1F002E00011A8EA13F9A63383B_2296800803233022346)
and its event/stack screenshot. The assistant reviewed the supplied evidence at
**2026-12-12T10:19:35Z**. The selected row shows **1.0 (2)**, Android **14**,
**Sdk_gphone64_x86_64**, and **Dec 12, 2026, 12:00:09 PM**. The visible fatal
exception is `CrashedByAdbException: shell-induced crash`, with top frame
`ActivityThread.throwRemoteServiceException (ActivityThread.java:2090)`.
The URL's event key contains report ID `6B1D1B1F002E00011A8EA13F9A63383B`,
matching the selected candidate's runtime evidence exactly.

See the [Console evidence record](evidence/release-130/console-confirmation.json)
and [#130 runtime section](release-candidate-130.md#exact-apk-runtime-verification)
for the event URL, displayed fields, evidence provenance and build correlation.
The screenshot was supplied in chat; the repository contains the transcription
and event link, not a copied image. This is a review of contributor-supplied
Console evidence, not independent authenticated Console access by the agent.
Its Android framework stack does not exercise app-frame deobfuscation, so no
new app-frame deobfuscation result is claimed. The older test-button screenshot
is not used as this candidate's Console evidence.

### Retention and team backup (contributor-confirmed)

On **2026-12-12**, the contributor supplied the [Google Drive artifact backup](https://drive.google.com/file/d/1emqCsA0ZIxZel1B3aSvEVps_p2Q1_JzM/view?usp=sharing)
and confirmed sharing with teammates' Google accounts. The expected upload is
`Movara-1.0-2-20261212T094659Z.zip`, containing the selected APK, exact mapping
and archived verification evidence. See the [backup record](evidence/release-130/backup-confirmation.json)
and [#130 retention section](release-candidate-130.md#retention-and-team-backup)
for the responsible release contributor, confirmation date, link and local hashes.

The contributor explicitly chose to omit independent remote download/hash checks
for this course handoff. This report accepts the contributor's backup/access
confirmation for the course artifact-retention task; no independent retrieval,
remote-byte comparison or Drive permissions inspection is claimed. The existing
local artifact and ZIP integrity checks remain separate evidence. A separate
keystore backup has not been confirmed and is not asserted; signing keys and
passwords are not in the artifact ZIP and should be retained separately.

Historical recovery context is unchanged: at the 2026-12-11 follow-up both
2026-12-09 retention directories were empty. The `39AE71...` APK and its exact
mapping were recovered from Gradle outputs by matching their recorded hashes;
the earlier temporary test-build pair remained unavailable. These observations
explain the team-backup requirement; they do not change the new artifact identity.

### Shared final submission checklist (#130 and #124)

- [x] Select a candidate after current main application changes and record its
  source commit, package/version, APK/mapping hashes and mapping identifiers.
- [x] Retain and upload that build's exact R8 mapping.
- [x] Install the exact selected APK, compare installed identity, verify signature
  and non-debuggable state, startup and updated About behavior.
- [x] Trigger a controlled crash and verify restart plus transport acceptance
  without rebuilding or substituting the APK.
- [x] Confirm the selected Console event from the contributor's screenshot/URL;
  record displayed version/time, review provenance and report-ID correlation.
- [x] Record contributor-confirmed Drive artifact backup and team access; explicitly document that independent retrieval/hash checks were omitted and separate key backup was not confirmed.

The selected candidate's artifact verification and course backup record are
complete within the explicitly accepted limits above. Normal PR review and
approval are still required. A replacement APK requires its own mapping and
verification again. Historical logs and screenshots remain evidence only for
their recorded builds.
