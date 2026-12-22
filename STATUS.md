# STATUS: Wiz Bill Box 2.4.0 (9), branch `feat/billbox-2.4.0` (from `aso/keyword-round-2026-12-20` tip 2344416)

## Drift from the handoff (2026-12-23)
- main is stale (2.2.0); the 2.3.0 OCR work and the 2026-12-20 keyword round live on the aso branch, so the feature branch is cut from it. Haiku merges aso + feature branch into main.
- Local store is ONE JSON file (`bills.json`), no Room: "DB migration additive" = new JSON keys with defaults (old files load, tested).

## Decisions taken (no questions asked)
- Due bills are a separate list (`DueBill`), named "due bills" in UI, so they never mix with receipt "bills" or warranties.
- Repeat: Once / Monthly / Quarterly / Yearly with an anchor day (31 Jan -> 28 Feb -> 31 Mar). Mark paid rolls to the next date, keeps a payment history, Undo last payment.
- Reminders reuse the daily 10:00 check: 3 days, 1 day, day-of; own channel `bill_due`; Settings switch; permission asked once on first due bill.
- UI text is plural-free (number + shared "days" word, "Due today/tomorrow", "Overdue since yesterday").
- Drive: all due bills in one `due-bills.json` (appProperties wizKind=dueBills), merged by id, newer updatedAt wins, tombstones for deletes. Sync failure never blocks bill sync. Sign out keeps due bills + currency (device-local).
- Currency: INR default, label only (no conversion); INR keeps Indian grouping, others use phone locale. 10 currencies.
- Backup: ZIP (`backup.json` + photos + docs), zip-slip safe, never overwrites existing media, restore only adds or replaces with newer.
- Rating N=5 tier: success moments = bill saved and due bill Paid.
- WizEdgeToEdge copied from PDF Master replaces enableEdgeToEdge.
- Large font fixes: filter tabs 2x2, stat values capped at 1.3x, due cards stack the amount under the name, Arabic amount no longer clipped, RTL amount isolated.
- Mock GPS skipped in "More Wiz apps" (no icon art).
- Standard rows picked: S5, S6c, S10, S11, S12 (existing). Standard debt: S1/S2/S2h mascot+sound polish, S4 audit, premium bar, TalkBack, tablet layout, API 26 run, pseudo-locales, PDF export, subscription-specific UI.

## Results (2026-12-23)
- 207 unit tests, 0 failures (163 old + 44 new). Release APK 43.15 MB (all ABIs, debug-signed local), AAB 23.24 MB (was 24.2). Release-code cold start on emulator median 730 ms (686-945).
- Emulator wiz35 API 35: upgrade from 2.3.0 data kept 14 bills; due list states, Mark paid, Undo, reminder notification, widget, backup save+restore, dark, ar RTL, font 2.0. dumpsys versionName 2.4.0 / versionCode 9 after every install. Shots: `store-assets/qa/2026-12-22/`.
- Edge-to-edge: app source = 0 deprecated calls; remaining in built APK are LIBRARY-INTERNAL (androidx.core, Play core).

## NOT DONE / NOT TESTED
- Live Drive sync of `due-bills.json` (airplane mode, demo-mode file; merge unit-tested only). Real phone, API 26, tablet, TalkBack, en-XA/ar-XB, permission-denied path, reduce motion, rotate. 10 languages of the new strings and 18 of the release notes are machine translation, not native-reviewed. Baseline profile not regenerated.
- Listing text still says "Is it a bill payment reminder? No. It does not track due dates or payments." (full_description + Pages FAQ). Now false. Left unedited per handoff; Opus to rewrite.

---
# 2.3.0 work in progress (2026-12-18): growth + OCR
- OCR "Fill amount and date from photo" (BillEditor chip, `data/ReceiptReader.kt`, `engine/ReceiptParser.kt`): **bundled** ML Kit `com.google.mlkit:text-recognition:16.0.1` chosen by the user. The unbundled Play-services variant could not download its model on the emulator and would fail on a first offline scan. Cost: release AAB 5.0 MB -> 24.2 MB (Play serves per-ABI splits), release APK 2.7 MB -> 45 MB universal.
- Offline-cache pins in `app/build.gradle.kts`: `play-services-mlkit-text-recognition-common:19.1.1`, `appcompat:1.7.1`, `fragment:1.8.9`; one online warm-up build was needed.
- Emulator check (API 35, synthetic receipt): date 12 Nov 2026 and amount 69108.20 filled correctly. Parser fix for two-column text (labels first, numbers after) + test; 163 tests, 0 failures. NOT tested: real camera photos of printed bills, low light, Hindi bills.
- ASO: en/hi listings rewritten (title `Wiz Bill Box: Warranty Tracker`), 8 India-language listings (`tools/aso/india_listings.py`, machine translation), 8 site guides (`guides/`), `marketing/` kit. The listing text does not claim a "scanner" until 2.3.0 ships; add it to the short description then.
- Version bumped to 2.3.0 (8); `changelogs/8.txt` in 28 locale folders (`tools/aso/release_notes_8.py`). Review prompt (WizReview, 5 uses / 3 days, never with update card) and the warranty-card share button already exist and were left unchanged. NOT done: "More Wiz apps" tile in the other 5 Wiz apps (separate repos). Signed AAB must come from CI; local AAB is unsigned (24.2 MB).

---
# STATUS: Wiz Bill Box 2.2.0 (7), branch `feat/bill-box-2.2.0` (from main c554171)

## Drift from the handoff (2026-12-12)
- Handoff said the sound pack lacked a thunk and a warranty bell: `res/raw` already holds the 17 OGGs including `sfx_warranty_bell.ogg`, `sfx_bill_saved.ogg`, `sfx_mascot_signature.ogg`; `Slot.WARRANTY_BELL` and the Sound Card exist. No new sounds generated; the bell now plays when an alert (notification or widget) opens a bill.
- Glance (widget library) is not in the offline cache: the widget is a classic RemoteViews `AppWidgetProvider`.
- ML Kit text recognition (unbundled and bundled) is not fully cached (`play-services-mlkit-text-recognition-common:19.1.0`, `androidx.appcompat:appcompat:1.7.0` missing): **OCR NOT DONE** per the handoff rule. Only the pure parser `engine/ReceiptParser.kt` + 12 tests remain (no caller).
- `baseline-prof.txt` already wildcards the whole `com.wizlabs.billbox` package: nothing regenerated.
- Compose 1.9+/activity 1.12+ were not in the offline cache: ONE online warm-up build (BOM 2026.06.01, same stack as Wiz Net Speed), all later builds `--offline`. `profileinstaller` stays 1.4.0 (1.4.1 not cached).
- The Pages landing pages were regenerated by `tools/build_site.py` from `tools/aso/listings.py`; beyond the new footer email they picked up listing text that was stale in the repo.

## Decisions taken (no questions asked)
- Contact email valvetecho77@gmail.com everywhere (user rule 2026-12-12); `grep -r blazewiz[o]fficial` = 0.
- Currency stays rupee with Indian digit grouping (`Fmt.rupees`) in every new screen (app is rupee-only).
- Unknown top-level `bill.json` keys are kept in `Bill.extras` (JSON text) and written back first on save; known keys can never be shadowed. Push downloads the remote bill.json and uses `Codec.mergeForPush` (remote as base, overlays the phone's known fields, keeps photo/file sub-keys of matching ids) so an older phone cannot drop a newer phone's fields.
- Startup: the repository starts empty and loads from disk on IO behind the splash screen (`splash.setKeepOnScreenCondition { !vm.loaded.value }`); warranty alarms scheduled on IO.
- `-PdebugSignRelease` Gradle flag (local only) signs the release build with the debug key so a release-code build can be installed and timed; CI/publish builds never use it.
- Share card saved in `cacheDir/camera` (existing FileProvider path, no new provider), 1080x1350, Tally PROUD, Play link `...&referrer=utm_source%3Dshare%26utm_medium%3Dbillbox`; amount and photo only when ticked.
- More Wiz apps lists only our own live apps (Dip Charts, Fuel Density, GPS Camera, PDF Master, Photo Fit); icons are local webp copies; market:// with web fallback.
- Widget: next warranty (name, days, date), refreshed from `WarrantyAlarms.schedule` and DATE/TIME/TIMEZONE broadcasts; click opens that bill. Shortcuts: Add bill, Warranties ending soon (route extra).
- Strings: all 12 locales complete (30 older + 2.2.0 strings and plurals); hi hand-written, 10 machine translations (marked in `tools/i18n/locales_v22.py`); parity test now also checks every English string and plural exists in every locale.
- wiz-update synced from the master (1.2) by copy; the master was not touched.
- Hindi has no extra work; widget label shown by the launcher is the app label "Bill Box".

## Results (2026-12-12)
- Tests: baseline 130 -> **162, 0 failures** (new: SyncSafetyTest 9, MonthlySummaryTest, ReceiptParserTest, parity test); `assembleRelease` + `bundleRelease` PASS.
- Size: AAB 4,330,681 B (main) -> **5,005,164 B** (+675 KB: Compose BOM, 5 family icons, strings in 12 locales); release APK 1.82 MB -> 2.13 MB.
- Cold start (release code signed with debug key, emulator wiz35, empty data/welcome state, `am start -W` TotalTime, 5 runs): before (main) speed-profile 664/433/492/462/482 = median 482 ms, after `compile --reset` median 534 ms; after (2.2.0) speed-profile 734/620/601/620/651 = median 620 ms, reset 703/562/587/659/565 = median 587 ms. All <1000 ms. The after numbers were taken while another process was also using the emulator, so about 100 ms is probably noise; not measured on a phone or with the demo data (non-debuggable build cannot be seeded).
- Idle CPU 0.2 % after 20 s (`store-assets/evidence/idle-cpu-after.txt`).
- Edge-to-edge (PLAN S5): app code grep = 0 deprecated calls (unchanged). Release APK dex scan before/after in `store-assets/evidence/e2e-callers-*.txt`: remaining callers of `setStatusBarColor`/`setNavigationBarColor`/`setSystemUiVisibility`/`setDecorFitsSystemWindows` are inside `androidx.activity` (EdgeToEdgeApi26/29/35), `androidx.core` (WindowInsetsControllerCompat, WindowCompat) and Play core (`PlayCoreDialogWrapperActivity`), version-gated library code; libraries updated to the newest cached versions (activity 1.13.0, core 1.17.0, splashscreen 1.2.0, BOM 2026.06.01). Verdict: **LIBRARY-INTERNAL**, cannot be fixed from our source; the Play recommendation may persist until those libraries stop calling them.
- R8 (PLAN S5): `configuration.txt` shows `proguard-android-optimize.txt`, no `-dontoptimize`, `-allowaccessmodification` present, no broad `-keep` (only library consumer rules); `proguard-rules.pro` is a comment. Nothing of ours blocks optimisation; `android.enableR8.fullMode=true` set explicitly. Haiku re-checks the Play recommendation after the upload.
- Permissions: none added (manifest diff = widget receiver + shortcuts meta-data). Ads SDK grep = 0.
- Contrast: `store-assets/evidence/contrast-check.txt` (widget + theme pairs, light and dark, all >=5.1:1).
- Emulator (API 35, debug build, 14 demo bills; install lines in `store-assets/qa/2026-12-12/install-check.txt` and `store-assets/evidence/install-check-after.txt`: versionCode=7 versionName=2.2.0): shots in `store-assets/qa/2026-12-12/`: home with This month card, monthly summary, warranties ending, detail with Share warranty card, share card sheet + Android share sheet, Settings (Send feedback + More Wiz apps), More Wiz apps, Arabic RTL home, font 2.0 home, update card, widget picker + widget on home, shortcuts (warranties, add bill). Widget click opens the bill; shortcuts open the right screen.

## NOT DONE / NOT TESTED
- NOT DONE: OCR amount/date reader from a photo (ML Kit not cached; parser + tests only). Handoff build item and its UI shot (OCR prefill confirm) therefore missing.
- NOT DONE: Play edge-to-edge and R8 recommendations cannot be proven cleared from here (library-internal calls remain).
- NOT TESTED: Google sign-in / Drive sync of extras with a real account (emulator has no SHA-1; covered by `SyncSafetyTest` unit tests incl. mixed-version merge); API 26, tablet, TalkBack, pseudo-locales, reduce motion, notification delivery on a phone, Send feedback with a mail app, phone cold start with real data.
- Known (pre-existing, standard debt): at font 2.0 the older stat tiles and filter tabs wrap mid-word and the Spent amount clips; the new cards are fine.
- Standard debt unchanged from 2.1.0: S1, S2, S2h (new This month tick added), S3, S4, S6c rating tier, premium bar, 6-group audit, TalkBack.
- Risk (mixed versions): a phone still on 2.1.0 or older that edits a bill keeps its own known fields, but cannot keep keys it does not know; 2.2.0 phones keep unknown keys.

---
# Previous release: 2.1.0 (6)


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

## KPIs 2026-12-22 (Haiku pull)

| Date | Production (live) | Alpha / closed | Review / publishing | Installs 28 d (card) | Device acq. 28 d | Conversion 90 d | Avg rating | Crash | ANR | Vitals recs | Gaps |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 2026-12-22 | 8 (2.3.0) 100 % since Dec 18, install base 66.67 % | 5 (2.0.0) 0.00 % | no unpublished changes | 4 | 3 (-84 %) | 39.34 % | n/a | n/a | n/a | 3: edge-to-edge display / deprecated edge-to-edge APIs / R8 | |

