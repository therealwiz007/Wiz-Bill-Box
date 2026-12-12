#!/usr/bin/env python3
"""Writes app/src/main/res/values-<q>/strings_v22.xml for the 11 translated locales from locales_v22.py.
Run from the repo root: python -I tools/i18n/build_v22.py"""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from locales_v22 import TAGS, OLD, NEW, PL


def keys_of(path):
    return dict(re.findall(r'<string name="([a-z_0-9]+)"[^>]*>(.*?)</string>', open(path, encoding="utf8").read(), re.S))


en = {}
for f in ("strings", "strings_v21", "strings_v22"):
    en.update(keys_of(f"app/src/main/res/values/{f}.xml"))


def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace("'", "\\'").replace('"', '\\"')


bad = 0
for i, (tag, q) in enumerate(TAGS):
    lines = []
    for table in (OLD, NEW):
        for k, vals in table.items():
            v = vals[i]
            if v is None:
                continue  # Hindi already has the older strings
            if k not in en:
                print("UNKNOWN", k); bad += 1; continue
            for ph in re.findall(r"%\d\$[ds]", en[k]):
                if ph not in v:
                    print("PLACEHOLDER", k, ph, tag); bad += 1
            lines.append(f'    <string name="{k}">{esc(v)}</string>')
    for name, per in PL.items():
        if tag in per:
            lines.append(f'    <plurals name="{name}">')
            for qty, txt in per[tag].items():
                lines.append(f'        <item quantity="{qty}">{esc(txt)}</item>')
            lines.append("    </plurals>")
    d = f"app/src/main/res/values-{q}"
    open(f"{d}/strings_v22.xml", "w", encoding="utf8", newline="\n").write(
        '<?xml version="1.0" encoding="utf-8"?>\n<!-- Machine translation, not native-reviewed (tools/i18n/locales_v22.py). -->\n<resources>\n'
        + "\n".join(lines) + "\n</resources>\n")
    print(tag, len(lines))
sys.exit(1 if bad else 0)
