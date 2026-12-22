# Haiku release report: Wiz Bill Box 2.4.0 (9), Production 20 % staged

Date: 2026-12-23 (IST). Release sent for review once. Not yet approved.

## Git
- `aso/keyword-round-2026-12-20` merged into `main` (`--no-ff`, commit `e6c51af`). `main` already contained `origin/main` (2c0af53), so this brought in the 2.3.0 history too.
- `feat/billbox-2.4.0` merged into `main` (`--no-ff`, commit `e448db7`). Tip of the feature branch: `6208d5a`.
- Pushed `main` (fast-forward from `2c0af53` to `e448db7`). No force-push.
- Repo-wide grep `blazewizofficial` (excluding build/): only one hit, a checklist line in `store-assets/PRE_PUBLISH_CHECK.md` that names the grep itself. No real address in code or listings.

## Build (CI)
- Workflow "Wiz Bill Box - Production APK and AAB", run 51141765576 on `e448db7`: success.
- Artifacts: "Wiz Bill Box (2.4.0) AAB" (AAB 24,373,232 bytes) and "Wiz Bill Box (2.4.0) APK".
- AAB signer: `CN=Wiz Labs, OU=Wiz Labs, O=Wiz Labs, L=Ambala, ST=Haryana, C=IN`. Certificate SHA-256 `4E:2E:EA:81:…:AC`, identical to the 2.3.0 CI AAB.
- APK manifest: `versionCode = 9`, `versionName = 2.4.0`, package `com.wizlabs.billbox`. Bundle table in Play: API 26+, target SDK 36.
- Local gradle tests not re-run by Haiku. Sonnet reported 207/207 and CI succeeded.

## Upload
- AAB SHA-256 `514145d2bbb7bda6846d6ea53d31baed42c396dba89156d43c76ccf24f826e4c`.
- Split into 9,000,000 / 9,000,000 / 6,373,232 bytes, uploaded one part per call, joined in page. Joined SHA-256 matched exactly before assignment.
- Play accepted it as `9 (2.4.0)`, "Enhanced", 26+, target 36.
- Stale "Upload a valid app bundle" error chips from the partial parts remained in the page's staging list. They did not affect the bundle.

## Release (Production, track id 4697624604955858042)
- Release name `9 (2.4.0)`. Previous release 8 (2.3.0) not included.
- Release notes: 28 locales from `fastlane/.../changelogs/9.txt`, all tagged (8,909 chars), "28 of 28 languages".
- Staged roll-out set to **20 %** (country availability: all targeted countries, 178 as before).
- Saved, then sent for review once. Publishing overview showed "Submit 6 changes for review"; confirmed "Send 6 changes for review?" and sent.
- Review warning (not blocking): "This App Bundle contains native code, and you've not uploaded debug symbols."

## Listing (sent in the same review)
- Only the full description changed, in en-US, en-AU, en-CA, en-GB and en-IN. Each live text differed from the commit only by the FAQ line.
- The FAQ line now reads: "Can it remind me of bill due dates? Yes. Add a due bill (once, monthly, quarterly or yearly), get reminders and mark it paid to roll to the next date. It does not make payments. It also warns before a warranty ends."
- Lengths: en-US 3936, en-AU 3936, en-CA 3936, en-GB 3940, en-IN 3940 (all under 4000).
- Not touched: title, short description, graphics, icon, screenshots, every other locale.
- Store settings contact email already read `valvetecho77@gmail.com`; no change.

## Play recommendations after send (Production track, release 9 (2.4.0), verbatim)
- "1 action recommended: Improve your app's memory and performance with R8 optimization" (Memory usage, Release name: 9 (2.4.0)).
- No edge-to-edge item is listed for release 9. The earlier items ("Edge-to-edge may not display for all users", "Your app uses deprecated APIs or parameters for edge-to-edge") were for 8 (2.3.0).

## Data safety
- Not changed. Haiku did not open the Data safety page (the URL redirected to Home), so this check is against the handoff text only.
- The handoff text says bills and backup stay on the device, the new `due-bills.json` is written to the user's own Drive under the same `drive.file` scope, and the backup ZIP is saved only where the user chooses. That looks like no new data type, so no declaration change was needed. Opus should confirm.

## Status and next steps
- Production: 9 (2.4.0) "Changes in review" at 20 %. Not approved yet. Reviews are typically up to 7 days.
- 100 %: due 3 days after the approval date, if vitals stay clean. Approval date is not known yet; record it in `WIZAPPS_PUBLISHED.md`.
- Current Production 8 (2.3.0) remains live at 100 %.

## Open items for Opus
1. Non-English listings: the FAQ line change covers en-* only, per the handoff. Check whether other locales still carry the old wording.
2. `tools/aso/listings.py` (line 58) still has the old FAQ sentence ("Is it a bill payment reminder? No. It does not track due dates or payments."). Re-running the generator would bring it back. Not edited by Haiku.
3. Debug symbols: upload a native symbol file (advisory warning above).
4. Confirm Data safety (see above).
5. Sonnet's "NOT TESTED" items remain: live Drive sync of `due-bills.json`, real phone, API 26, tablet, TalkBack.

## Files
- `WIZAPPS_PUBLISHED.md` (outside git, `D:\Claude Code\wiz-labs-handoff\`): Bill Box row updated.
- Scratch copies of the split parts and notes are in the Haiku scratchpad, not in the repo.
