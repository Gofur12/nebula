# Nebula GUI Artwork Templates — ORIGINAL VANILLA REFERENCES

The guide layers in these SVGs use **original Minecraft Java Edition 1.21.11 GUI texture PNGs**, not hand-drawn approximations. The reference images are stored in `vanilla_reference/` and linked relatively, so keep the folder beside `svg/` when opening templates.

## Workflow
1. Download the repository folder (or clone the branch) so both `svg/` and `vanilla_reference/` remain together.
2. Open a template SVG in Illustrator, Inkscape or Affinity Designer.
3. Keep **VANILLA ORIGINAL - hide before export** visible as the exact Minecraft texture reference.
4. Draw your theme in **ARTWORK - draw here**.
5. Hide the vanilla layer before exporting the finished transparent PNG.
6. Preserve the native GUI proportions and do not cover the actual slot/item/text/hit regions.
7. Export separate art for Crystal Wave and Aurora Bar.

## Source
Vanilla reference assets are from the Minecraft Java Edition **1.21.11** asset tree, mirrored at:
https://github.com/InventivetalentDev/minecraft-assets/tree/1.21.11/assets/minecraft/textures/gui/container

Original texture files are kept in `vanilla_reference/`. The SVG guide shows the relevant original texture cropped to the actual logical screen area; the artwork layer is intentionally empty for your illustration.

## Templates
- Survival inventory — `inventory.png`
- Creative inventory — original creative inventory tab sprites
- Crafting table — `crafting_table.png`
- Single/double chest, Ender Chest and Shulker Box — `generic_54.png` with the correct screen canvas size
- Furnace, Blast Furnace, Smoker
- Anvil, Grindstone, Smithing Table, Enchanting Table
- Brewing Stand, Hopper, Dispenser, Dropper, Stonecutter, Loom, Cartography Table

These are reference templates, not runtime resource-pack files. Verify dynamic elements against the live 1.21.11 screen. Hotbar is excluded and must remain unchanged.
