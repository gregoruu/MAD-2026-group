# Automated test results for issue #121

Verification date: 2026-11-30. The working tree was clean at commit `e081d77` when the Android reports were inspected.

| Check | Result | Evidence |
| --- | --- | --- |
| Android debug unit tests (`:app:testDebugUnitTest`) | 202 tests: 197 passed, 5 skipped, 0 failures or errors. | Local Gradle report: `frontend/app/build/reports/tests/testDebugUnitTest/index.html`, generated at 16:47:55. Three skipped tests belong to `TmdbApiServiceLiveTest` and two to `ReleaseSecurityConfigurationTest`. |
| Android debug instrumented tests (`:app:connectedDebugAndroidTest`) | 168 passed, 0 skipped, 0 failures or errors. | Local Gradle report: `frontend/app/build/reports/androidTests/connected/debug/index.html`, generated at 16:56:34. Device: Pixel 6 emulator, Android 14 (API 34). |
| Backend `npm test` | 20 tests passed in one test file. | Run locally at 16:59 using Node.js 24.13.0. |
| Backend `npm run typecheck` | Passed, exit code 0. | Run locally on 2026-11-30 using Node.js 24.13.0. |

The Gradle reports are generated local build outputs and are not included in this document. The backend checks emitted an npm warning about the `min-release-age` environment configuration. The project and CI specify Node.js 22, so the backend checks should also be verified in that environment through GitHub Actions.

GitHub Actions verification and its run link are still to be recorded.
