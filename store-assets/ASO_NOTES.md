# ASO notes: Wiz Bill Box 2.1.0 (6), 2026-12-01

- Niche: "warranty tracker" is the least crowded keyword with weak rivals, so it leads the title (`Wiz Bill Box: Bill Organizer`, 30/30). "bill reminder / organizer" is crowded and lives in the full text only. Gaps no rival claims: Drive-owned data, and per-item details (tyres, phones, jewellery).
- Source of truth: `tools/aso/listings.py` (+ `full_texts.py`); `python -I tools/aso/gen_listings.py` writes `fastlane/metadata/android/<locale>/` for 20 folders and `store-assets/LISTING_COUNTS.md`, and fails over a limit.
- en-US and hi-IN full texts: hand-written (Opus). **The other 10 full texts (es-419, pt-BR, id, ar, ru-RU, tr-TR, vi, fr-FR, de-DE, bn-BD) and all release notes are machine translation of en-US**, not native-reviewed.
- **Locale keywords are native terms, NOT autocomplete-verified** (no live Play autocomplete was run in this session). Re-check in 30 days (PLAN §12.3), one field at a time.
- "No ads" line removed everywhere (PLAN §11). No rival names. Banned-word check clean on titles and shorts.
- Feature graphic unchanged (user OK). Idea for a later Play A/B test, not built: 3 outlined chips ("GOOGLE DRIVE", "WARRANTY ALERTS", "NO ACCOUNT") per PLAN §9.
- Screenshots: frame, style and shots 2 to 7 unchanged. Shot 1 caption is now "Wiz Bill Box: Bill Organizer" (re-rendered from the same raw). Shot 8 is a new real emulator capture of the tyre bill (item details + same vehicle), caption "Tires, phones, jewelry too". Localised shot sets: skipped per user.
- Play icon: `store-assets/icon-512.png` + `fastlane/.../en-US/images/icon.png` = variant B (`icon-concepts/play-b.png`). Compared with the current flat icon and variants A and C at 512 / 96 / 48 px in `icon-concepts/compare-play.png`. B has the strongest glyph-to-tile contrast at 48 px (deeper tile, symbol 12 % larger) and keeps the same silhouette and emerald/saffron colours. The rival top-10 grid was not rebuilt (no live Play capture in this session); the earlier `icon-concepts/compare.png` remains the rival reference. The launcher icon files and launcher label are untouched.

## 2026-12-08 keyword refresh (en-US, en-AU/CA/IN/GB copies, hi-IN)
- Live Play search checked (US, IN, hi-IN). Title kept (`Wiz Bill Box: Bill Organizer`): no term scored clearly higher. Short now leads with "warranty tracker" and "receipt organizer"; full text adds a warranty tracker section and a FAQ that says Bill Box is not a bill-payment reminder. Other locales unchanged.
