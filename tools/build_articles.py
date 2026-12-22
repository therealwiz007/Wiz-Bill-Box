#!/usr/bin/env python3
"""Builds guides/index.html and guides/<slug>/index.html from tools/articles.py. Run from the repo root, then tools/build_site.py:
    python -I tools/build_articles.py && python -I tools/build_site.py"""
import html, os, sys
sys.path.insert(0, "tools")
from build_site import CSS, BASE, PLAY
from articles import ARTICLES

def play(slug):
    return PLAY + "&referrer=utm_source%3Dguides%26utm_medium%3Dsite%26utm_campaign%3D" + slug.replace("-", "_")

def shell(title, desc, canonical, depth, inner, slug="index"):
    return f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{html.escape(title)} | Wiz Bill Box</title><meta name="description" content="{html.escape(desc)}">
<link rel="icon" href="{depth}store-assets/icon-512.png"><link rel="canonical" href="{BASE}{canonical}">
<style>{CSS}</style></head><body><main>
{inner}
<footer><a href="{depth}">Wiz Bill Box</a> · <a href="{depth}guides/">Guides</a> · <a href="{depth}privacy-policy.html">Privacy policy</a> · <a href="mailto:valvetecho77@gmail.com">valvetecho77@gmail.com</a> · Wiz Labs</footer>
</main></body></html>
"""

def main():
    os.makedirs("guides", exist_ok=True)
    items = "".join(f'<li><a href="{a["slug"]}/">{html.escape(a["title"])}</a><br><span class="tag">{html.escape(a["desc"])}</span></li>' for a in ARTICLES)
    inner = f'<header><img src="../store-assets/icon-512.png" alt="Wiz Bill Box"><div><h1>Warranty and bill guides</h1><p class="tag">Practical help for keeping bills, receipts and warranties safe.</p></div></header><div class="card"><ul>{items}</ul></div><a class="btn" href="{play("index")}">Get it on Google Play</a>'
    open("guides/index.html", "w", encoding="utf8", newline="\n").write(shell("Warranty and bill guides", "Practical guides for keeping bills, receipts and warranties safe.", "guides/", "../", inner))
    for a in ARTICLES:
        d = f"guides/{a['slug']}"; os.makedirs(d, exist_ok=True)
        secs = "".join(f'<div class="card"><h2>{html.escape(h)}</h2><ul>' + "".join(f"<li>{html.escape(x)}</li>" for x in items_) + "</ul></div>" for h, items_ in a["sections"])
        inner = f'<header><img src="../../store-assets/icon-512.png" alt="Wiz Bill Box"><div><h1>{html.escape(a["title"])}</h1></div></header><p>{html.escape(a["intro"])}</p>{secs}<a class="btn" href="{play(a["slug"])}">Keep your bills safe: get Wiz Bill Box</a>'
        open(f"{d}/index.html", "w", encoding="utf8", newline="\n").write(shell(a["title"], a["desc"], f"guides/{a['slug']}/", "../../", inner))
    print("guides:", len(ARTICLES))

if __name__ == "__main__":
    main()
