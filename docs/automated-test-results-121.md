# Automated test results for issue #121

Verification date: 2026-11-30. The working tree was clean at commit `e081d77` when the Android reports were inspected.

| Check | Result | Evidence |
| --- | --- | --- |
| Android debug unit tests (`:app:testDebugUnitTest`) | 202 tests: 197 passed, 5 skipped, 0 failures or errors. | Local Gradle report: `frontend/app/build/reports/tests/testDebugUnitTest/index.html`, generated at 16:47:55. Three skipped tests belong to `TmdbApiServiceLiveTest` and two to `ReleaseSecurityConfigurationTest`. |
| Android debug instrumented tests (`:app:connectedDebugAndroidTest`) | 168 passed, 0 skipped, 0 failures or errors. | Local Gradle report: `frontend/app/build/reports/androidTests/connected/debug/index.html`, generated at 16:56:34. Device: Pixel 6 emulator, Android 14 (API 34). |
| Backend `npm test` | 20 tests passed in one test file. | Run locally at 16:59 using Node.js 24.13.0. |
| Backend `npm run typecheck` | Passed, exit code 0. | Run locally on 2026-11-30 using Node.js 24.13.0. |

The Gradle reports are generated local build outputs and are not included in this document. The backend checks emitted an npm warning about the `min-release-age` environment configuration.

## Skipped debug tests

The three TMDB live tests are disabled by default because they make real network requests; they can be enabled explicitly as described in `frontend/README.md`. The two `ReleaseSecurityConfigurationTest` tests require the release build type and are therefore skipped in the debug suite. The downloaded CI artifact's release test results report both release security tests passed (zero skipped or failed).

## GitHub Actions

[Android build run #74](https://github.com/gregoruu/MAD-2026-group/actions/runs/46446127871) completed successfully for commit `a7bd8b111c8e76cc25ed3a0112a4bd11add2d28f`. The Android build check passed, including proxy tests and type checking with Node.js 22, staging and release builds, release lint, and unit tests. Instrumented tests are not part of this workflow and were checked locally as listed above.

The `android-test-reports` artifact was downloaded as `android-test-reports.zip`; it contains the Android unit test reports and XML results. GitHub retains the artifact for seven days. The release security XML in the artifact has an earlier test timestamp, so its results may have been restored from the build cache.
