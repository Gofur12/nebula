# Nebula GUI Artwork Template Kit

Editable SVG canvases for the Nebula Client GUI artwork.

## Canvases

- `survival-inventory.svg` — Survival Inventory: 176×166 logical pixels (352×332 px at 2×).
- `creative-inventory.svg` — Creative Inventory: 195×136 logical pixels (390×272 px at 2×).
- `crafting-table.svg` — Crafting Table: 176×166 logical pixels (352×332 px at 2×).
- `chest-single.svg` — Chest - Single: 176×166 logical pixels (352×332 px at 2×).
- `chest-double.svg` — Chest - Double: 176×222 logical pixels (352×444 px at 2×).
- `ender-chest.svg` — Ender Chest: 176×166 logical pixels (352×332 px at 2×).
- `shulker-box.svg` — Shulker Box: 176×166 logical pixels (352×332 px at 2×).
- `furnace.svg` — Furnace: 176×166 logical pixels (352×332 px at 2×).
- `blast-furnace.svg` — Blast Furnace: 176×166 logical pixels (352×332 px at 2×).
- `smoker.svg` — Smoker: 176×166 logical pixels (352×332 px at 2×).
- `anvil.svg` — Anvil: 176×166 logical pixels (352×332 px at 2×).
- `grindstone.svg` — Grindstone: 176×166 logical pixels (352×332 px at 2×).
- `smithing-table.svg` — Smithing Table: 176×166 logical pixels (352×332 px at 2×).
- `enchanting-table.svg` — Enchanting Table: 176×166 logical pixels (352×332 px at 2×).
- `brewing-stand.svg` — Brewing Stand: 176×166 logical pixels (352×332 px at 2×).
- `hopper.svg` — Hopper: 176×166 logical pixels (352×332 px at 2×).
- `dispenser.svg` — Dispenser: 176×166 logical pixels (352×332 px at 2×).
- `dropper.svg` — Dropper: 176×166 logical pixels (352×332 px at 2×).
- `stonecutter.svg` — Stonecutter: 176×166 logical pixels (352×332 px at 2×).
- `loom.svg` — Loom: 176×166 logical pixels (352×332 px at 2×).
- `cartography-table.svg` — Cartography Table: 176×166 logical pixels (352×332 px at 2×).

## Workflow
1. Open SVG in Inkscape, Illustrator, Affinity Designer, or another vector editor.
2. Draw in **ARTWORK - draw here**. Canvas is transparent.
3. Hide **GUIDES - hide before export** before exporting PNG.
4. Export transparent PNG at the SVG's native pixel dimensions (2× logical). Do not crop or add padding.
5. Keep vanilla slot positions, item icons, text, labels, buttons and hit areas unobstructed. Minecraft/Nebula renders these natively above the background.
6. Make distinct artwork for both themes: **Crystal Wave** (amethyst glass, facets, flowing waves) and **Aurora Bar** (dark cyber chassis, cyan/magenta rails, angular circuit motifs).

## Notes
- These are source templates, not runtime resource-pack assets.
- Keep central content areas visually quiet; slots and item stacks are drawn separately.
- Preserve contrast in both dark and light Nebula themes.
- Hotbar is outside this kit and must not be changed.
- Suggested exports: `survival-inventory_crystal-wave.png`, `survival-inventory_aurora-bar.png`, etc.
