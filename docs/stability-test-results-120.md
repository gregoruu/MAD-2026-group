# App stability testing (#120)

**Date:** 2026-12-08  
**Issue:** [Test App Stability and User Sessions](https://github.com/gregoruu/MAD-2026-group/issues/120)  
**Build:** staging, version `1.0-staging (1)`  
**Commit:** `9ce5e0b32c80f6b124b2d6174d6562c868d07ef5`

## Summary

Completed 20 task-based test runs on a Pixel 6 emulator running Android 14
(API 34). Testing covered navigation, searching, saving movies, changing their
status, reopening the app and using it without an internet connection.

All 20 runs passed. No app crashes, freezes or unexpected closures were observed,
and the Android logs showed no new Movara crash or application-not-responding
(ANR) event during testing.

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

The target was met for these 20 recorded runs. The two deliberate process stops
used for restart testing were not crashes. Older crash records from before
testing were also excluded.

## External user feedback

The following feedback was provided by the project contributor. Both participants
used the **same Samsung Galaxy A54**.

| Participant | Device | Task outcome | Feedback |
| --- | --- | --- | --- |
| Participant A | Samsung Galaxy A54 (shared phone) | Completed the assigned task successfully | Found the app easy to use. |
| Participant B | Samsung Galaxy A54 (same phone) | Completed the assigned task successfully | Liked the interface and found the app easy to use. |

## Remaining checks

No new reproducible app bug was found in the emulator runs. Offline searches
showed a connection error with a retry option, and searching worked again after
the connection was restored.

Testing used the staging build. The signed release still needs its separate
checks in [#130](https://github.com/gregoruu/MAD-2026-group/issues/130) and
[#131](https://github.com/gregoruu/MAD-2026-group/issues/131).
Firebase Console verification remains part of
[#124](https://github.com/gregoruu/MAD-2026-group/issues/124).
