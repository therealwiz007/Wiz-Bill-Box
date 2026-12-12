# Opus review: Wiz Bill Box 2.2.0 (7), 2026-12-12

Verdict: **CLEARED for Haiku publish** (Production, staged 20 %).

Checked:
- POLICY_CHECK.md: every new flow is on-device or a user-initiated share/email. No new permission, no new data type. The Data safety form stays **unchanged**. Drive keeps the same `drive.file` scope.
- OCR not built. The changelog (7.txt), listing and landing pages make no OCR claim (grep). The privacy policy says photos are not read. PASS.
- Share card shot 05: amount and photo are unticked by default and only added if ticked. This matches the changelog claim. Widget shot 14 is fine.
- Landing page drift (index.html, hi/index.html) is regenerated from tools/aso/listings.py. There are no risky claims ("not a bill payment reminder", "no server, keeps no copy" are true). Accepted.
- Contact email valvetecho77@gmail.com. Old-address grep = 0.

Accepted debt (fix planned):
- OCR amount/date reader: planned 2.3.0, needs ML Kit cached online first. The parser and its tests stay.
- Play edge-to-edge items may persist. App code grep = 0; the remaining calls are LIBRARY-INTERNAL (androidx.activity/core, Play Core dialog). Planned 2.3.0: re-check with newer libraries and replace Play Core in-app update/review with the split play:app-update / play:review libs if they still flag.
- Font 2.0 mid-word wrap on older stat tiles and tabs (pre-existing): planned 2.3.0.
- TalkBack, API 26, tablet, pseudo-locales, unhappy paths, phone Drive sign-in: NOT TESTED, planned on the 2.3.0 phone pass.
- Cold start: 3.1 s (handoff audit) → about 0.6 s release median on the emulator. Target met on the emulator; phone timing is NOT TESTED.

Haiku: CI signing (CN=Wiz Labs, versionCode 7) must still be verified on the CI AAB before upload.
