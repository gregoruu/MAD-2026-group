# App stability testing (#120)

**Date:** 2026-12-08  
**Issue:** [Test App Stability and User Sessions](https://github.com/gregoruu/MAD-2026-group/issues/120)  
**Build:** staging, version `1.0-staging (1)`  
**Commit:** `9ce5e0b32c80f6b124b2d6174d6562c868d07ef5`

**Emulator test window:** 13:54:45–14:20:26, UTC+02:00, on 2026-12-08

**Emulator APK SHA-256:** `778192FAFCED1FC09652571970040A1DAD734FACBE01C2959C0392E7D9C6C386`

## Summary

Completed 20 task-based test runs on a Pixel 6 emulator running Android 14
(API 34). Testing covered navigation, searching, saving movies, changing their
status, reopening the app and using it without an internet connection.

All 20 emulator runs passed. No app crashes, freezes or unexpected closures were
observed in those runs. Android's crash/ANR event log and process-exit history
contained no Movara crash or application-not-responding (ANR) record dated within
the test window.

The runs included full search-and-save flows and shorter saved-list checks on
the same emulator.

## Test results

| Runs | What was tested | Result |
| --- | --- | --- |
| S01–S05 | Initial preference setup, searches for Inception, Interstellar, The Matrix, Avatar and Titanic, movie details, Like, Watch Later and navigation | Passed |
| S06–S15 | Marking each film as Watched, removing that status and adding it back to Watch Later | Passed |
| S16–S17 | Reopening the app and restarting its process; checking that saved movies and preferences remained | Passed |
| S18–S19 | Reading saved movies, opening cached details and changing Like while offline; checking the error message for a new search | Passed |
| S20 | Restoring the connection, retrying the search, finding Arrival and saving it to Watch Later | Passed |

## Crash-free rate

| Measure | Result |
| --- | --- |
| Completed test runs | 20 |
| Runs with an app crash | 0 |
| Crash-free rate | 100% |
| Target | At least 95% |

Calculation: `(20 − 0) / 20 × 100 = 100%`.

The target was met for these 20 emulator runs. The two outside-team user trials
below are documented separately as qualitative feedback. Their test dates, exact
task steps and APK identity were not recorded, so they are excluded from this
calculation.

### Records outside the crash-free sample

Times are local UTC+02:00. These entries were already distinguished in the original
Android diagnostic checks; they were not crashes in the 20 measured runs.

| Record time | Package | Recorded outcome | Why it is outside this sample |
| --- | --- | --- | --- |
| 2026-11-15 18:05:39.840 | `ee.movara.app.staging` | `APP CRASH(EXCEPTION)`; exception message and stack trace unavailable in the retained process-exit entry | Predates the test window. Its cause still needs confirmation; see the historical follow-up below. |
| 2026-12-08 13:52:23 | `com.google.android.googlequicksearchbox:search` | Native crash, `SIGILL` / illegal instruction | Different application, before the Movara test window. |
| 2026-12-08 14:04:48.126 and 14:15:32.493 | `ee.movara.app.staging` | `USER REQUESTED / FORCE STOP` | Deliberate process stops in S05 and S17 for restart testing, not crashes or ANRs. |

**Tracked follow-up:** [#154 — Investigate historical staging crash](https://github.com/gregoruu/MAD-2026-group/issues/154)
records the old entry and the remaining investigation. [The #49 verification](../frontend/README.md#verification-recorded-on-2026-11-15)
documents deliberate test crashes on the same date, but this specific entry has
not been matched to one. It is excluded because it predates the measurement
window; it is not being declared harmless or fixed. Its classification continues
in #154 separately from this stability report.

## User feedback

Two people outside the development team tested Movara on the **same Samsung
Galaxy A54**. Both completed their assigned tasks successfully, and neither
noticed any problems with the app.

| Participant | Task outcome | Feedback |
| --- | --- | --- |
| Participant A | Completed the task successfully | Found the app easy to use. |
| Participant B | Completed the task successfully | Liked the interface and found the app easy to use. |

The test dates, exact task steps, Android version and installed APK identity were
not recorded. These trials are included as qualitative user feedback and are
excluded from the 20-run crash-free calculation.

The commit and APK hash in the header identify the emulator build only. The APK
used on the A54 was not recorded. The root README links to
[`v0.1.0-staging`](https://github.com/gregoruu/MAD-2026-group/releases/tag/v0.1.0-staging),
whose tag points to `ffe9229f8f6831866695022773b7d744aa6267c8`. That source version
and the measured emulator build both use the label `1.0-staging (1)`, so the label
alone does not identify which build was used on the A54.

## Conclusion and separate follow-up

No reproducible app defect was identified in the 20 emulator runs. Offline
searches showed a connection error with a retry option, and searching worked
again after the connection was restored.

For #120, the recorded test outcomes and session count are documented, the 20-run
sample exceeds the 95% target, and the historical crash is reported in #154.
Feedback from the two outside-team participants is documented separately, with
the missing test details noted above. The measured crash-free rate applies only
to the emulator runs. The historical investigation continues in #154; these
results do not establish production-wide reliability.

Testing used the staging build. The signed release still needs its separate
checks in [#130](https://github.com/gregoruu/MAD-2026-group/issues/130) and
[#131](https://github.com/gregoruu/MAD-2026-group/issues/131).
Firebase Console verification remains part of
[#124](https://github.com/gregoruu/MAD-2026-group/issues/124).
