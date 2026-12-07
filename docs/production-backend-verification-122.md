# Production backend and TMDB proxy verification (#122)

**Date:** 2026-12-07  
**Issue:** [Verify Production Backend and TMDB Proxy](https://github.com/gregoruu/MAD-2026-group/issues/122)  
**Source baseline:** `3c2eb0b988dba1f2c915a2335fbbf991a5251816`  
**Branch:** `chore/122-verify-production-backend-and-tmdb-proxy`  
**Production URL:** https://movara-tmdb-proxy-production.movara.workers.dev/  
**Verified production version:** `fdb8cfd7-c447-42b6-8f94-52d58ce4f20a`  
**Status:** Verification passed after production redeployment; ready for PR review.

## Conclusion

The production Worker answers all five application endpoints and successfully
accesses TMDB using its server-side credential. After the contributor redeployed
the current backend, the explicit live check passed **34/34 cases with exit code 0**
on 2026-12-07, 17:57:30–17:57:33 UTC (19:57:30–19:57:33 Europe/Tallinn).
Valid discovery sorting and filters work, and unsupported requests are rejected
with the expected status and JSON error body.

The initial run at 13:49:57–13:49:59 UTC passed 26/34 cases. Production rejected
discovery options already supported by the repository and used by onboarding and
Home. The initial failure evidence is retained below. Git history shows these
options were added in commit `4f673c6` on 2026-11-09; Cloudflare deployment history
confirmed the preceding production version was from 2026-11-07. Redeployment
resolved all eight failures without a local proxy source change.

## Deployment and secret evidence

The contributor supplied Cloudflare dashboard screenshots and the production URL:

- The selected Worker is `movara-tmdb-proxy-production`, environment Production.
- Runtime variables and secrets includes `TMDB_API_KEY`, type Secret, value encrypted.
- The deployment overview contains Ready entries for a manual Wrangler deployment
  and a subsequent `Add secret: TMDB_API_KEY` change.
- Successful live requests return known TMDB movie content without any client API key.

This confirms the secret's presence and functional upstream authentication at test
time. No secret value was read, copied, reset or added to the repository.

The contributor ran `npm run deploy:production` in backend and supplied Wrangler's
successful upload/deploy output. A subsequent read-only
`npm exec -- wrangler deployments list --env production` independently confirmed:

| Evidence | Value |
| --- | --- |
| Cloudflare account | `3d754912d475e2b6dc5e4db1f84e81e3` (Movara project's account) |
| Worker | `movara-tmdb-proxy-production` |
| Latest production version, 100% of traffic | `fdb8cfd7-c447-42b6-8f94-52d58ce4f20a` |
| Version created | `2026-12-07T17:55:25.216Z` |
| Deployment created | `2026-12-07T17:55:26.852Z` |
| Previous production version | `eecaed11-0076-4ef7-ad96-1b580c7d210f`, deployed 2026-11-07 |
| Local source baseline at deployment/retest | `3c2eb0b988dba1f2c915a2335fbbf991a5251816`; no local changes to `backend/src/index.ts` or `backend/wrangler.jsonc` |

The source baseline is established from the contributor's local deployment and
working tree, not a Git SHA embedded in Cloudflare's version metadata. The
deployment history has no Git tag/message for this version. Successful requests
after deployment show that upstream authentication remains functional.

## Initial production endpoint results (before redeployment)

These are the initial results; all failures were resolved in the retest below.
All requests below use the production URL above. Every HTTP response was checked
for JSON content type; successful movie lists require positive movie IDs and
nonempty titles. Counts are observations from this run, not permanent expectations.

| Case | Request | Expected | Actual and content |
| --- | --- | --- | --- |
| Search | `GET /search/movie?query=Inception&page=1` | 200 | 200; 12 results, including Inception (27205). |
| Trending | `GET /trending/movie/week?page=1` | 200 | 200; 20 results. |
| Discover genre | `GET /discover/movie?sort_by=popularity.desc&with_genres=28&page=1` | 200 | 200; 20 results, all include Action (28). |
| Discover combined filters | `GET /discover/movie?sort_by=vote_average.desc&vote_average.gte=6&vote_count.gte=100&primary_release_date.lte=2026-12-07&page=1` | 200 | **400**; sort value rejected. |
| Discover most-voted sorting | `GET /discover/movie?sort_by=vote_count.desc&page=1` | 200 | **400**; sort value rejected. |
| Discover highest-rated sorting | `GET /discover/movie?sort_by=vote_average.desc&page=1` | 200 | **400**; sort value rejected. |
| Discover minimum rating | `GET /discover/movie?vote_average.gte=6&page=1` | 200 | **400**; parameter not allowed on this path. |
| Discover minimum votes | `GET /discover/movie?vote_count.gte=100&page=1` | 200 | **400**; parameter not allowed on this path. |
| Discover release cutoff | `GET /discover/movie?primary_release_date.lte=2026-12-07&page=1` | 200 | **400**; parameter not allowed on this path. |
| Recommendations | `GET /movie/27205/recommendations?page=1` | 200 | 200; 20 results, 303 total. |
| Movie Details | `GET /movie/27205?append_to_response=credits` | 200 | 200; Inception (27205), 3 genres, 52 cast entries, Christopher Nolan as director. |

## Initial validation and error results (before redeployment)

| Case | Request suffix (GET unless stated) | Expected | Result |
| --- | --- | --- | --- |
| Empty search | `/search/movie?query=` | 400, invalid value | Passed. |
| Whitespace search | `/search/movie?query=%20%20` | 400, invalid value | Passed. |
| Oversized search | `/search/movie?query=` plus 101 a characters | 400, invalid value | Passed. |
| Page zero | `/trending/movie/week?page=0` | 400 | Passed. |
| Page above maximum | `/trending/movie/week?page=501` | 400 | Passed. |
| Fractional page | `/trending/movie/week?page=1.5` | 400 | Passed. |
| Duplicate parameter | `/trending/movie/week?page=1&page=2` | 400 | Passed. |
| Client-supplied key | `/search/movie?query=Inception&api_key=verification-dummy` | 400 | Passed; dummy key rejected. |
| Unsupported parameter | `/movie/27205?session_id=verification-dummy` | 400 | Passed. |
| Parameter on wrong path | `/movie/27205?page=1` | 400 | Passed. |
| Unsupported expansion | `/movie/27205?append_to_response=videos` | 400 | Passed. |
| Unsupported sort | `/discover/movie?sort_by=release_date.desc` | 400 | Passed. |
| Multiple genres | `/discover/movie?with_genres=28,12` | 400 | Passed. |
| Rating above ten | `/discover/movie?vote_average.gte=11` | 400, invalid value | **Failed:** 400, but parameter itself is unknown; current value validation is not deployed. |
| Invalid calendar date | `/discover/movie?primary_release_date.lte=2026-02-30` | 400, invalid value | **Failed:** 400, but parameter itself is unknown; current date validation is not deployed. |
| Root path | `/` | 404, proxy path error | Passed. |
| Account path | `/account` | 404, proxy path error | Passed. |
| Authentication path | `/authentication/token/new` | 404, proxy path error | Passed. |
| TV search | `/search/tv` | 404, proxy path error | Passed. |
| Non-numeric movie ID | `/movie/abc` | 404, proxy path error | Passed. |
| Zero movie ID | `/movie/0` | 404, proxy path error | Passed. |
| Unsupported method | `POST /search/movie?query=Inception` | 405, `Allow: GET` | Passed. |
| Missing upstream movie | `/movie/999999999` | 404, TMDB error | Passed; TMDB `status_code=34` and resource-not-found message. |

The proxy's unknown-path 404 and TMDB's missing-movie 404 were distinguished by
their JSON error bodies. Valid and invalid filter cases are both checked so that
an old deployment rejecting every filter cannot appear to pass current validation.

## Successful production retest

The same 34-case script was run after redeployment, with the same 2026-12-07
release cutoff. It passed **34/34**, failed **0**, and returned exit code **0**.
All successful responses had JSON content type and valid movie data.

| Previously failing case | Before | After deployment |
| --- | --- | --- |
| Combined discovery filters | 400 | 200; 20 results, rating >= 6, votes >= 100, release date <= cutoff. |
| Most-voted sorting (`vote_count.desc`) | 400 | 200; 20 results. |
| Highest-rated sorting (`vote_average.desc`) | 400 | 200; 20 results. |
| Minimum rating (`vote_average.gte=6`) | 400 | 200; 20 results. |
| Minimum votes (`vote_count.gte=100`) | 400 | 200; 20 results. |
| Release cutoff (`primary_release_date.lte=2026-12-07`) | 400 | 200; 20 results. |
| Rating above ten | 400, unknown parameter | 400, invalid value as expected. |
| Invalid calendar date | 400, unknown parameter | 400, invalid value as expected. |

All other 26 cases passed again: Search included Inception (27205); Trending,
plain genre Discover, Recommendations and Details returned valid data; invalid
requests returned the expected 400/404/405 responses; POST included `Allow: GET`;
the nonexistent movie returned TMDB's 404 with `status_code=34`.
The original unknown-parameter errors are gone for valid discovery filters.

## Android release configuration and automated checks

`frontend/app/build.gradle.kts` assigns the supplied production HTTPS URL to
`release`; debug and staging use the separate staging Worker. The existing
`ReleaseSecurityConfigurationTest` verifies the generated release URL has the
correct host, root path and no credentials/query parameters. It also checks that
debugging and HTTP logging are disabled and that an actual mocked request emits
no HTTP log lines.

The existing Retrofit `TmdbApiService.discoverMovies` sends the new rating, vote
count, date and sorting options. The API documentation describes their use in
onboarding's familiar-movie selection and Home discovery. The initial production
mismatch affected supported application requests; the successful post-deployment
retest verifies those options as well as basic endpoint availability.

| Check run on 2026-12-07 | Result |
| --- | --- |
| `npm test` in backend | Passed, 20 tests. Includes missing-secret 500, upstream-unavailable 502, current filter validation, and no upstream fetch on rejected requests. |
| `npm run typecheck` in backend | Passed. |
| Explicit production verification script | Initial: 26/34 passed. **After redeployment: 34/34 passed, exit code 0.** |
| Release live API tests and release security configuration tests | Passed; Gradle BUILD SUCCESSFUL. Existing live tests cover Search, Trending and Details; they do not cover Discover. |
| `git diff --check` | Passed for tracked edits at verification time. |

Commands, from the repository root unless noted:

```powershell
# In backend:
npm test
npm run typecheck

# From repository root:
node backend/scripts/verify-production.mjs
.\gradlew.bat :app:testReleaseUnitTest -PrunLiveTmdbTests --tests "*TmdbApiServiceLiveTest" --tests "*ReleaseSecurityConfigurationTest" -PuploadCrashlyticsMapping=false --console=plain
git diff --check
```

The live script uses the current UTC date as its release cutoff and Node's native
fetch. This run used Node.js v24.19.0; the project baseline is Node.js 22.
The script makes 34 sequential HTTP requests, needs no API key or Cloudflare login,
does not write response files, and returns exit code 1 if any case fails.
Ordinary `npm test` remains offline and CI does not run the script.

## Completion and handoff

The production redeployment and all 34 live checks have passed. The release
configuration, automated tests, secret evidence, active version and deployment
timestamp are documented above. No local proxy source correction was required.

The initial deployment attempt selected the contributor's personal Cloudflare
account and prompted to register a new workers.dev subdomain. Reauthorizing
Wrangler for the project account and explicitly selecting
`CLOUDFLARE_ACCOUNT_ID=3d754912d475e2b6dc5e4db1f84e81e3` resolved the account
selection issue; the existing production URL was retained. Future deployments
should verify the target account before proceeding.

The remaining repository steps belong to the contributor: review the diff,
stage/commit/push the verification files, and open the PR with `Closes #122`.
The PR requires another contributor's approval under the contribution rules.

The contributor performed the Cloudflare deployment. The assistant performed
read-only production checks and edited the verification script/documentation;
it did not stage, commit, push, create a PR or update the GitHub issue.
Signed APK installation and device sessions remain separate release checks
(#130/#131/#120).
