# HAIKU release report: Wiz Bill Box 2.2.0 (7)

Date: 2026-12-12. Status: **SENT for review (2026-12-12), Production staged 20 %.** Publishing overview: "Changes in review", Production / 7 (2.2.0) / Start staged rollout at 20%. Sent once.

## Version and build
- applicationId `com.wizlabs.billbox`, versionName 2.2.0, versionCode 7, minSdk 26, targetSdk 36, compileSdk 36 (`app/build.gradle.kts`).
- Branch `feat/bill-box-2.2.0` @ `fd15950` (Opus cleared), merged `--no-ff` into `main` as `d146a70` (main was `c554171`), pushed to origin.
- Unit tests (`:app:testDebugUnitTest`, offline): 162 run, 0 failures, 0 errors, 0 skipped (JUnit XML).
- `:app:assembleRelease` + `:app:bundleRelease` (local, offline): BUILD SUCCESSFUL.
- CI run 48934351753 "Wiz Bill Box - Production APK and AAB" on `d146a70`: success.

## AAB
- CI artifact `Wiz Bill Box (2.2.0) AAB`, copied to `dist/ci/Wiz Bill Box (2.2.0).aab` (5,005,180 bytes, git-ignored). SHA-256 prefix `7790398fd71578ed`.
- Signer (jarsigner -verify -certs): `CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN`. "jar verified".
- versionCode 7 / 2.2.0: Play Console bundle table shows `7 (2.2.0)`, API 26+, target SDK 36.
- Upload size 5.0 MB, so no split upload.

## Checks
- Old contact email: `grep -ril blazewiz[o]fficial` excluding build/, .git, dist/ = 0 files.
- Deprecated edge-to-edge calls in app source = 0. In the release dex, `setStatusBarColor`, `setNavigationBarColor` and `setDecorFitsSystemWindows` still appear once each. These are library-internal per Opus (accepted debt, fix planned 2.3.0). Play's recommendation items are not yet re-read (see below).

## Play Console (Wiz Dev profile, deviceId 0b464a84-c774-41d6-ad53-0b962fb0e7cd, dev account 5669646636695105274)
- Bill Box app id 4972587417976440817. Production: 6 (2.1.0) stays live. Release 7 is in the Production release, with only bundle 7 included (6 is "Not included").
- Release name `7 (2.2.0)`. Release notes: 20 of 20 languages, from `fastlane/metadata/android/*/changelogs/7.txt` (6160 chars).
- Listing, graphics, title, Data safety and app content: not touched.
- Warning shown on the review page: "native code, no debug symbols uploaded". Non-blocking, noted.
- Publishing overview: "Changes not yet submitted for review", "Submit 1 change for review" not clicked. The change reads "Start full rollout" for 7 (2.2.0).

## Blocker (resolved)
- The staged roll-out field sits on the Preview step (Create release → Next → Release review), in the "Staged roll-out" section under Release notes: "Roll-out percentage" + "Country availability". Earlier I stopped because I only looked on the first pages.
- To reach it, the unsent draft 7 (2.2.0) (release id 3) was discarded (it was our own unsent draft; bundle 7 stayed in the artifact library). A new release (id 4) was created from the library bundle 7, with the same notes (20 of 20) and release name 7 (2.2.0), then set to 20 %.

## Old blocker note (superseded)
- Play's change line says "Start full rollout" for 7 (2.2.0). I could not find a staged rollout (20 %) control on the Create release, Review, Release details or Publishing overview pages. The kebab on the change offers only "View change".
- Per the brief, a stop: no send, no rollout change, no work-around. A human or Opus must set staged 20 % and then send once.

## Store contact email
- Dip Charts (4972488487549639708): Store listing contact details → valvetecho77@gmail.com, "Change published". Name, title and Production track untouched. **Done (y).**
- Bill Box (4972587417976440817): Store listing contact details → valvetecho77@gmail.com, "Change published". **Done (y).**

## Edge-to-edge / R8 recommendations
- Not yet read: the release has not been sent, so Play has not processed the recommendations. Re-check after the send.

## Production status
- 6 (2.1.0) live at 100 %. 7 (2.2.0) not sent. 20 % → 100 % waits for the send.

## Edge-to-edge / R8 recommendations
- Not shown yet after the send (Play processes them later). Re-check in Publishing overview / release page and record here.
