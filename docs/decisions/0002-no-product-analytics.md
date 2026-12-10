# Decision 2: No product analytics; quality is monitored with Crashlytics and testing

**Status:** accepted
**Date:** 2026-12-10
**Related issues:** #125 (this decision), #49 and #124 (Crashlytics), #120 (stability
testing), #121 (automated tests), #133 (privacy policy)

## Context

Issue #125 asks how Movara measures or monitors application quality while respecting
user privacy, and whether to add analytics or use a privacy-conscious alternative.

The current setup, reviewed for this decision:

- **Crash reporting.** Staging and release include Firebase Crashlytics (#49). It
  records fatal crashes and supported ANRs with stack traces, exception messages,
  app version, device/OS metadata and installation/session identifiers. Debug has no
  Firebase SDK. Movara sets no user ID, custom keys or custom logs and does not report
  handled exceptions. Details are in
  [architecture.md](../architecture.md#android-crash-reporting).
- **No product analytics.** The project declares no Google Analytics for Firebase,
  advertising SDK or other usage-tracking library. Nothing records screens viewed,
  buttons tapped, searches, likes or session length.
- **User data stays on the device.** There are no accounts. Saved lists live in Room
  and the taste profile in DataStore; neither is uploaded or backed up (see
  [architecture.md](../architecture.md#external-services-and-privacy)).

## Decision

Movara does **not** add product or usage analytics. Application quality is monitored
with the following, none of which observe how an individual uses the app:

| Signal | What it tells us | Where |
| --- | --- | --- |
| Crashlytics crash/ANR reports (staging and release) | Crashes and freezes on real devices, with deobfuscated stack traces | Firebase project `movara-a9a67`; setup in [frontend/README.md](../../frontend/README.md#crash-reporting-49) |
| Automated unit, instrumented and backend tests | Regressions in data, UI and proxy logic | [automated-test-results-121.md](../automated-test-results-121.md) |
| GitHub Actions build check on every PR | Builds, release lint and unit tests stay green before merge | [CONTRIBUTION_RULES.md](../../CONTRIBUTION_RULES.md#android-build-check) |
| Manual stability and user-session testing | Behaviour across longer sessions, rotation, offline use | Issue #120 |
| Direct tester and user feedback | Usability problems that crashes do not reveal | Team testing sessions |

Crashlytics remains as it is: automatic in staging/release, with no in-app opt-out at
present, and limited to diagnostic data.

## Why

- **The question can be answered without tracking.** The things the team needs to know
  for this project (does the app crash, does it freeze, does it regress) are covered by
  crash reports and tests. Usage analytics would answer product questions (which
  features are used, retention), which the course project does not need.
- **Privacy.** Analytics events about searches, likes and preferences would reveal a
  user's taste, which the app otherwise keeps on the device. Not collecting it removes
  that risk entirely, instead of having to minimise and disclose it.
- **Less to disclose and maintain.** No consent screen, no event schema, no extra
  Google service in the privacy policy or store data-safety form beyond Crashlytics.

## Rejected alternatives

- **Google Analytics for Firebase.** Would integrate easily with the existing Firebase
  project, but collects usage events and advertising-related identifiers by default and
  would require a consent flow and additional disclosures.
- **Self-hosted or privacy-focused analytics (e.g. aggregate counters in the
  Cloudflare Worker).** Less invasive, but still new data collection, new code and a
  retention policy to define, for information the team does not need.
- **Removing Crashlytics as well.** Would leave no visibility into crashes on testers'
  devices after the app leaves the team's emulators.

## Consequences

- The privacy policy (#133) must describe Crashlytics diagnostic data and state that
  Movara collects no usage analytics. If the policy and this decision disagree, one of
  them must be updated before release.
- Adding any analytics or usage tracking later requires a new decision, an update to
  the privacy policy and store disclosures, and a review of consent requirements.
- Crash reports must keep excluding search text, preferences and saved lists, as
  required in [architecture.md](../architecture.md#android-crash-reporting).
