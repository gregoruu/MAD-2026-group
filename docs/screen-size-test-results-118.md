# Screen-size testing (#118)

**Issue:** [#118](https://github.com/gregoruu/MAD-2026-group/issues/118)  
**Date:** 2026-12-13  
**Build:** signed release 1.0 (2), the [selected release candidate](release-candidate-130.md).

## Configurations

Both sizes were tested on the Pixel 6 emulator with Android 14 (API 34), using display-size overrides, portrait orientation and the default font size. They match the compact and medium layouts in [the design specification](design-specs.md#6-layouts-for-two-screen-sizes).

| Configuration | Size | Navigation |
| --- | --- | --- |
| Compact | 412 × 917 dp (824 × 1834 px, 320 dpi) | Bottom navigation |
| Medium | 700 × 840 dp (1400 × 1680 px, 320 dpi) | Navigation rail |

## Results

| ID | Test | Compact | Medium |
| --- | --- | --- | --- |
| TC-01 | App launch | Pass | Pass |
| TC-02 | Onboarding / Your Taste: all three steps and saving | Pass | Pass |
| TC-03 | Home: Top Pick and recommendations | Pass | Pass |
| TC-04 | Search: find a movie and open it | Pass | Pass |
| TC-05 | Genres: browse genres and open a movie | Pass | Pass |
| TC-06 | Movie Details: information and scrolling | Pass | Pass |
| TC-07 | Like and unlike | Pass | Pass |
| TC-08 | Add to and remove from Watch Later | Pass | Pass |
| TC-09 | Mark as watched | Pass | Pass |
| TC-10 | My Movies: three tabs, movies and counts | Pass | Pass |
| TC-11 | Navigation and back navigation | Pass | Pass |
| TC-12 | About: information and scrolling | Pass | Pass |
| TC-13 | Layout: no overlap, unintended clipping or inaccessible controls | Fail (D01) | Fail (D01) |
| TC-14 | Saved movies and preferences after restarting the app | Pass | Pass |

## Test notes

- Compact: completed initial setup with Action, Inception and a 7+ minimum rating. Medium: edited all three Your Taste steps and saved Action + Sci-Fi, Inception + Interstellar and an 8+ minimum rating.
- Used Interstellar for search and movie actions, and opened The Shawshank Redemption through Drama to check a longer title, synopsis and scrolling.
- Checked all three My Movies tabs. Liked contained both films (2), Watch Later contained The Shawshank Redemption (1), and Watched contained Interstellar (1). Marking Interstellar as watched removed it from Watch Later.
- Stopped and relaunched the app at each size. The saved films, counts and preferences remained.
- Verified bottom navigation in compact and navigation rail in medium, three/five movie columns, two/three genre columns and one/two saved-movie columns. No app crash was observed during these checks.

## Discovered issue

**D01 — Search results remain behind the keyboard (TC-13).** Confirmed on both compact and medium.

1. Open Search and enter `Interstellar`, keeping the keyboard open.
2. Scroll the results to the end.
3. The last row and **Load more** remain behind the keyboard; further scrolling does not reveal them.
4. Dismiss the keyboard: the last row and **Load more** become visible and accessible.

Expected: the list should allow the last results and **Load more** to scroll above the open keyboard. Workaround: dismiss the keyboard. This issue was recorded without changing the app.

Evidence at the same scroll position before and after dismissing the keyboard:

| Configuration | Keyboard open | Keyboard closed |
| --- | --- | --- |
| Compact | [Open](evidence/screen-sizes-118/compact-search-bottom-keyboard.png) | [Open](evidence/screen-sizes-118/compact-search-bottom-no-keyboard.png) |
| Medium | [Open](evidence/screen-sizes-118/medium-search-bottom-keyboard.png) | [Open](evidence/screen-sizes-118/medium-search-bottom-no-keyboard.png) |

## Screenshots for review

| View | Compact | Medium |
| --- | --- | --- |
| Onboarding / Your Taste, step 1 | [Open](evidence/screen-sizes-118/compact-onboarding-1.png) | [Open](evidence/screen-sizes-118/medium-your-taste-1.png) |
| Onboarding / Your Taste, step 2 | [Open](evidence/screen-sizes-118/compact-onboarding-2.png) | [Open](evidence/screen-sizes-118/medium-your-taste-2.png) |
| Onboarding / Your Taste, step 3 | [Open](evidence/screen-sizes-118/compact-onboarding-3.png) | [Open](evidence/screen-sizes-118/medium-your-taste-3.png) |
| Home and navigation | [Open](evidence/screen-sizes-118/compact-home.png) | [Open](evidence/screen-sizes-118/medium-home.png) |
| Home recommendations, scrolled | [Open](evidence/screen-sizes-118/compact-recommendations.png) | [Open](evidence/screen-sizes-118/medium-recommendations.png) |
| Search with keyboard | [Open](evidence/screen-sizes-118/compact-search-keyboard.png) | [Open](evidence/screen-sizes-118/medium-search-keyboard.png) |
| Genres | [Open](evidence/screen-sizes-118/compact-genres.png) | [Open](evidence/screen-sizes-118/medium-genres.png) |
| Movie Details | [Open](evidence/screen-sizes-118/compact-details.png) | [Open](evidence/screen-sizes-118/medium-details.png) |
| Longer Movie Details, scrolled | [Open](evidence/screen-sizes-118/compact-details-scrolled.png) | [Open](evidence/screen-sizes-118/medium-details-scrolled.png) |
| My Movies, Liked | [Open](evidence/screen-sizes-118/compact-my-movies-liked.png) | [Open](evidence/screen-sizes-118/medium-my-movies-liked.png) |
| My Movies, Watch Later | [Open](evidence/screen-sizes-118/compact-my-movies-watch-later.png) | [Open](evidence/screen-sizes-118/medium-my-movies-watch-later.png) |
| About | [Open](evidence/screen-sizes-118/compact-about.png) | [Open](evidence/screen-sizes-118/medium-about.png) |
