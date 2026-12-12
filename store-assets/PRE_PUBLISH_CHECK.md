# Pre-publish check: Wiz Bill Box 2.2.0 (7), branch feat/bill-box-2.2.0
Markers: PASS / FAIL / NOT DONE / NOT TESTED / N/A only. Filled by Sonnet 2026-12-12; evidence paths are relative to the repo root.

# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- [x] PASS (Opus session ran Sonnet build; Haiku publish follows) | One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
- [x] PASS (answers were in the handoff; contact email decision logged in STATUS.md) | Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
- [x] PASS (wiz-update 1.2 copied from master (src + tests, diff identical); Wiz Kit rows reused (WizFeel, tally)) | Shared code copied from the Wiz Kit (§4.1); new kits added to the table.

## Step 1. Repo and version (§3, §4)
- [x] PASS (branch feat/bill-box-2.2.0 from main c554171, pushed without force; no keys/generated files committed) | Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
- [x] PASS (versionCode 7 / 2.2.0 in app/build.gradle.kts; README line; fastlane changelogs/7.txt in all 19 locale dirs (max 324 chars)) | versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
- [x] PASS (grep -r blazewiz[o]fficial (excluding build/, .git) = 0 files; email in Send feedback, privacy policy root + assets, landing pages footer. Play store contact email: Haiku step (see HAIKU_COPY_PASTE_PROMPT.md)) | Contact email = valvetecho77@gmail.com everywhere; `grep -r blazewiz[o]fficial` (excluding build/) = 0; Play store contact email updated (PLAN §14).
- [x] PASS (store-assets/qa/2026-12-12/install-check.txt (debug) and store-assets/evidence/install-check-after.txt (release): versionCode=7 versionName=2.2.0 lastUpdateTime logged after every install) | Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` versionName/versionCode/lastUpdateTime = this build (line logged) (PLAN §14).
- [x] PASS (applicationId com.wizlabs.billbox unchanged; minSdk 26, target/compile 36; STATUS.md updated; CI unchanged (APK/AAB artifacts)) | applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.

## Step 2. Build and signing (§4)
- [x] PASS (162 tests, 0 failures (testDebugUnitTest); assembleRelease + bundleRelease PASS; R8 full mode explicit; baseline-prof.txt already wildcards com.wizlabs.billbox; reportFullyDrawn unchanged) | Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
- [x] PASS (no new dependency outside the cache except one online warm-up for the Compose BOM / activity-compose bump (justified in STATUS.md); no icons-extended/Lottie/Rive; AAB 5.0 MB (<10 MB)) | No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
- [ ] NOT TESTED: CI signing not run from this session (local release signed with the debug key only for timing, never shipped); Haiku verifies the CI AAB | CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.

## Step 3. Wiz Standard (§2.0): rows picked for this release
- [x] PASS (regular update: S5 (edge-to-edge/R8), S11 (widget + shortcuts), S12 (share card + family) + S10; handoff lists them) | Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
- [ ] N/A: Standard debt: S1/S2/S2h/S3/S4/S6c/S7 not picked, already met in 2.1.0 or unchanged; listed in STATUS.md | Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
- [ ] N/A: Standard debt: unchanged from 2.1.0 (not picked) | **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
- [ ] N/A: Standard debt: unchanged from 2.1.0 (not picked). Existing warranty_bell sound now plays when an alert opens the app (notification or widget) | **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
- [ ] N/A: Standard debt: unchanged from 2.1.0; This month card gives a light tick via WizFeel (S2h applied to the new action) | **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
- [x] PASS (new views reuse theme tokens; widget colours checked in store-assets/evidence/contrast-check.txt (all >=5.1:1)) | **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
- [ ] N/A: Standard debt: steps 4-6 re-run only on new screens (see below) | **S4 Design** (§5): steps 4–6 pass.
- [ ] NOT DONE: Play edge-to-edge flag: app code grep = 0, but the built APK still has deprecated calls inside androidx.activity/core and Play core (PlayCoreDialogWrapperActivity), fixed in latest libs where possible, rest LIBRARY-INTERNAL; evidence store-assets/evidence/e2e-callers-before.txt and -after.txt. Items on Play may not reach 0 | **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0 in app code AND built APK (setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor/setDecorFitsSystemWindows/SYSTEM_UI_FLAG_/FLAG_TRANSLUCENT_/cutout SHORT_EDGES/DEFAULT, theme bar-colour attrs; libraries updated if they call them); Play "For your next release" edge-to-edge items = 0 (PLAN §14); insets; QA shots API 35/36, both navs, keyboard open.
- [x] PASS (wiz-update 1.2 synced from master by copy (src + tests identical); wiring unchanged from 2.1.0) | **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
- [x] PASS (update card shot store-assets/qa/2026-12-12/12-update-card.png (--ei wiz_fake_update 99); English text; bottom card on home) | **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
- [ ] N/A: Standard debt: unchanged from 2.1.0 (not picked); Send feedback row added in Settings (mailto, subject '<App> <version> feedback', fallback copy + toast) | **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
- [x] PASS (ads grep com.google.android.(libraries.ads|ump) in app/src = 0; AdsSetupTest green in the 162 tests) | **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
- [ ] N/A: S8/S9: listing, screenshots, graphics, icon, names untouched (handoff). S10: version + privacy done | **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
- [x] PASS (home-screen widget (next warranty, RemoteViews) 14-widget-on-home.png + picker 13; app shortcuts Add bill / Warranties ending 16*-shortcut-*.png; Glance not cached so RemoteViews) | **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
- [x] PASS (share card with referrer-tagged Play link, 05-share-card-sheet.png + 06-share-sheet.png; More Wiz apps row 08-more-wiz-apps.png lists live apps (Dip Charts, Fuel Density, GPS Camera, PDF Master, Photo Fit). App Links: N/A (no shareable item links)) | **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.

## Step 4. Gates + premium bar (§5.1, §5.2)
- [ ] NOT TESTED: cold start (release code, emulator, empty data, am start -W): before median 482 ms (speed-profile) / 534 ms (reset), after median 620 / 587 ms, all runs <1000 ms; idle CPU 0.2 % (store-assets/evidence/idle-cpu-after.txt). Phone not on adb, no recording, no jank or 10-min memory run | Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
- [x] PASS (store-assets/evidence/contrast-check.txt: new widget tokens + reused theme pairs all >=5.1:1 (light and dark)) | Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
- [ ] NOT TESTED: font 2.0 on home (11-font2-home.png): This month card fine, but older stat tiles/filter tabs wrap mid-word and Spent clips (pre-existing from 2.1.0, logged as standard debt) | Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
- [ ] N/A: Standard debt: premium bar not run this release | **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
- [ ] N/A: Standard debt: not run this release | 6-group audit clean.

## Step 5. Visual + screen craft (§5.3, §5.4)
- [ ] N/A: Standard debt: new screens follow existing pattern, no goal/feeling table written | Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
- [ ] N/A: Standard debt | Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
- [ ] N/A: Standard debt | One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
- [ ] N/A: Standard debt: no new forms | Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
- [ ] NOT TESTED: TalkBack not run; new cards use merged clickable rows with content descriptions | TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
- [ ] N/A: Standard debt: no change to large-screen layout (summary/warranties are single-pane routes also in TwoPane) | Large screens ≥600 dp adapt (two-pane or centred max width).

## Step 6. Words + localisation (§5.5, §5.6)
- [ ] N/A: Standard debt: no new errors/permissions; new empty states use title + body + action pattern | Error / permission / empty templates; verb-first buttons ≤2 words.
- [x] PASS (all 12 locales have every string and plural (StringsParityTest everyEnglishStringAndPluralExistsInEveryLocale); hi + 10 machine translations marked in tools/i18n/locales_v22.py; RTL shot 10-ar-home.png; en-XA/ar-XB not run (NOT TESTED)) | No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.

## Step 7. Brand + reference look (§9)
- [ ] N/A: S8: not touched | Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
- [ ] N/A: S8: not touched | Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
- [ ] N/A: S8: not touched | Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).

## Step 8. Store art (§12.4)
- [ ] N/A: S9: not touched | 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
- [ ] N/A: S9: not touched | 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
- [ ] N/A: S9: not touched | **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
- [ ] N/A: S9: not touched | Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
- [ ] N/A: S9: not touched | Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.

## Step 9. Growth + listing (§12.1–12.3)
- [ ] N/A: existing app | New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
- [ ] N/A: S9: listing not touched | Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
- [ ] N/A: S9: listing not touched | Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.

## Step 10. Privacy + Play forms (§13.1)
- [x] PASS (privacy-policy.html root + app/src/main/assets + Pages landing footers updated (monthly summary, widget, share card, no photo-text reading, contact email); permissions diff: none added (9 uses-permission unchanged); policy check in store-assets/POLICY_CHECK.md (Opus clears)) | Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
- [ ] N/A: Data safety unchanged unless Opus's POLICY_CHECK.md says otherwise | Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.

## Step 11. Testing (§14)
- [ ] NOT DONE: 162 tests green (frozen maths untouched, engines tested) but OCR reader/UI not built (ML Kit not cached); API 26/35 matrix, tablet, pseudo-locales, reduce motion not run; emulator API 35 only, light + dark checked for widget only via shots | All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
- [ ] NOT TESTED: airplane/permission-denied/rotate/low-storage unhappy paths not run; mixed-version merge covered by SyncSafetyTest unit tests | Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
- [x] PASS (phone-only checks (real Drive sign-in, notification delivery on a phone) are NOT TESTED, none claimed; no fabricated results) | Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.

## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- [ ] N/A: Haiku step | Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
- [ ] N/A: Haiku step (graphics not touched) | Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
- [ ] N/A: Haiku step | Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
- [ ] N/A: Haiku step | Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
- [ ] N/A: Haiku step | Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.

## Step 13. After release (§5.8, §12.7)
- [ ] N/A: after release | Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
- [ ] N/A: after release | Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.

---

## Changelog of this checklist
- 2026-12-12: Step 1: contact email valvetecho77@gmail.com in every app (user).
- 2026-12-12: S5: Play edge-to-edge findings (both items) must be 0; APK-level grep (user rule).
- 2026-12-11: Step 1: emulator installed-version check (dumpsys) before every test/shot (user rule).
- 2026-12-05: created from the plan (S1–S10 + S2h, screen craft, landmarks, Play Console findings); S6 split into S6a/S6b/S6c; update popup English only; Step 0 one-session run.
- 2026-12-05: plan optimised for millions of installs: S11 retention, S12 share + family, premium bar, Wiz Kit, read map, niche ≥15/20, large screens, LiveOps + A/B; lines shortened to pointers; section numbers updated.
- 2026-12-05: S6c rating: 30-day gap, per-app success tier (5 / 2), "Send feedback" row. Step 3 tiered (Full release = all rows, regular update = 1–3 rows + S10, debt forces a Full after 3). Step 13 KPI pull by Haiku every 7 days.
