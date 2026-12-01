# SONNET → HAIKU handoff: Wiz Bill Box 2.1.0 (6)

## Changes summary
- Item details (Vehicle: vehicle no., part, tyre position with a small car diagram, brand, size, odometer, fitted on; Electronics/Phones: brand, model, serial/IMEI; Jewellery: item, metal, purity, weight, HUID), warranty terms (200 chars) on every bill, "Same vehicle" list, search and CSV (`warranty_terms`, `details` appended) cover them; new categories Phones, Jewellery (14).
- Tally: 10 emotions (+EXCITED, +SURPRISED), eyebrows on all, 5-reaction tap pool, Show Tally switch; Brain events (10th bill, first details, restore).
- Sounds + haptics: `WizFeel` (17 OGG sounds, 85 KB, `res/raw/sfx_*.ogg`), Sounds / Vibration / Show Tally switches in Settings; old `Haptics` removed. New shared tool `wiz-labs-handoff/sound-kit/`.
- Edge-to-edge theme cleanup, "Rate Bill Box" row, `WizReview` wired after a save, update card restyled in the shared master and synced (bottom card, Home only, above the Add button), `item_details` added to no-ad screens.
- 12 UI languages (10 new, machine translation, `resourceConfigurations` updated), 12-locale Play listing (20 fastlane folders), landing page in 12 languages, privacy policy (item details, sounds), README, STATUS, ASO_NOTES.
- Play icon replaced (variant B); screenshot 8 replaced by a real capture, screenshot 1 re-rendered with the new caption. Launcher icon files and label untouched.

## Branch + SHA
`feat/item-details-2.1.0` (from `main` @ `4a2e095`). Code + assets @ `42eb0f5`; later commits are docs only (this file, the Haiku prompt, STATUS, `.gitignore`). NOT merged.

## `git diff --stat 4a2e095...HEAD`
218 files changed, 6286 insertions(+), 267 deletions(-) at `42eb0f5` (mostly listing text, locale strings, QA images). Run `git diff --stat 4a2e095...HEAD` for the full list.

## Assets
- Replaced: `store-assets/icon-512.png`, `fastlane/metadata/android/en-US/images/icon.png` (Play icon B), `store-assets/screenshots/1.png` + `8.png`, `store-assets/raw/8.png`, `fastlane/.../en-US/images/phoneScreenshots/1.png` + `8.png`.
- New: `store-assets/icon-concepts/{play-a,play-b,play-c}.{svg,png}`, `current-flat.*`, `compare-play.png`; `store-assets/mascot/emotion-sheet.png`; `store-assets/qa/2026-12-01/*`; `store-assets/ASO_NOTES.md`; `app/src/main/res/raw/sfx_*.ogg` (17); `values-{es,pt-rBR,in,ar,ru,tr,vi,fr,de,bn}/`; 18 new fastlane locale folders; landing pages `{hi,es,pt-br,id,ar,ru,tr,vi,fr,de,bn}/index.html`.
- Unchanged on purpose: feature graphic, screenshots 2 to 7, launcher icon + label. Nothing deleted. No localised screenshot sets exist (Play falls back to the default set).

## Build facts
applicationId `com.wizlabs.billbox` · versionName `2.1.0` · versionCode `6` · minSdk 26 · targetSdk 36 · compileSdk 36 · signing: CI secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (workflow unchanged; `app/build.gradle.kts` reads `KEYSTORE_FILE`).

## Commands + results
- `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug` PASS, **130 tests, 0 failures** (baseline 89).
- `gradle --offline --no-daemon :app:assembleRelease` PASS, unsigned APK **1.82 MB**.
- The first baseline needed ONE online warm-up (missing cached deps, see STATUS.md); everything after ran offline. Haiku's machine may hit the same on first build.

## Emulator checklist (evidence in `store-assets/qa/2026-12-01/`)
PASS 9: Home light, Home dark, Detail with item details + same vehicle, Editor with tyre diagram, Settings sound/touch, Show Tally OFF, update card (fake update, Home only, above Add button), Arabic RTL Home/Search/Editor, font scale 2.0 detail.
FAIL 1: cold start (debug 3.1 s on emulator; target <1 s not met, known since 2.0.0).
NOT TESTED 8: Google sign-in + Drive sync of the new fields, Drive restore of an item-details bill, audio by ear, haptic feel, silent/vibrate behaviour on device, TalkBack, API 26/29, tablet two-pane with same-vehicle.

## Acceptance (handoff §9)
Unit tests (Codec 2.0.0 json, round-trip, unknown keys kept, unknown category to null; CSV columns at end; search hits IMEI/HUID/vehicle no.; validators; TallyBrain events; AdsSetupTest): all PASS. APK 1.82 MB (≤2.5 PASS), sound pack 85 KB (≤120 PASS), every listing field within limits PASS (`store-assets/LISTING_COUNTS.md`), cold start FAIL (known).

## Wiz Standard (PLAN §2.0), "Met when" evidence
S1 Mascot: MET (emotion sheet + 10 s recording, 10 emotions, eyebrows, tap pool, Brain tests, toggle). S2 Sounds: MET (pack in `res/raw`, switch works; audio not auditioned by ear). S2h Haptics: MET in code (`WizFeel`, paired with every slot, switch; old Haptics removed; feel NOT TESTED on a device). S3 Colour: MET (self-scored, no live rival capture). S4 Design/localisation: PARTIAL (gates in STATUS.md; 30 older strings and some plurals fall back to English in 10 locales). S5 Motion + edge-to-edge: MET (grep = 0, screenshots in qa/). S6 Update card + rating + Rate row: MET (card checked with the fake update; real Play review flow NOT TESTED). S7 Ads-ready: MET (grep = 0, `AdsSetupTest` green). S8 Icon: MET (launcher untouched, 3 Play concepts logged). S9 ASO + art: MET (8 captures, counts file). S10 Version/changelog/privacy: MET.

## Permissions diff
None. Merged manifest permissions still INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED (no AD_ID, no VIBRATE).

## Data collected / shared
Unchanged: nothing reaches Wiz Labs. New item details (IMEI, vehicle no., HUID) are stored only in the user's bill files and own Google Drive (`Codec.kt` `details` / `warrantyTerms`). Play services update/review checks as before. **Data safety: no change.**

## Privacy
URL https://therealwiz007.github.io/Wiz-Bill-Box/privacy-policy.html. `privacy-policy.html` (root) and `app/src/main/assets/privacy-policy.html` both updated, identical, effective 1 December 2026 (2.1.0). The public Pages copy updates when `main` is pushed.

## Listing
`fastlane/metadata/android/<locale>/{title,short_description,full_description}.txt` + `changelogs/6.txt` for en-US, hi-IN, es-419, pt-BR, id, ar, ru-RU, tr-TR, vi, fr-FR, de-DE, bn-BD and copies en-AU, en-CA, en-IN, en-GB, es-ES, es-US, pt-PT, fr-CA. Counts in `store-assets/LISTING_COUNTS.md` (en-US title 30, short 79, full 2346, notes 215). 10 locales are machine translation; keywords not autocomplete-verified (`ASO_NOTES.md`).

## Known issues
Cold start; Arabic list amount can clip a digit (also before); mono fields reorder in RTL; 2.0.0 phones drop details on edit (update all phones); sounds not auditioned by ear.

## Release instructions
Track **Production** (as release 5). **Release 5 is still in Production review: wait until it is approved, otherwise release 6 replaces it** (PLAN §13.3). Release name `6 (2.1.0)`. Notes: `fastlane/metadata/android/<locale>/changelogs/6.txt` (all under 500 chars). Declarations unchanged (Ads = No, Data safety unchanged, Drive `drive.file`, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED). Replace the icon in the default listing and every translated listing with its own graphics; replace only screenshots 1 and 8 in the default listing (others unchanged; feature graphic unchanged). Paste titles/shorts/fulls via "Import a file" zip (§13.3), spot-check hi-IN and ar.

## Decisions
See STATUS.md "Decisions taken". Key ones: haptics via `performHapticFeedback` (no VIBRATE permission); settings in SharedPreferences; shared `wiz-update` master restyled to the bottom card; unknown detail keys kept in the `details` map; Play icon variant B.
