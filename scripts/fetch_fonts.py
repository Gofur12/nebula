#!/usr/bin/env python3
"""Validate and prune Nebula Client's two bundled font families.

The font binaries are copied from the existing Poppins and Oxanium assets:
  Poppins -> nebula_modern.ttf
  Oxanium -> nebula_futuristic.ttf
No network download is required.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FONT_DIR = ROOT / "src/main/resources/assets/nebulaclient/font"
FONTS = {
    "nebula_modern": "Poppins",
    "nebula_futuristic": "Oxanium",
}

def main():
    FONT_DIR.mkdir(parents=True, exist_ok=True)
    expected = set()
    for font_id in FONTS:
        ttf = FONT_DIR / f"{font_id}.ttf"
        definition = FONT_DIR / f"{font_id}.json"
        expected.update((ttf.name, definition.name))
        if not ttf.is_file() or ttf.stat().st_size < 1000:
            raise SystemExit(f"Missing/invalid bundled font: {ttf}")
        payload = {
            "providers": [
                {
                    "type": "ttf",
                    # Minecraft already prefixes "font/" to TTF paths; do not add it here.
                    "file": f"nebulaclient:{ttf.name}",
                    "size": 10.0,
                    "oversample": 4.0,
                    "shift": [0.0, 0.0],
                    "skip": ""
                },
                {"type": "reference", "id": "minecraft:include/default"},
                {"type": "reference", "id": "minecraft:include/unifont"}
            ]
        }
        definition.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")

    for item in FONT_DIR.iterdir():
        if item.is_file() and item.name not in expected:
            item.unlink()
    print("Validated fonts:", ", ".join(FONTS.values()))

if __name__ == "__main__":
    main()
