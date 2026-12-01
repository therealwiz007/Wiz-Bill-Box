#!/usr/bin/env python3
"""Play-listing icon (NOT the launcher icon): three variants of the launcher silhouette (receipt + saffron shield + filing box)
with the PLAN §9 craft in Bill Box colours. Writes store-assets/icon-concepts/play-{a,b,c}.svg + .png (512) and compare-play.png.
Run from the repo root: python -I tools/icon/play_icons.py   (needs headless Chrome and Pillow)"""
import os, subprocess, sys
from PIL import Image, ImageDraw, ImageFont

CHROME = next(c for c in ["C:/Program Files/Google/Chrome/Application/chrome.exe", "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"] if os.path.exists(c))
OUT = "store-assets/icon-concepts"

def svg(bg0, bg1, ring, scale=1.0, halo=False, shade="#DCE8E1", glow=0.28):
    cx, cy = 54, 56
    t = f'translate({cx - cx * scale:.2f} {cy - cy * scale:.2f}) scale({scale})'
    halo_el = '<circle cx="54" cy="40" r="19" fill="url(#halo)"/>' if halo else ""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="512" height="512">
<defs>
<radialGradient id="bg" cx="50%" cy="30%" r="85%"><stop offset="0" stop-color="{bg0}"/><stop offset="1" stop-color="{bg1}"/></radialGradient>
<linearGradient id="sheen" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".30"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></linearGradient>
<linearGradient id="box" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="{shade}"/></linearGradient>
<linearGradient id="shield" x1="0.2" y1="0" x2="0.8" y2="1"><stop offset="0" stop-color="#FFD978"/><stop offset=".55" stop-color="#F5B841"/><stop offset="1" stop-color="#E39A1B"/></linearGradient>
<radialGradient id="halo"><stop offset="0" stop-color="#FFD978" stop-opacity=".55"/><stop offset="1" stop-color="#FFD978" stop-opacity="0"/></radialGradient>
<radialGradient id="floor" cx="50%" cy="50%" r="50%"><stop offset="0" stop-color="#04382A" stop-opacity="{glow}"/><stop offset="1" stop-color="#04382A" stop-opacity="0"/></radialGradient>
</defs>
<rect width="108" height="108" fill="url(#bg)"/>
<g fill="none" stroke="{ring}">
<circle cx="54" cy="58" r="22" stroke-opacity=".10" stroke-width="1"/><circle cx="54" cy="58" r="35" stroke-opacity=".08" stroke-width="1"/><circle cx="54" cy="58" r="49" stroke-opacity=".06" stroke-width="1"/>
</g>
<ellipse cx="54" cy="2" rx="62" ry="40" fill="url(#sheen)"/>
<g transform="{t}">
<ellipse cx="54" cy="91" rx="30" ry="4.6" fill="url(#floor)"/>
{halo_el}
<path d="M38,58 L38,24 L42,21 L46,24 L50,21 L54,24 L58,21 L62,24 L66,21 L70,24 L70,58 Z" fill="#FFFFFF"/>
<path d="M45.5,27.5 h17" stroke="#0B7A55" stroke-opacity=".40" stroke-width="2.4" stroke-linecap="round"/>
<path d="M54,32 l9.5,3.8 v7.2 c0,4.8 -3.8,7.9 -9.5,10 c-5.7,-2.1 -9.5,-5.2 -9.5,-10 v-7.2 z" fill="url(#shield)" stroke="#0B7A55" stroke-width="1.6" stroke-linejoin="round"/>
<path d="M47.2,36.6 L54,33.9" stroke="#FFF3C9" stroke-width="1.5" stroke-linecap="round" stroke-opacity=".9"/>
<path d="M49.4,43 l3.4,3.5 l6,-6.6" fill="none" stroke="#FFFFFF" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>
<path d="M31,64 L77,64 L74.6,87 Q74.4,88.6 72.8,88.6 L35.2,88.6 Q33.6,88.6 33.4,87 Z" fill="url(#box)"/>
<path d="M69,64 L77,64 L74.6,87 Q74.4,88.6 72.8,88.6 L67,88.6 Z" fill="#0B7A55" fill-opacity=".10"/>
<rect x="27.5" y="56" width="53" height="9.5" rx="4.2" fill="url(#box)" stroke="#0B7A55" stroke-width="2.2"/>
<path d="M31.5,58.1 H76.5" stroke="#FFFFFF" stroke-width="1" stroke-linecap="round" stroke-opacity=".95"/>
<rect x="45" y="72" width="18" height="5" rx="2.5" fill="#0E9F6E" fill-opacity=".3"/>
</g></svg>"""

VARIANTS = {
    "a": svg("#17B884", "#0A7451", "#FFFFFF"),                                    # glossy emerald, same scale as the launcher
    "b": svg("#12A877", "#06503A", "#FFFFFF", scale=1.12, glow=0.4),              # deeper tile, bigger symbol, stronger floor shadow
    "c": svg("#1CC090", "#0B7A55", "#FFFFFF", halo=True, shade="#E4EFE9"),        # lighter tile + saffron halo behind the shield
}

def render(name, text):
    s = f"{OUT}/{name}.svg"; open(s, "w", encoding="utf8").write(text)
    subprocess.run([CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
                    "--screenshot=" + os.path.abspath(f"{OUT}/{name}.png"), "--window-size=512,512", "file:///" + os.path.abspath(s).replace("\\", "/")],
                   check=True, capture_output=True)

os.makedirs(OUT, exist_ok=True)
render("current-flat", open("store-assets/icon.svg", encoding="utf8").read())
for k, v in VARIANTS.items(): render(f"play-{k}", v)

# Compare sheet: the flat icon and the 3 variants at 512 / 96 / 48 px, on white and on a dark launcher-like row.
names = ["current-flat", "play-a", "play-b", "play-c"]
W = 4 * 560 + 40; H = 512 + 96 + 48 + 220
sheet = Image.new("RGB", (W, H), "#F2F2F2"); d = ImageDraw.Draw(sheet)
try: font = ImageFont.truetype("C:/Windows/Fonts/segoeui.ttf", 22)
except Exception: font = ImageFont.load_default()
for i, n in enumerate(names):
    im = Image.open(f"{OUT}/{n}.png").convert("RGB"); x = 20 + i * 560
    sheet.paste(im, (x, 40)); d.text((x, 8), n, fill="#111", font=font)
    for j, px in enumerate((96, 48)):
        small = im.resize((px, px), Image.LANCZOS)
        # rounded-corner mask like a launcher
        m = Image.new("L", (px, px), 0); ImageDraw.Draw(m).rounded_rectangle((0, 0, px - 1, px - 1), radius=px // 4, fill=255)
        sheet.paste(small, (x + j * 120, 580), m)
    # on a dark row
    d.rectangle((x - 6, 700, x + 534, 840), fill="#1B1B1B")
    for j, px in enumerate((96, 48)):
        small = im.resize((px, px), Image.LANCZOS); m = Image.new("L", (px, px), 0); ImageDraw.Draw(m).rounded_rectangle((0, 0, px - 1, px - 1), radius=px // 4, fill=255)
        sheet.paste(small, (x + j * 120, 716), m)
sheet.save(f"{OUT}/compare-play.png")
print("written", [f"{OUT}/play-{k}.png" for k in VARIANTS])
