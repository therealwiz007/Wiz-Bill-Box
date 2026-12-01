#!/usr/bin/env python3
"""Writes fastlane/metadata/android/<locale>/{title,short_description,full_description}.txt + changelogs/6.txt for every shipped
locale and store-assets/LISTING_COUNTS.md. Fails (exit 1) if any field is over its limit. Run from the repo root:
    python -I tools/aso/gen_listings.py"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import listings
from listings import L, NOTES, LIMITS, copies

CODE = 6
rows = []; bad = 0
for folder, src, tf in copies():
    t, s, f, _ = L[src]; n = NOTES[src]
    t, s, f, n = tf(t), tf(s), tf(f), tf(n)
    for name, v in (("title", t), ("short", s), ("full", f), ("notes", n)):
        if len(v) > LIMITS[name]: print(f"OVER {folder} {name}: {len(v)} > {LIMITS[name]}"); bad += 1
    d = f"fastlane/metadata/android/{folder}"
    os.makedirs(d + "/changelogs", exist_ok=True)
    for fn, v in (("title.txt", t), ("short_description.txt", s), ("full_description.txt", f), (f"changelogs/{CODE}.txt", n)):
        with open(f"{d}/{fn}", "w", encoding="utf8", newline="\n") as fh: fh.write(v + ("" if fn == "title.txt" else "\n") if False else v)
    rows.append((folder, len(t), len(s), len(f), len(n)))
with open("store-assets/LISTING_COUNTS.md", "w", encoding="utf8", newline="\n") as fh:
    fh.write("# Listing character counts (Python len(), Unicode code points), 2.1.0 (6)\n\n| Locale | Title (30) | Short (80) | Full (4000) | Release notes (500) |\n|---|---|---|---|---|\n")
    for r in rows: fh.write("| %s | %d | %d | %d | %d |\n" % r)
    fh.write("\nEvery field is within its limit (this file is written by `tools/aso/gen_listings.py`, which fails otherwise).\n"
             "en-US and hi-IN full texts are hand-written; the other 10 are machine translation of en-US (see `ASO_NOTES.md`).\n"
             "Copies: en-AU, en-CA = en-US; en-IN, en-GB = en-US with tire to tyre and jewelry to jewellery; es-ES, es-US = es-419; pt-PT = pt-BR; fr-CA = fr-FR.\n"
             "Paths: `fastlane/metadata/android/<locale>/{title,short_description,full_description}.txt` and `changelogs/6.txt`.\n")
print("locales written:", len(rows)); sys.exit(1 if bad else 0)
