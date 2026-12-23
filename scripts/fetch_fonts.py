#!/usr/bin/env python3
"""Download the remaining SIL OFL 1.1 fonts used by Nebula Client.

Poppins, Montserrat and Roboto are already bundled in the repository.
This script is best effort: any font that cannot be downloaded is skipped and the
mod falls back to Minecraft's default font for that family (the UI marks it as
"not bundled"). Run it locally or let GitHub Actions run it before the build.
"""
import json
import os
import sys
import urllib.error
import urllib.parse
import urllib.request

BASE = "https://raw.githubusercontent.com/google/fonts/main/ofl/"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FONT_DIR = os.path.join(ROOT, "src/main/resources/assets/nebulaclient/font")
LIC_DIR = os.path.join(ROOT, "src/main/resources/assets/nebulaclient/licenses")

# id -> (google/fonts directory, [candidate file names], license tag)
FONTS = {
    "bebas": ("bebasneue", ["BebasNeue-Regular.ttf"], "BebasNeue"),
    "comfortaa": ("comfortaa", ["Comfortaa[wght].ttf"], "Comfortaa"),
    "courgette": ("courgette", ["Courgette-Regular.ttf"], "Courgette"),
    "damion": ("damion", ["Damion-Regular.ttf"], "Damion"),
    "grandhotel": ("grandhotel", ["GrandHotel-Regular.ttf"], "GrandHotel"),
    "kaushan": ("kaushanscript", ["KaushanScript-Regular.ttf"], "KaushanScript"),
    "caveatbrush": ("caveatbrush", ["CaveatBrush-Regular.ttf"], "CaveatBrush"),
    "fredoka": ("fredoka", ["Fredoka[wdth,wght].ttf"], "Fredoka"),
    "lobster": ("lobster", ["Lobster-Regular.ttf"], "Lobster"),
    "marck": ("marckscript", ["MarckScript-Regular.ttf"], "MarckScript"),
    "norican": ("norican", ["Norican-Regular.ttf"], "Norican"),
    "quicksand": ("quicksand", ["Quicksand[wght].ttf"], "Quicksand"),
    "syne": ("syne", ["Syne[wght].ttf"], "Syne"),
    "yellowtail": ("apache/yellowtail", ["Yellowtail-Regular.ttf"], "Yellowtail"),
    "yesteryear": ("yesteryear", ["Yesteryear-Regular.ttf"], "Yesteryear"),
    "pacifico": ("pacifico", ["Pacifico-Regular.ttf"], "Pacifico"),
    "outfit_bold": ("outfit", ["Outfit[wght].ttf"], "Outfit"),
    "inter": ("inter", ["Inter[opsz,wght].ttf", "Inter[wght].ttf"], "Inter"),
    "outfit": ("outfit", ["Outfit[wght].ttf"], "Outfit"),
    "plusjakartasans": ("plusjakartasans", ["PlusJakartaSans[wght].ttf"], "PlusJakartaSans"),
    "manrope": ("manrope", ["Manrope[wght].ttf"], "Manrope"),
    "urbanist": ("urbanist", ["Urbanist[wght].ttf"], "Urbanist"),
    "sora": ("sora", ["Sora[wght].ttf"], "Sora"),
    "orbitron": ("orbitron", ["Orbitron[wght].ttf"], "Orbitron"),
    "rajdhani": ("rajdhani", ["Rajdhani-Regular.ttf"], "Rajdhani"),
    "exo2": ("exo2", ["Exo2[wght].ttf"], "Exo2"),
    "oxanium": ("oxanium", ["Oxanium[wght].ttf"], "Oxanium"),
    "spacegrotesk": ("spacegrotesk", ["SpaceGrotesk[wght].ttf"], "SpaceGrotesk"),
    "audiowide": ("audiowide", ["Audiowide-Regular.ttf"], "Audiowide"),
    "jetbrainsmono": ("jetbrainsmono", ["JetBrainsMono[wght].ttf"], "JetBrainsMono"),
    "firacode": ("firacode", ["FiraCode[wght].ttf"], "FiraCode"),
    "ibmplexmono": ("ibmplexmono", ["IBMPlexMono-Regular.ttf"], "IBMPlexMono"),
    "spacemono": ("spacemono", ["SpaceMono-Regular.ttf"], "SpaceMono"),
}


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "nebula-client-fontfetch"})
    with urllib.request.urlopen(req, timeout=60) as resp:
        return resp.read()


def main():
    os.makedirs(FONT_DIR, exist_ok=True)
    os.makedirs(LIC_DIR, exist_ok=True)
    ok, failed = [], []
    for fid, (folder, files, tag) in FONTS.items():
        target = os.path.join(FONT_DIR, fid + ".ttf")
        if os.path.exists(target) and os.path.getsize(target) > 1000:
            ok.append(fid)
            continue
        done = False
        for name in files:
            url = BASE + folder + "/" + urllib.parse.quote(name)
            try:
                data = get(url)
                if len(data) < 1000:
                    continue
                with open(target, "wb") as fh:
                    fh.write(data)
                try:
                    # Yellowtail is under apache/ and ships LICENSE.txt.
                    license_name = "LICENSE.txt" if fid == "yellowtail" else "OFL.txt"
                    license_base = "apache/yellowtail" if fid == "yellowtail" else folder
                    lic = get(BASE + license_base + "/" + license_name)
                    with open(os.path.join(LIC_DIR, "OFL-" + tag + ".txt"), "wb") as fh:
                        fh.write(lic)
                except Exception as exc:  # license failure is not fatal
                    print("  license not fetched for", fid, exc)
                done = True
                break
            except (urllib.error.URLError, OSError) as exc:
                print("  failed", url, exc)
        (ok if done else failed).append(fid)
    # Keep generated definitions aligned with the actual bundled TTF path.
    # Older definitions pointed at nebulaclient:<name>.ttf while the downloader
    # stores files under nebulaclient:font/<name>.ttf.
    for fid in FONTS:
        definition = {
            "providers": [
                {
                    "type": "ttf",
                    "file": f"nebulaclient:font/{fid}.ttf",
                    "size": 10.0,
                    "oversample": 8.0,
                    "shift": [0.0, 0.0],
                    "skip": ""
                },
                {"type": "reference", "id": "minecraft:include/default"},
                {"type": "reference", "id": "minecraft:include/unifont"}
            ]
        }
        with open(os.path.join(FONT_DIR, fid + ".json"), "w", encoding="utf-8") as fh:
            json.dump(definition, fh, indent=2)
            fh.write("\n")

    print("fonts ready :", ", ".join(ok) or "-")
    print("fonts missing:", ", ".join(failed) or "-")
    return 0


if __name__ == "__main__":
    sys.exit(main())
