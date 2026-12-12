# Release candidate selection and verification (#130)

**Issue:** [Build Signed Release Candidate APK/AAB](https://github.com/gregoruu/MAD-2026-group/issues/130)

**Updated:** 2026-12-12

**Branch:** `chore/130-build-signed-release-candidate`

**Selected candidate:** `ee.movara.app` **1.0 (2)**, APK SHA-256 `3049E56DD838826847E2B15E47AA2ED47223C47E97AC27C87A2C9D0152AF13ED`.

**Status:** The selected signed release candidate meets the technical scope of #130. Exact-APK runtime checks and contributor-supplied Firebase Console confirmation passed; the contributor also provided a Google Drive backup link and confirmed team-account sharing. Independent remote retrieval/hash checks were explicitly omitted for the course handoff and are not represented as passed. Another contributor's PR approval is still required before merge. The older 2026-12-09 APKs are historical artifacts, not the current submission APK.

## Source and build identity

The branch incorporates `origin/main` at `ee60c920b422a32a027dfab4381049af09c3a22b`, including PR #152's Privacy Policy link and safe link-opening behavior, the later Terms of Service link and other merged app fixes. The additional app configuration change increases `versionCode` from 1 to 2 so this candidate is distinguishable from the older `1.0 (1)` APKs. The version name remains `1.0`.

| Field | Selected candidate |
| --- | --- |
| Source commit | `092ee1607d97c9455b693eb42dee3b20cccd836d` |
| Uncommitted application-source changes at build | None |
| Package / version | `ee.movara.app` / `1.0 (2)` |
| Minimum / target SDK | `26` / `37` |
| APK size | 3,359,429 bytes |
| APK SHA-256 | `3049E56DD838826847E2B15E47AA2ED47223C47E97AC27C87A2C9D0152AF13ED` |
| Mapping size | 47,441,694 bytes |
| Mapping SHA-256 | `7FBC1B45A6976BF1DC467634348F3D278EAE346AD4985D55CEC5D428B6217D0A` |
| R8 `pg_map_id` | `1e7c81fd26c54e85859c024521230bf3a140bbb821fa367779aa82072c40f454` |
| APK Crashlytics mapping resource ID | `e950ba9fa63f4d10a27e059c5099e5cd` |
| Firebase release registration | `movara-a9a67`, `1:72438534184:android:ca3f5e5d9acbca3df9e51d` |
| Signing certificate SHA-256 | `6dbdbf06451128173b1de525b1675385eb6b6dd7958ca0a8eee5eab910d0e920` |

The full mapping-file hash, R8 map ID and Crashlytics mapping resource ID are separate identifiers; they must not be substituted for one another. See the [artifact identity](evidence/release-130/artifact-identity.json), [mapping header](evidence/release-130/mapping-header.txt) and [APK resource inspection](evidence/release-130/apk-metadata.txt).

The pre-existing, untracked `gradle/gradle-daemon-jvm.properties` was retained during the build. Signing settings were read locally by the existing Gradle configuration. Keystore and password values are not part of this documentation or the artifact archive.

## Build and configuration verification

Run from the repository root:

```powershell
.\gradlew.bat :app:testReleaseUnitTest :app:lintRelease :app:assembleRelease -PuploadCrashlyticsMapping=true --console=plain
```

The 2026-12-12 run passed with exit code 0: **BUILD SUCCESSFUL in 2m 16s**, 69 actionable tasks (44 executed, 25 up-to-date). The [build log](evidence/release-130/build-log.txt) records release unit tests, lint, R8, resource optimization and successful `uploadCrashlyticsMappingFileRelease`. Live TMDB tests were not enabled. The exact APK/mapping pair was copied out of Gradle outputs immediately after the build; retained-copy hashes match the outputs. Runtime tests use that retained APK, without rebuilding it.

| Check | Result / evidence |
| --- | --- |
| Production API URL | `https://movara-tmdb-proxy-production.movara.workers.dev/`; release configuration and existing release security unit tests passed |
| HTTP logging disabled | Existing release security unit test checks constants and an actual mocked HTTP request emits no HTTP logs |
| Non-debuggable | Release security tests passed; the packaged manifest has no `android:debuggable` attribute (Android default: false) |
| R8 and resource shrinking | Enabled; minification and resource optimization completed successfully; nonempty exact mapping retained |
| Signature | `apksigner verify --verbose --print-certs`: exit 0, APK Signature Scheme v2 verified, one RSA 2048-bit signer |
| Package and version | AAPT2 verified `ee.movara.app`, version name `1.0`, code `2` |
| Crashlytics collection | Packaged manifest contains `firebase_crashlytics_collection_enabled=true` |
| Firebase registration / mapping resource | Read from the retained APK's compiled resources; identifiers listed above |
| Mapping upload | Enabled explicitly; upload task succeeded for this build |
| Temporary test-button code | Production source scan found none of the earlier test-button labels or verification crash methods |

[Signature verification](evidence/release-130/signature-verification.txt) and [APK metadata](evidence/release-130/apk-metadata.txt) record the actual post-build commands and output. SDK Java native-access and staging optimization warnings did not fail the release checks.

## Exact-APK runtime verification

The selected APK was installed on the Pixel 6 / Android 14 (API 34) emulator, serial `emulator-5556`, using a separate temporary userdata image initialized from the installed API 34 system image. The original AVD's differently signed Movara installation was left intact. No physical phone was used.

| Exact-candidate runtime check | Result |
| --- | --- |
| Install and cold startup | PASS; Android CLI installation succeeded; explicit cold launch returned `Status: ok` |
| Installed APK identity | PASS before and after the crash; device SHA-256 matched `3049E56D...13ED` exactly |
| Device release flags | PASS; version code 2 and no `DEBUGGABLE` flag |
| Onboarding / Home | PASS for this smoke check; skipped onboarding and observed Home with loaded movie data |
| Updated About content | Privacy Policy and Terms of Service links present in this APK |
| No browser available | Disabled Chrome only in the isolated test image; resolver returned `No activity found`; tapped Privacy Policy, TMDB and Terms links, checking the UI after each; app remained in About and PID stayed `5239`. Restored Chrome afterwards. |
| Controlled fatal crash | PASS; ADB induced `android.app.RemoteServiceException$CrashedByAdbException: shell-induced crash` at **2026-12-12T10:00:09.416Z** (12:00:09.416 Europe/Tallinn) |
| Runtime build correlation | SDK logged mapping resource ID `e950ba9fa63f4d10a27e059c5099e5cd`, matching this APK |
| Crash transport | Report `6B1D1B1F002E00011A8EA13F9A63383B` queued; Crashlytics reports backend returned **HTTP 200 at 10:00:12.833 UTC** |
| Restart | Android restarted crash PID `6798` as PID `6890`; a subsequent explicit cold restart also returned `Status: ok` |
| Rebuild / crash-button injection | Neither used; all runtime checks used the retained APK |

Evidence: [installation and startup](evidence/release-130/installation-and-startup.txt), [browserless link checks](evidence/release-130/browserless-links.txt), [controlled crash and transport](evidence/release-130/controlled-crash.txt), [post-crash APK identity](evidence/release-130/post-crash-identity.txt), and screenshots of [Privacy](evidence/release-130/about-privacy.png), [Privacy + Terms](evidence/release-130/about-terms.png) and [post-crash startup](evidence/release-130/post-crash-startup.png). Logcat timestamps use device offset `+0200`; the evidence records the checked offset and UTC equivalents. Diagnostic tag levels were restored to INFO after verification. This was a targeted smoke test, not a full end-to-end regression suite.

**Firebase Console confirmation: PASS (contributor-supplied evidence).** The contributor supplied the [specific Console event](https://console.firebase.google.com/project/movara-a9a67/crashlytics/app/android:ee.movara.app/issues/60b276352ba43b1763298aa997723cd1?time=7d&types=crash&versions=1.0%20(2);1.0%20(1)&sessionEventKey=6B1D1B1F002E00011A8EA13F9A63383B_2296800803233022346) and a screenshot of its selected event/stack. The assistant reviewed that evidence at **2026-12-12T10:19:35Z**; it did not independently access the authenticated Console.

The screenshot shows **version 1.0 (2)**, Android **14**, model **Sdk_gphone64_x86_64**, event time **Dec 12, 2026, 12:00:09 PM**, and fatal `android.app.RemoteServiceException$CrashedByAdbException` with message `shell-induced crash`. The visible top frame is `android.app.ActivityThread.throwRemoteServiceException (ActivityThread.java:2090)`. The URL's `sessionEventKey` begins with **`6B1D1B1F002E00011A8EA13F9A63383B`**, exactly matching the report ID in the selected APK's runtime log. This correlates the displayed event with the 10:00:09 UTC controlled crash, rather than an older APK's event. Although the URL includes filters for both `1.0 (2)` and `1.0 (1)`, the selected event row visibly shows `1.0 (2)`.

The [Console confirmation record](evidence/release-130/console-confirmation.json) preserves the event URL, visible fields, source of evidence, review time and report-ID correlation. The original screenshot was supplied in chat; it is not included as a repository image. This confirmation was recorded after the local ZIP was created, so the existing ZIP and its hash remain unchanged; retain this supplemental record with the team handoff evidence. The visible stack contains Android framework frames and does not exercise deobfuscation of an app-defined frame; no new app-frame deobfuscation result is claimed.

## Relationship to the earlier candidates

| APK | Source / version | Role and limits |
| --- | --- | --- |
| `EF7A74B7961973A388A067766112D07A546451788004F5373314881C6CAA23CC` | `9ce5e0b...`, `1.0 (1)` | Earlier #130 build, retained at `D:/Android/Movara-releases/Movara-1.0-1-20261209T152620Z.zip`; signature/configuration checked, no installation or runtime check. Superseded; not for submission. |
| `39AE71AD859AA6A4C9E3738EEEA64137C17E6C04A468DF2AE6283CC682FB7CB5` | `9ce5e0b...`, `1.0 (1)` | #124 verification candidate after temporary button removal. Its installation, startup, exact mapping upload and crash transport evidence remain historical evidence for that APK only. Superseded; not for submission. |
| `3049E56DD838826847E2B15E47AA2ED47223C47E97AC27C87A2C9D0152AF13ED` | `092ee160...`, `1.0 (2)` | The single selected candidate in this report; contains the newer application changes. Final approval awaits the remaining checks below. |

The earlier temporary #124 test-button APK and its Console deobfuscation screenshot are also not the selected artifact. See the [#124 report](crashlytics-verification-124.md) for historical identities and evidence. This report is the authoritative current artifact selection for both #130 and #124.

## Retention and team backup

Local retained pair, recorded at **2026-12-12T09:47:00Z**:

```text
D:/Android/Movara-releases/Movara-1.0-2-20261212T094659Z/app-release.apk
D:/Android/Movara-releases/Movara-1.0-2-20261212T094659Z/mapping.txt
```

The local handoff ZIP was created and checked at **2026-12-12T10:06:52Z**:

```text
D:/Android/Movara-releases/Movara-1.0-2-20261212T094659Z.zip
```

- Size: **8,519,469 bytes**.
- ZIP SHA-256: `43D45994D13A8E04F2D78D76D0E2E2595CE5CC2A5D062EFF2288D01343B0A0AC`.
- Contents: the selected `app-release.apk`, its exact `mapping.txt`, and `verification-evidence/` with source identity, build/upload log, signature/metadata, runtime checks and screenshots.
- Both artifact entries were independently hashed from decompressed ZIP streams and matched the selected APK/mapping hashes above. Only the expected artifact and evidence paths were present.

[Archive verification](evidence/release-130/archive-verification.json) records the entry list and checks. The ZIP is outside Gradle outputs and is the single package to upload for team handoff. Keep its bytes unchanged; a new archive requires its own ZIP hash. The archive-verification record itself is stored alongside this report rather than inside the ZIP, to avoid a self-referential archive hash.

### Google Drive backup (contributor-confirmed)

On **2026-12-12**, the contributor supplied the [Google Drive artifact backup](https://drive.google.com/file/d/1emqCsA0ZIxZel1B3aSvEVps_p2Q1_JzM/view?usp=sharing) and confirmed that it was shared with teammates' Google accounts. The confirmation was recorded at **2026-12-12T10:33:16Z** in the [backup record](evidence/release-130/backup-confirmation.json).

| Backup record | Confirmation / limit |
| --- | --- |
| Artifact location | [Google Drive file](https://drive.google.com/file/d/1emqCsA0ZIxZel1B3aSvEVps_p2Q1_JzM/view?usp=sharing), ID `1emqCsA0ZIxZel1B3aSvEVps_p2Q1_JzM` |
| Expected file | `Movara-1.0-2-20261212T094659Z.zip`, containing the selected APK, exact mapping and archived verification evidence |
| Responsible release contributor | Tiisler (#130 assignee / PR #146 author); Drive account ownership was not independently inspected |
| Backup / sharing confirmation date | 2026-12-12; contributor supplied the link and confirmed team-account sharing |
| Team access | Contributor-confirmed sharing with teammates' Google accounts; exact membership and permissions were not independently inspected |
| Remote download / independent hash comparison | **Not performed**, explicitly omitted by the contributor for this course-project handoff |
| Separate keystore backup | Not confirmed; no signing key or password is included in the artifact ZIP |
| Retention | Release-contributor managed; no expiry date or separate retention guarantee was supplied |

For this course issue, the contributor accepted backup confirmation based on the provided Drive location and account-based team sharing, without an additional retrieval/hash test. The existing local ZIP-entry and APK/mapping checks remain valid, but they do not prove that the remote copy was independently downloaded or hashed. No omitted check is marked as a pass. Keep the Drive artifact available for the course handoff and crash investigation; retain signing material separately and securely. Separate key-backup confirmation is not claimed or used to certify completion of this APK/mapping retention task.

The later Console and Drive confirmation records are retained with the reports in Git; the original artifact ZIP was not modified and its recorded hash is unchanged.

## Release sign-off checklist

- [x] Integrate current main application changes and select one identified candidate.
- [x] Build signed release, run release unit tests and lint, verify signature and packaged metadata.
- [x] Retain and upload the selected build's exact R8 mapping.
- [x] Install the exact selected APK, compare installed hash and check startup/updated About behavior.
- [x] Trigger a controlled crash and restart without rebuilding; retain delivery evidence for this APK.
- [x] Confirm the selected event from the contributor's Firebase Console screenshot/URL and record its time, review provenance and build correlation.
- [x] Record the contributor-confirmed Drive backup and team-account sharing, with independent retrieval/hash checks explicitly omitted for the course handoff.
- [ ] Obtain another contributor's PR approval through the normal contribution process.

PR #146 may close #130 on merge after the required contributor review. The course handoff accepts the explicitly documented backup-verification limit above; it does not claim an independent remote restore/hash test or a confirmed separate keystore backup. No physical phone was required for the emulator checks.
