#!/usr/bin/env python3
"""Generates app/src/main/res/values-<q>/strings.xml and strings_v21.xml for the 10 new locales from locales.py + locales_v21.py.
Keys missing in a locale fall back to English at runtime. Run from the repo root: python -I tools/i18n/build_strings.py
Also checks: every %1$d / %1$s placeholder in English appears in each translation, and each key exists in values/."""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from locales import LOCALES, T, PL
from locales_v21 import T21

def keys_of(path):
    return dict(re.findall(r'<string name="([a-z_0-9]+)"[^>]*>(.*?)</string>', open(path, encoding="utf8").read(), re.S))

en = keys_of("app/src/main/res/values/strings.xml"); en21 = keys_of("app/src/main/res/values/strings_v21.xml")
def esc(s):
    s = s.replace("­", "").replace("&", "&amp;").replace("<", "&lt;").replace("'", "\\'").replace('"', '\\"').replace("\n", "\\n")
    return s
bad = 0
def build(table, ref, idx):
    global bad
    out = []
    for k, vals in table.items():
        if k not in ref: print("UNKNOWN KEY", k); bad += 1; continue
        v = vals[idx]
        for ph in re.findall(r"%\d\$[ds]", ref[k]):
            if ph not in v: print("PLACEHOLDER", k, ph, "missing in", LOCALES[idx][0]); bad += 1
        out.append(f'    <string name="{k}">{esc(v)}</string>')
    return out

for i, (tag, q) in enumerate(LOCALES):
    d = f"app/src/main/res/values-{q}"
    os.makedirs(d, exist_ok=True)
    lines = build(T, en, i)
    for name, per in PL.items():
        if tag in per:
            lines.append(f'    <plurals name="{name}">')
            for qty, txt in per[tag].items(): lines.append(f'        <item quantity="{qty}">{esc(txt)}</item>')
            lines.append("    </plurals>")
    open(f"{d}/strings.xml", "w", encoding="utf8", newline="\n").write(
        '<?xml version="1.0" encoding="utf-8"?>\n<!-- Machine translation, not native-reviewed (tools/i18n). Missing keys fall back to English. -->\n<resources>\n' + "\n".join(lines) + "\n</resources>\n")
    open(f"{d}/strings_v21.xml", "w", encoding="utf8", newline="\n").write(
        '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n' + "\n".join(build(T21, en21, i)) + "\n</resources>\n")
    print(tag, "->", d, len(T), "+", len(T21), "strings")
print("translated of", len(en), "+", len(en21), "English strings:", len(T), "+", len(T21))
sys.exit(1 if bad else 0)
