# Decision 2: No product analytics; quality is monitored with Crashlytics and testing

**Status:** accepted, approved by the instructor (see [Approval](#approval))
**Date:** 2026-12-10, revised 2026-12-11, accepted 2026-12-16
**Related issues:** #125 (this decision), #49 and #124 (Crashlytics), #120 (stability
testing), #121 (automated tests), #133 (privacy policy)

## Context

Issue #125 asks how Movara measures or monitors application quality while respecting
user privacy, and whether to add analytics or use a privacy-conscious alternative.
Stage 4 of the course asks teams to "set up analytics and crash reporting, or document
an approved privacy-conscious alternative". Movara sets up crash reporting but replaces
usage analytics with the alternative below, so this decision needed instructor approval,
which was given (see [Approval](#approval)).

The current setup, reviewed for this decision:

- **Crash reporting.** Staging and release include Firebase Crashlytics (#49). It
  records fatal crashes and supported ANRs with stack traces, exception messages,
  app version, device/OS metadata and installation/session identifiers. Debug has no
  Firebase SDK. Movara sets no user ID, custom keys or custom logs and does not report
  handled exceptions. Details are in
  [architecture.md](../architecture.md#android-crash-reporting).
- **Firebase sessions.** Crashlytics' Firebase Sessions dependency sends a session
  record when the app is opened or a new session starts, even if nothing crashes.
  Firebase uses these records for crash-free statistics. They show when an
  installation opens the app, but not which screens, searches or movies were involved.
- **No product analytics.** The project declares no Google Analytics for Firebase,
  advertising SDK or other usage-tracking library. Movara's code sends no analytics
  events, such as screens viewed, buttons tapped, searches or likes, to any service.
- **User data still leaves the device for the app's features.** Having no analytics
  does not mean that no user data leaves the device:
  - Search text, opened movie IDs and browsing filters go to the Cloudflare Worker,
    which forwards them to TMDB.
  - Home recommendations send selected Liked and quiz-favourite movie IDs, preferred
    genres and the minimum rating. These requests can reveal parts of a user's taste.
    The complete Room lists and DataStore profile are not uploaded.
  - Cloudflare receives the device's IP address and request metadata, and images are
    loaded directly from TMDB's image service. The Worker code does not log or store
    requests, but the repository cannot establish Cloudflare's or TMDB's own logging
    and retention.
  - Debug and staging builds write HTTP request and response bodies, including search
    text and movie IDs, to the device's system log. This log is not sent to the team,
    but it can be read over USB debugging.

  See [architecture.md](../architecture.md#external-services-and-privacy) and the
  [privacy policy](../privacy-policy.md#information-that-leaves-your-device).

## Decision

Movara does **not** intentionally collect product or usage analytics. Application
quality is monitored with the following signals. None of them records which screens a
user opens, what they search for or which movies they save. Crashlytics' session
records show when an installation opens the app, as described above.

| Signal | What it tells us | Where |
| --- | --- | --- |
| Crashlytics crash/ANR reports and crash-free statistics (staging and release) | Crashes and freezes on real devices, with deobfuscated stack traces | Firebase project `movara-a9a67`; setup in [frontend/README.md](../../frontend/README.md#crash-reporting-49) |
| Automated unit, instrumented and backend tests | Regressions in data, UI and proxy logic | [automated-test-results-121.md](../automated-test-results-121.md) |
| GitHub Actions build check on every PR | Builds, release lint and unit tests stay green before merge | [CONTRIBUTION_RULES.md](../../CONTRIBUTION_RULES.md#android-build-check) |
| Manual stability and user-session testing | Behaviour across longer sessions, rotation, offline use | Issue #120 |
| Direct tester and user feedback | Usability problems that crashes do not reveal | Team testing sessions |

Crashlytics remains as it is: automatic in staging/release, with no in-app opt-out at
present, and limited to diagnostic data.

### Quality targets

| Measure | Target | Evidence |
| --- | --- | --- |
| Crash-free sessions in manual stability and user-session testing | At least 95% of recorded sessions | #120 test results |
| Crash-free sessions in Crashlytics for the tested staging or release build | At least 95%, reported together with the #120 result | Crashlytics dashboard |
| Automated unit, instrumented and backend tests on the release candidate | 0 failures or errors | [automated-test-results-121.md](../automated-test-results-121.md) |
| Android build check | Passes before every merge to `main` | Required status check |

## Why

- **The question can be answered without tracking.** The things the team needs to know
  for this project (does the app crash, does it freeze, does it regress) are covered by
  crash reports and tests. Usage analytics would answer product questions (which
  features are used, retention), which the course project does not need.
- **Privacy.** Search text, movie IDs and preference-derived filters already reach
  Cloudflare and TMDB because the features need them. Analytics would add another
  record of that behaviour: a per-installation log of searches, opened movies and likes
  held by another service. Not adding analytics avoids this additional collection. It
  does not remove the data flows to Cloudflare, TMDB and Firebase described above.
- **Less to disclose and maintain.** No consent screen, no event schema and no other
  Google service in the privacy policy or store data-safety form. Only Crashlytics and
  its Firebase Installations and Sessions dependencies need to be disclosed.

## Rejected alternatives

- **Google Analytics for Firebase.** Would integrate easily with the existing Firebase
  project, but collects usage events and advertising-related identifiers by default and
  would require a consent flow and additional disclosures.
- **Self-hosted or privacy-focused analytics (e.g. aggregate counters in the
  Cloudflare Worker).** Less invasive, but still new data collection, new code and a
  retention policy to define, for information the team does not need.
- **Removing Crashlytics as well.** Would leave no visibility into crashes on testers'
  devices after the app leaves the team's emulators.

## Approval

The Stage 4 requirement accepts an alternative to analytics only if it is approved.
Adding no new data collection does not replace that approval.

- **Requested:** 2026-12-11, by message to the instructor. The question asked was:
  "For Stage 4 we set up Crashlytics but didn't add usage analytics. We track app
  quality through crash reports and testing instead. Is that okay as a
  privacy-conscious alternative?"
- **Approved by:** Shan Wu (instructor). Reply recorded on 2026-12-16.
- **Reply:** "Yes, you have the freedom to design your app as long as you are able to
  justify the decisions made."

The approval depends on the team being able to justify the decision. The justification
is in [Why](#why) and [Rejected alternatives](#rejected-alternatives), and the
[quality targets](#quality-targets) and their evidence show that quality is monitored.
If those targets or the data flows described here change, this decision must be
revised.

## Consequences

- The [privacy policy](../privacy-policy.md) (#133) was checked against this decision
  on 2026-12-11. It describes Crashlytics and Firebase Sessions data and retention
  ([Crash reports and sessions](../privacy-policy.md#crash-reports-and-sessions-firebase)),
  states that there is no Google Analytics, advertising or cross-app tracking
  ([Analytics and advertising](../privacy-policy.md#analytics-and-advertising)), and
  discloses the Cloudflare and TMDB requests and the staging system log listed under
  Context. If the policy and this decision disagree later, one of them must be updated
  before release.
- Adding any analytics or usage tracking later requires a new decision, an update to
  the privacy policy and store disclosures, and a review of consent requirements.
- Crash reports must keep excluding search text, preferences and saved lists, as
  required in [architecture.md](../architecture.md#android-crash-reporting).
