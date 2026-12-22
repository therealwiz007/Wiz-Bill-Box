#!/usr/bin/env python3
"""Writes values/strings_v24.xml (English) and values-<q>/strings_v24.xml for the 11 translated locales from locales_v24.py.
Run from the repo root: python -I tools/i18n/build_v24.py"""
import os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from locales_v24 import TAGS, T


def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace("'", "\\'").replace('"', '\\"')


bad = 0
def body(i):
    global bad
    out = []
    for k, vals in T.items():
        if len(vals) != 12: print("COUNT", k, len(vals)); bad += 1; continue
        v = vals[i]
        for ph in re.findall(r"%\d\$[ds]", vals[0]):
            if ph not in v: print("PLACEHOLDER", k, ph, i); bad += 1
        out.append(f'    <string name="{k}">{esc(v)}</string>')
    return "\n".join(out)

open("app/src/main/res/values/strings_v24.xml", "w", encoding="utf8", newline="\n").write(
    '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <!-- 2.4.0: bills with due dates, backup file, currency, Due soon widget. -->\n' + body(0) + "\n"
    + '    <string name="widget_due_pv1" translatable="false">Electricity</string>\n    <string name="widget_due_pv1w" translatable="false">3 days</string>\n'
    + '    <string name="widget_due_pv2" translatable="false">House rent</string>\n    <string name="widget_due_pv2w" translatable="false">9 days</string>\n'
    + '    <string name="widget_due_pv3" translatable="false">LG TV 43"</string>\n    <string name="widget_due_pv3w" translatable="false">42 days</string>\n'
    + "</resources>\n")
for i, (tag, q) in enumerate(TAGS, start=1):
    note = "Hand-written (hi)" if tag == "hi" else "Machine translation, not native-reviewed"
    open(f"app/src/main/res/values-{q}/strings_v24.xml", "w", encoding="utf8", newline="\n").write(
        f'<?xml version="1.0" encoding="utf-8"?>\n<!-- {note} (tools/i18n/locales_v24.py). -->\n<resources>\n' + body(i) + "\n</resources>\n")
print("keys", len(T)); sys.exit(1 if bad else 0)
