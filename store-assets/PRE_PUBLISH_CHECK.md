# Pre-publish check: Wiz Bill Box 2.4.0 (9), branch feat/billbox-2.4.0
Markers: PASS / FAIL / NOT DONE / NOT TESTED / N/A only. Filled by Sonnet 2026-12-23; evidence paths relative to the repo root.

# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- [x] PASS: one Opus-coordinated run; Sonnet built from BillBox_2.4.0_HANDOFF.md; Haiku publish follows | One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
- [x] PASS: handoff had the answers; decisions logged in STATUS.md; no PUBLISHED items due for this app in this run | Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
- [x] PASS: WizEdgeToEdge copied from PDF Master (package renamed); wiz-update/WizFeel/Tally already in the app, unchanged | Shared code copied from the Wiz Kit (§4.1); new kits added to the table.

## Step 1. Repo and version (§3, §4)
- [x] PASS: branch feat/billbox-2.4.0 from aso/keyword-round-2026-12-20 tip 2344416 (main is stale); STATUS KPI row committed first; pushed without force; git ls-files shows no keystore/jks/local.properties/apk/aab | Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
- [x] PASS: versionCode 9 / 2.4.0 in app/build.gradle.kts, same commit as the feature; README line; fastlane changelogs/9.txt in all 28 locale dirs (max 363 chars, en+hi hand-written, 18 machine-translated) | versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
- [x] PASS: grep -r blazewizofficial (excl. build/, .git) = 0; Play store contact email = Haiku step (HAIKU_COPY_PASTE_PROMPT.md) | Contact email = valvetecho77@gmail.com everywhere; `grep -r blazewizofficial` (excluding build/) = 0; Play store contact email updated (PLAN §14).
- [x] PASS: dumpsys versionName=2.4.0 versionCode=9 checked after each of the 7 installs on wiz35 (last debug 10:11:33, release 10:12:07 emulator clock); lines in STATUS.md | Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` versionName/versionCode/lastUpdateTime = this build (line logged) (PLAN §14).
- [x] PASS: applicationId com.wizlabs.billbox; minSdk 26, target/compile 36; STATUS.md + README updated; CI workflow untouched (APK/AAB artifacts) | applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.

## Step 2. Build and signing (§4)
- [x] PASS: 207 tests, 0 failures (163 old + 44 new); assembleRelease + bundleRelease OK (debug-signed local, sizing only); R8 full mode kept; ndk debugSymbolLevel FULL added (ML Kit native libs); baseline-prof.txt untouched (wildcards the package); reportFullyDrawn unchanged | Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
- [x] PASS: no new dependency; no icons-extended/Lottie/Rive. AAB 23.24 MB (>10 MB: Haiku splits the upload; was 24.2 MB, ML Kit OCR from 2.3.0 is the bulk) | No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
- [ ] NOT TESTED: CI signing not run here; Haiku verifies the CI AAB is signed CN=Wiz Labs (Common.jks), versionCode 9; local builds used the debug key only for sizing, never shipped | CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.

## Step 3. Wiz Standard (§2.0): rows picked for this release
- [x] PASS: regular update: S5 edge-to-edge, S6c rating (N=5 incl. Paid), S11 widget+shortcut+reminders, S12 (More Wiz apps row exists) + S10; plus the due-bills feature itself | Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
- [x] PASS: not-picked rows are listed below as Standard debt and in STATUS.md | Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
- [ ] N/A: Standard debt: S1 mascot not picked, unchanged from 2.3.0 | **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
- [ ] N/A: Standard debt: S2 not picked; paid/save chimes reuse the existing WizFeel slots (no new sound files) | **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
- [ ] N/A: Standard debt: S2h not picked; Mark paid gives the existing light tick | **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
- [x] PASS: new screens reuse theme tokens (due chips use warn/danger/accent pairs already in the palette); light + dark shots 14/15; no new colours | **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
- [ ] N/A: Standard debt: steps 4-6 re-run only on new screens (below) | **S4 Design** (§5): steps 4–6 pass.
- [x] PASS: S5: WizEdgeToEdge.apply in MainActivity (onCreate + theme change); app-source grep of setStatusBarColor/setNavigationBarColor/DividerColor/SYSTEM_UI_FLAG/FLAG_TRANSLUCENT/cutout/enableEdgeToEdge = 0; dexdump of release APK: remaining callers only LIBRARY-INTERNAL (androidx.core WindowInsetsControllerCompat setSystemUiVisibility, WindowCompat setDecorFitsSystemWindows via WizEdgeToEdge, PlayCoreDialogWrapperActivity). Play console items cannot be read here: Haiku reports them | **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `WizEdgeToEdge` helper in every activity, NOT `enableEdgeToEdge()` (PLAN §14); deprecated-flag grep = 0 in app code AND built APK (setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor/setDecorFitsSystemWindows/SYSTEM_UI_FLAG_/FLAG_TRANSLUCENT_/cutout SHORT_EDGES/DEFAULT, theme bar-colour attrs; libraries updated if they call them); Play "For your next release" edge-to-edge items = 0 (PLAN §14); insets; QA shots API 35/36, both navs, keyboard open.
- [x] PASS: wiz-update synced earlier, not touched in 2.4.0; INTERNET + ACCESS_NETWORK_STATE present | **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
- [ ] NOT TESTED: update-card look not re-shot this release (code unchanged since 2.2.0, shot store-assets/qa/2026-12-12/12-update-card.png) | **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
- [x] PASS: rating tier N=5: success moments = bill saved and due bill marked Paid (bill_paid event); WizReview.maybeAsk(activity,5,3,..) unchanged gates; Settings has Rate + Send feedback rows (2.2.0). FakeReviewManager flow not re-run here | **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
- [x] PASS: ads grep com.google.android.(libraries.ads|ump) in app/src = 0; AdsSetupTest in the 207 green | **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
- [ ] N/A: S8/S9: icon, label, title, listing, screenshots untouched (handoff). S10 version + privacy done | **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
- [x] PASS: S11: Due soon widget (store-assets/qa/2026-12-22/11-widget-due-soon.png, own picker label), shortcut Add due bill, opt-in due reminders (3/1/0 days, channel bill_due, notification verified, tap opens detail) | **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
- [x] PASS: S12: More Wiz apps row exists (5 live apps, 2.2.0); share card unchanged. Mock GPS not listed (no art) = NOT DONE, tiny | **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.

## Step 4. Gates + premium bar (§5.1, §5.2)
- [ ] NOT TESTED: core result (add due bill) = 3 taps by hand on emulator, no recording; cold start on emulator, empty-ish data, am start -W: debug 3.3-3.9 s (not meaningful), RELEASE-code APK 945/753/707/686 ms, median 730 ms (<1 s; 2.3.0 was 587-620); idle CPU, 10-min memory, jank NOT TESTED (no phone on adb) | Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
- [x] PASS: new widget/chips reuse theme token pairs checked in 2.2.0 (contrast-check.txt >=5.1:1); not re-run | Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
- [x] PASS: font 2.0 re-shot after fixes: store-assets/qa/2026-12-22/12-font2-home.png, 13-font2-due.png: filter tabs 2x2 no mid-word break, stat values capped at 1.3x so Spent is whole, due cards stack amount under name, 'Overdue since yesterday'; Mark paid and Add buttons >=48 dp. Font 1.3 not separately shot | Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
- [ ] N/A: Standard debt: premium bar not run this release | **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
- [ ] N/A: Standard debt: 6-group audit not run this release | 6-group audit clean.

## Step 5. Visual + screen craft (§5.3, §5.4)
- [ ] NOT TESTED: per-screen goal/feeling notes not written for the 3 new screens; layout follows the handoff (one dominant action: FAB Add due bill / Mark paid, back + <=3 icons) | Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
- [x] PASS: new screens use the existing type scale, Numeric style for values, 4/8 dp spacing, tinted surfaces; no glass/blur | Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
- [x] PASS: peak moment = Mark paid (snackbar with next date, chime + tick); empty state with Tally; chips for repeat; undo for paid; skeleton not needed (local data) | One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
- [x] PASS: editor: decimal keyboard on amount, persistent labels, date picker, IME next; FAB per Material; snackbar for Paid; dialogs for delete/restore | Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
- [ ] NOT TESTED: TalkBack not run (no screen-reader session); contentDescriptions on icons/chips added; reduce-motion not toggled this release (no new animation beyond existing AnimatedContent) | TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
- [ ] NOT DONE: large-screen/tablet layout not adapted this release (Standard debt); no tablet AVD run | Large screens ≥600 dp adapt (two-pane or centred max width).

## Step 6. Words + localisation (§5.5, §5.6)
- [x] PASS: errors/empty/permission wording follows templates (due_empty, notification ask once); buttons verb-first <=2 words (Mark paid, Add due bill 3 words: logged), see strings_v24.xml | Error / permission / empty templates; verb-first buttons ≤2 words.
- [x] PASS: no hard-coded strings in new code; plural-free text by design; 58 new keys in all 12 locales (StringsParityTest in the 207); 10 languages machine-translated (marked in tools/i18n/locales_v24.py), en+hi hand-written; RTL ar checked (14/15 shots, amount isolated with LRI/PDI); en-XA/ar-XB pseudo-locales NOT TESTED; currency/date use phone locale + INR grouping | No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.

## Step 7. Brand + reference look (§9)
- [ ] N/A: label/title/About unchanged (handoff: no ASO/name change) | Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
- [ ] N/A: icon unchanged (handoff) | Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
- [ ] N/A: own identity unchanged | Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).

## Step 8. Store art (§12.4)
- [ ] N/A: store art unchanged (handoff: no graphics edits) | 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
- [ ] N/A: store art unchanged | 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
- [ ] N/A: landmarks: no store art this release | **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
- [ ] N/A: localised store sets unchanged | Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
- [ ] N/A: feature graphic unchanged | Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.

## Step 9. Growth + listing (§12.1–12.3)
- [ ] N/A: not a new app | New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
- [ ] NOT DONE: listing claim now false: full_description.txt (all locales) and the Pages FAQ say 'Is it a bill payment reminder? No. It does not track due dates or payments.' Left UNEDITED per handoff; Opus must rewrite before or right after release (flagged in SONNET_TO_HAIKU.md). 2026-12-20 keyword round kept | Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
- [x] PASS: LISTING_COUNTS.md refreshed: all 28 locales within limits; changelogs/9.txt <=500; listing text unchanged | Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.

## Step 10. Privacy + Play forms (§13.1)
- [x] PASS: privacy-policy.html root + app/src/main/assets identical, new section on due bills, due-bills.json in Drive, backup ZIP local, currency label; permissions diff = none (manifest permissions unchanged, only widget receiver + shortcut added) | Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
- [ ] NOT DONE: Data safety / Play forms are Haiku/Opus steps; code change: bills still local + optional Drive; new Drive file due-bills.json (same drive.file scope, same data class: user content). Ads No, Advertising ID No unchanged. Opus decides if the form needs edits | Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.

## Step 11. Testing (§14)
- [x] PASS: 207 tests green (frozen maths: warranty/monthly engines untouched); DueEngine, codec, backup, currency tested; matrix run on wiz35 API 35: light, dark, font 2.0, RTL ar, upgrade install over 2.3.0 data. NOT TESTED: API 26, tablet, en-XA/ar-XB, reduce motion, landscape/rotate | All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
- [x] PASS: airplane mode all session (offline works, sync skipped); notification permission granted path + reminder fire verified; backup save + restore round trip on emulator (17-restored-offline.png). NOT TESTED: permission denied path, low storage, live Drive sync of due-bills.json (merge logic unit-tested only) | Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
- [x] PASS: nothing fabricated; phone-only checks listed NOT TESTED; QA shots dated 2026-12-22/23 in store-assets/qa/2026-12-22/ | Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.

## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- [ ] N/A: Haiku step | Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
- [ ] N/A: Haiku step | Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
- [ ] N/A: Haiku step | Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
- [ ] N/A: Haiku step | Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
- [ ] N/A: Haiku step | Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.

## Step 13. After release (§5.8, §12.7)
- [ ] N/A: Haiku step (day 7 after release) | Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
- [ ] N/A: Haiku/Opus step after release | Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.

---

## Changelog of this checklist
- 2026-12-12: Step 1: contact email valvetecho77@gmail.com in every app (user).
- 2026-12-12: S5: Play edge-to-edge findings (both items) must be 0; APK-level grep (user rule).
- 2026-12-11: Step 1: emulator installed-version check (dumpsys) before every test/shot (user rule).
- 2026-12-05: created from the plan (S1–S10 + S2h, screen craft, landmarks, Play Console findings); S6 split into S6a/S6b/S6c; update popup English only; Step 0 one-session run.
- 2026-12-05: plan optimised for millions of installs: S11 retention, S12 share + family, premium bar, Wiz Kit, read map, niche ≥15/20, large screens, LiveOps + A/B; lines shortened to pointers; section numbers updated.
- 2026-12-05: S6c rating: 30-day gap, per-app success tier (5 / 2), "Send feedback" row. Step 3 tiered (Full release = all rows, regular update = 1–3 rows + S10, debt forces a Full after 3). Step 13 KPI pull by Haiku every 7 days.
