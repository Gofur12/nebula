#!/usr/bin/env python3
"""Render the Minecraft GUI SVG templates to 2x PNG previews."""
from pathlib import Path
import cairosvg

ROOT = Path(__file__).resolve().parent
SVG_DIR = ROOT / "svg"
PNG_DIR = ROOT / "png"
PNG_DIR.mkdir(parents=True, exist_ok=True)

sources = sorted(SVG_DIR.glob("*.svg"))
if not sources:
    raise SystemExit("No SVG templates found.")

for source in sources:
    target = PNG_DIR / f"{source.stem}.png"
    cairosvg.svg2png(url=str(source), write_to=str(target))
    print(f"Rendered {source.name} -> {target.relative_to(ROOT)}")

print(f"Rendered {len(sources)} templates.")
