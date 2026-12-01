# STATUS: Wiz Bill Box 2.1.0 (6), branch `feat/item-details-2.1.0`

## Drift from the handoff (2026-12-01)
- `main` was at `4a2e095` as expected. The uncommitted en-US listing drafts ("Warranty & Bills") were superseded by `tools/aso/listings.py` and overwritten in the listing commit (as the handoff said); the untracked `icon-concepts/a-box-receipt-shield.png` is committed.
- Handoff said `baseline-prof.txt` was stale: it already wildcards the whole `com.wizlabs.billbox` package, so nothing was changed.
- Handoff said "no Rate row" and "WizReview present": WizReview existed but was never called. It is now wired (after a real save) and Settings has a "Rate Bill Box" row.
- **Baseline build failed offline** (open item PLAN §15.1): the Gradle cache lacked `kotlinx-coroutines-play-services:1.9.0`, `androidx.fragment:fragment:1.5.7` and 5 more. One online warm-up build fixed it; every later build ran `--offline`.
- The shared `wiz-update` master still showed a centred dialog: restyled the **master** (`D:\Claude Code\wiz-update`, now 1.1: bottom card, `hideCard()`, `WizReview` debug `FakeReviewManager`) and copied it here (`sync.sh` needs zsh, copied by hand, `diff -r` identical). Other apps pick it up at their next sync.
- `wiz-labs-handoff/sound-kit/` did not exist: built it (committed to `wiz-labs-handoff` `main`, commit `696ec11`).

## Decisions taken (no questions asked)
- Unknown `details` keys are kept inside the `details` map itself (no separate raw `extras` field): same effect, simpler.
- Chip values are stored as codes (`TYRE`, `FRONT_LEFT`, `GOLD`), shown translated.
- "Fitted on" is stored only when set; a Vehicle bill with a part type but no fitting date gets the invoice date on save.
- Haptics use `View.performHapticFeedback` (CONFIRM / REJECT / CLOCK_TICK / VIRTUAL_KEY) instead of `VibrationEffect.Composition`: composition needs the VIBRATE permission and PLAN says no new permission. Settings in SharedPreferences (`wizfeel`: `sounds_enabled`, `haptics_enabled`, `show_mascot`), not DataStore (no new dependency).
- Tally dizzy = SURPRISED + SHAKE (no 11th emotion). Tap pool = 5 reactions. EXCITED on the 10th bill, SURPRISED when a restore finds bills, PROUD (line "Details filed") on the first bill with item details.
- Sounds: cardboard knock + paper, G major pentatonic, 17 files / 85 KB. **Not auditioned by ear** (no audio in this session); structure, durations and budgets are checked by the generator.
- Odometer/weight labels carry the unit, values do not repeat it.
- 10 new UI locales: the 52 new strings + 165 of the 195 old strings are translated; the rest (long Drive/sign-in error texts, 3 of 5 plurals) fall back to English. Machine translation, not native-reviewed.
- Play icon: variant B (see `store-assets/ASO_NOTES.md`).

## Results (2026-12-01)
- Baseline (`main`, after warm-up): 89 tests PASS. Final: `:app:testDebugUnitTest` **130 tests, 0 failures** (41 new: ItemDetailsTest 17, FeelPolicyTest 11, TallyBrainTest +9, StringsParityTest 4).
- `:app:assembleRelease` PASS, unsigned APK **1.82 MB** (target 2.5 MB). Sound pack 85 KB in 17 files (limit 120 KB / 18).
- Greps: ads SDK `com.google.android.(libraries.ads|ump)` = 0; edge-to-edge forbidden list in `app/src` = 0 (`DialogProperties(decorFitsSystemWindows = false)` in the photo viewer is a Compose dialog property, not the deprecated View call); `enableEdgeToEdge()` is called before `setContent`.
- Launcher icon files, `ic_launcher_*` drawables and launcher label `Bill Box` are byte-identical to `main` (`git diff main` empty).
- Emulator `wiz35` (API 35, 1080x2400), debug build, demo data with 14 bills: Home light/dark, Detail with item details + same vehicle, Editor with tyre diagram, Settings "Sound and touch", Show Tally OFF, update card above the Add button (fake update), Arabic RTL Home / Search / Editor, font scale 2.0 detail: screenshots in `store-assets/qa/2026-12-01/`; 10 s Tally recording `tally-home-10s.mp4`; emotion sheet `store-assets/mascot/emotion-sheet.png` (10 emotions, light + dark).
- Performance (debug build on the emulator, NOT a phone): cold start `am start -W` 3114 / 3156 / 3168 ms (debug is slow; the 2.0.0 release median was ~2.1 s and the <1 s target is still NOT met); idle CPU 0.0 % after 20 s on Home; PSS 80.9 MB (2.0.0 debug: 78 MB). Jank and a 10-minute memory run not measured.
- Gates: contrast pairs unchanged from 2.0.0; new cards reuse the same tokens. Polish check vs top 3 rivals: new Item details card scored 9/10 (calm, mono numbers, hairline, tyre diagram); no live rival capture this session.

## NOT TESTED / NOT DONE
- NOT TESTED: Google sign-in and Drive sync of the new fields (emulator has no registered SHA-1); restore of an item-details bill from Drive; sounds by ear and haptic feel (emulator has no vibrator/audio check); silent/vibrate ringer behaviour (logic reads `AudioManager.ringerMode`, unit-tested policy only); TalkBack; reduce-motion run; API 26/29; tablet two-pane with same-vehicle list; the real Play review flow (only FakeReviewManager path coded).
- NOT DONE: 30 of 195 older strings and 3 plurals not translated in the 10 new locales (fall back to English); cold start <1 s; splash wordmark; native review of every machine translation; rival top-10 icon grid rebuild; localised screenshot sets (skipped per user).
- Known cosmetic: in Arabic, the amount in a list row can clip its last digit (seen before this release too); mono fields such as `195/55 R16` reorder in RTL text.
- Risk (handoff §10): a phone still on 2.0.0 that edits a 2.1.0 bill drops `details`, `warrantyTerms` and the Phones/Jewellery category. The release notes ask users to update every phone.

---
# Previous release: 2.0.0 (5)

# STATUS — Wiz Bill Box 2.0.0 (5), branch `redesign/wiz-bill-box-v2.0.0`

## Drift from the handoff (found 2026-11-26)
- `main` was at `b5cb8b4` as expected; `.gitignore` had the user's uncommitted `*.jks`/`*.keystore` lines. Left untouched and uncommitted.
- README said 1.0.1 (2) while the build was 1.1.0 (4): README corrected.
- CI secrets are `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (handoff said `KEYSTORE_FILE`). The workflow already works and was not changed; `app/build.gradle.kts` reads `KEYSTORE_FILE` (a path the workflow sets after decoding).
- No `STATUS.md`, no `hi-IN` listing and no wiz-update/ads module existed. `wiz-ads/sync.sh --no-sdk` and the stubs already existed (0.3), so nothing had to be built there.
- Old art was PNGs from `tools/StoreArt.java` (Java2D, yellow theme): deleted with the tool.

## Decisions taken (no questions asked)
- Kept `WizPalette` field names (accent = emerald, accentInk, warranty, warrantyInk) so existing call sites keep compiling. Light `bad` darkened to `#CC2020` (4.47:1 failed 4.5:1).
- Fonts: Manrope variable + IBM Plex Mono Medium, subset to Latin + ₹ with fontTools (84 KB total), from github.com/google/fonts (OFL). Licences in `store-assets/FONT_LICENSES.txt`.
- Icons: own 40-glyph stroke set in `ui/Icons.kt` with the same `Icons.Rounded.X` call shape; `material-icons-extended` removed.
- Icon concept A (filing box + receipt + shield) chosen from 3 (`store-assets/icon-concepts/`): matches Tally, reads at 48 px, B is a generic receipt like competitors, C is a generic security shield.
- Tally: receipt zig-zag is on the receipt's top edge (visible above the lid) rather than the bottom. Brain returns a `Line` key; UI maps it to strings (translatable).
- Save confirmation = Tally card at the bottom for 2.4 s (replaces the old full-screen receipt print). Old `ui/art/` removed.
- Notification dedupe uses SharedPreferences (`reminders`) so the receiver never writes `bills.json` while the app runs. A bill added with 5 days left gets only the 7-day reminder.
- N4 `bill.json` `files` entries carry `id,name,mime,driveId` (superset of `{name,mime}`); old readers ignore them.
- Editor Save looks muted when invalid but stays tappable, so errors can be shown inline.
- Two-pane (>=840 dp) disables shared-element hero transitions to avoid duplicate keys.
- Hindi strings are machine translation, not native-reviewed.
- Notification permission is asked on the first warranty save (Android 13+) and from Settings › Reminders.
- Fixed all-screen strings into resources (195 strings, 5 plurals, EN + hi).

## Results (2026-11-26)
- Baseline (main): `testDebugUnitTest assembleDebug` PASS.
- Final: `:app:testDebugUnitTest` 89 tests, 0 failures (includes shared wiz-ads / wiz-update tests); `:app:assembleRelease` PASS, unsigned APK 1.55 MB (limit 6 MB).
- Ads check: `grep -rE "com\.google\.android\.(libraries\.ads|ump)" app/src` = 0; releaseRuntimeClasspath has no ads/UMP SDK; merged permissions: INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED (no AD_ID).
- Emulator `wiz35` (API 35, 1080x2400): Home, Detail, Editor (photo, PDF), Settings, Expiring filter, search, Hindi + dark verified by screenshots (`store-assets/raw/`, `store-assets/qa/2026-11-26/`).
- N3 verified: with a mixer bill ending in 4 days and a washer in 16 days, firing `ReminderReceiver` posted "Warranty ends in 4 days" and "…in 16 days" (shade screenshot). The 10:00 alarm was armed for next day (`dumpsys alarm`).
- Contrast (ratio): light text/bg 16.4, muted/bg 5.2, accentInk/bg 4.8, warrantyInk/surface 5.5, warn/bg 4.8, bad/bg 5.0 (after fix); white on emerald 3.4 (large bold text only); dark text 17.2, muted 7.1, onPrimary/primary 8.4, warn 8.4, bad 6.9.
- Performance (emulator, NOT a phone): release APK signed with the debug key, speed-profile, empty data: cold start `am start -W` 1.7–2.6 s (median ~2.1 s) — the 1200 ms target is NOT met on this emulator; debug first launch with data was 1.47 s. Debug PSS 78 MB. Jank and idle CPU on release not measured (debug jank on the emulator is meaningless).

## NOT TESTED / NOT DONE
- NOT TESTED: Google sign-in and Drive sync (emulator lacks the registered SHA-1; test on the user's phone with a Play- or upload-signed build). Restore, conflict rule and Drive-bin delete rely on unchanged `BillRepository` rules plus new PDF handling that has only unit-level coverage.
- NOT TESTED: tapping a reminder opens the bill; reboot re-arm; picking a PDF via the system picker (seeded PDFs only); camera capture; tablet two-pane; RTL (`ar`); 200 % font; TalkBack; reduce-motion run; API 26/29 devices; icon on real launchers/themed icons.
- NOT DONE: splash branding wordmark image (needs vector text; the splash shows the animated icon only). `baseline-prof.txt` not regenerated. Release cold-start target (see above). Native review of Hindi.
- Tablet/other-locale screenshots: none made (none existed).
