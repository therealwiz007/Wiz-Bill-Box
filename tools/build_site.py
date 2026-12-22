#!/usr/bin/env python3
"""Builds the GitHub Pages landing page (index.html + <lang>/index.html, 12 languages) and sitemap.xml from the listing texts
in tools/aso/listings.py (title, short description, full description), so the site and Play say the same thing.
Run from the repo root: python -I tools/build_site.py"""
import html, os, re, sys
sys.path.insert(0, "tools/aso")
from listings import L
sys.path.insert(0, "tools")
from articles import ARTICLES
BASE = "https://therealwiz007.github.io/Wiz-Bill-Box/"
PLAY = "https://play.google.com/store/apps/details?id=com.wizlabs.billbox"
PAGES = {"en-US": "", "hi-IN": "hi/", "es-419": "es/", "pt-BR": "pt-br/", "id": "id/", "ar": "ar/", "ru-RU": "ru/", "tr-TR": "tr/", "vi": "vi/", "fr-FR": "fr/", "de-DE": "de/", "bn-BD": "bn/"}
LANG = {"en-US": "en", "hi-IN": "hi", "es-419": "es", "pt-BR": "pt-BR", "id": "id", "ar": "ar", "ru-RU": "ru", "tr-TR": "tr", "vi": "vi", "fr-FR": "fr", "de-DE": "de", "bn-BD": "bn"}
NAME = {"en-US": "English", "hi-IN": "हिंदी", "es-419": "Español", "pt-BR": "Português", "id": "Indonesia", "ar": "العربية", "ru-RU": "Русский", "tr-TR": "Türkçe", "vi": "Tiếng Việt", "fr-FR": "Français", "de-DE": "Deutsch", "bn-BD": "বাংলা"}
PRIV = {"en-US": "Privacy policy", "hi-IN": "गोपनीयता नीति", "es-419": "Política de privacidad", "pt-BR": "Política de privacidade", "id": "Kebijakan privasi", "ar": "سياسة الخصوصية", "ru-RU": "Политика конфиденциальности", "tr-TR": "Gizlilik politikası", "vi": "Chính sách quyền riêng tư", "fr-FR": "Politique de confidentialité", "de-DE": "Datenschutzerklärung", "bn-BD": "গোপনীয়তা নীতি"}
GET = {"en-US": "Get it on Google Play", "hi-IN": "Google Play पर पाएं", "es-419": "Descárgala en Google Play", "pt-BR": "Baixar no Google Play", "id": "Dapatkan di Google Play", "ar": "احصل عليه من Google Play", "ru-RU": "Скачать в Google Play", "tr-TR": "Google Play'den indir", "vi": "Tải trên Google Play", "fr-FR": "Disponible sur Google Play", "de-DE": "Jetzt bei Google Play", "bn-BD": "Google Play-তে পান"}
CSS = """:root{--bg:#F7F6F2;--fg:#111A16;--muted:#5E6B64;--acc:#0B7D57;--card:#fff;--line:#E3E0D6}
@media (prefers-color-scheme:dark){:root{--bg:#0C1110;--fg:#EEF3F0;--muted:#9AA7A0;--acc:#34D399;--card:#141C19;--line:#243029}}
*{box-sizing:border-box}body{background:var(--bg);color:var(--fg);font:16px/1.6 system-ui,Roboto,sans-serif;margin:0;padding:28px 16px 48px}
main{max-width:720px;margin:auto}header{display:flex;gap:16px;align-items:center}header img{width:84px;height:84px;border-radius:20px}
h1{font-size:26px;line-height:1.2;margin:0}.tag{color:var(--muted);margin:4px 0 0}.card{background:var(--card);border:1px solid var(--line);border-radius:16px;padding:14px 18px;margin-top:16px}
h2{font-size:15px;letter-spacing:.04em;margin:0 0 6px;color:var(--acc)}ul{margin:0;padding-inline-start:20px}li{margin:2px 0}.btn{display:inline-block;margin-top:18px;background:var(--acc);color:#fff;padding:12px 20px;border-radius:26px;text-decoration:none;font-weight:700}
@media (prefers-color-scheme:dark){.btn{color:#04271C}}nav{margin-top:22px;font-size:14px;display:flex;flex-wrap:wrap;gap:6px 14px}a{color:var(--acc)}footer{color:var(--muted);font-size:14px;margin-top:24px}"""

def body(text):
    out = []; cur = None
    for block in text.split("\n\n"):
        lines = block.strip().split("\n")
        if not lines or not lines[0]: continue
        if all(l.startswith("•") for l in lines):
            out.append("<ul>" + "".join(f"<li>{html.escape(l[1:].strip())}</li>" for l in lines) + "</ul>")
        elif len(lines) > 1 and not lines[0].startswith("•") and (lines[0].upper() == lines[0] or lines[0].isupper() or re.match(r"^[^\w]*[A-ZÀ-ÿА-Я0-9 ›]+$", lines[0])) and len(lines[0]) < 40:
            out.append(f"<div class=card><h2>{html.escape(lines[0])}</h2>" + ("<ul>" + "".join(f"<li>{html.escape(l.lstrip('• ').strip())}</li>" for l in lines[1:]) + "</ul>" if lines[1].startswith(("•", "1.")) else "<p>" + html.escape(" ".join(lines[1:])) + "</p>") + "</div>")
        else:
            out.append("<p>" + "<br>".join(html.escape(l) for l in lines) + "</p>")
    return "\n".join(out)

def page(loc):
    title, short, full, _ = L[loc]; lang = LANG[loc]; rtl = ' dir="rtl"' if lang == "ar" else ""
    depth = "" if PAGES[loc] == "" else "../"
    nav = " · ".join(f'<a href="{depth}{PAGES[k]}" hreflang="{LANG[k]}">{NAME[k]}</a>' for k in PAGES)
    alt = "".join(f'<link rel="alternate" hreflang="{LANG[k]}" href="{BASE}{PAGES[k]}">' for k in PAGES)
    return f"""<!doctype html>
<html lang="{lang}"{rtl}><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>{html.escape(title)}</title><meta name="description" content="{html.escape(short)}">
<link rel="icon" href="{depth}store-assets/icon-512.png"><link rel="canonical" href="{BASE}{PAGES[loc]}">{alt}
<style>{CSS}</style></head><body><main>
<header><img src="{depth}store-assets/icon-512.png" alt="Wiz Bill Box"><div><h1>{html.escape(title)}</h1><p class="tag">{html.escape(short)}</p></div></header>
<a class="btn" href="{PLAY}">{html.escape(GET[loc])}</a>
{body(full)}
<nav>{nav}</nav>
<footer><a href="{depth}guides/">Guides</a> · <a href="{depth}privacy-policy.html">{html.escape(PRIV[loc])}</a> · <a href="mailto:valvetecho77@gmail.com">valvetecho77@gmail.com</a> · Wiz Labs</footer>
</main></body></html>
"""

def main():
    for loc, folder in PAGES.items():
        if folder: os.makedirs(folder.rstrip("/"), exist_ok=True)
        open(folder + "index.html", "w", encoding="utf8", newline="\n").write(page(loc))
    urls = list(PAGES.values()) + ["guides/"] + [f"guides/{a['slug']}/" for a in ARTICLES]
    open("sitemap.xml", "w", encoding="utf8", newline="\n").write('<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.w3.org/2006/sitemap/0.9">\n' + "".join(f"<url><loc>{BASE}{f}</loc></url>\n" for f in urls) + "</urlset>\n")
    print("site pages:", len(PAGES), "guides:", len(ARTICLES))

if __name__ == "__main__":
    main()
